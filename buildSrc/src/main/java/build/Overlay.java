package build;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class Overlay {
    static class Member {
        String name;
        String descriptor;
        String signature;
        boolean field;
        boolean isStatic;
    }

    static final Map<String, String> PRIMITIVE = new HashMap<>();
    static {
        PRIMITIVE.put("void", "V");
        PRIMITIVE.put("boolean", "Z");
        PRIMITIVE.put("byte", "B");
        PRIMITIVE.put("char", "C");
        PRIMITIVE.put("short", "S");
        PRIMITIVE.put("int", "I");
        PRIMITIVE.put("long", "J");
        PRIMITIVE.put("float", "F");
        PRIMITIVE.put("double", "D");
    }

    public static void main(String[] args) throws Exception {
        Path addedDir = Paths.get(args[2]);
        Map<String, List<Member>> byTarget = new HashMap<>();
        List<Path> files = Files.walk(addedDir).filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());
        for (Path file : files) {
            parse(file, byTarget);
        }
        ZipFile in = new ZipFile(args[0]);
        ZipOutputStream out = new ZipOutputStream(new FileOutputStream(args[1]));
        Enumeration<? extends ZipEntry> entries = in.entries();
        Set<String> written = new HashSet<>();
        while (entries.hasMoreElements()) {
            ZipEntry entry = entries.nextElement();
            byte[] data = read(in.getInputStream(entry));
            String name = entry.getName();
            if (name.endsWith(".class")) {
                String className = name.substring(0, name.length() - 6);
                List<Member> members = byTarget.get(className);
                if (members != null) {
                    data = inject(data, members);
                    written.add(className);
                }
            }
            out.putNextEntry(new ZipEntry(name));
            out.write(data);
            out.closeEntry();
        }
        out.close();
        in.close();
        for (String target : byTarget.keySet()) {
            if (!written.contains(target)) {
                System.out.println("overlay target not in minecraft jar: " + target);
            }
        }
    }

    static void parse(Path file, Map<String, List<Member>> byTarget) throws Exception {
        String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        Map<String, String> imports = new HashMap<>();
        Matcher importMatcher = Pattern.compile("(?m)^import\\s+(?:static\\s+)?([\\w.]+);").matcher(text);
        while (importMatcher.find()) {
            String full = importMatcher.group(1);
            imports.put(full.substring(full.lastIndexOf('.') + 1), full.replace('.', '/'));
        }
        Matcher mixinMatcher = Pattern.compile("@Mixin\\((?:value\\s*=\\s*)?([\\w.]+)\\.class").matcher(text);
        if (!mixinMatcher.find()) {
            return;
        }
        String target = resolve(mixinMatcher.group(1), imports);
        if (target == null) {
            return;
        }
        String[] lines = text.split("\n");
        int depth = 0;
        boolean inClass = false;
        boolean shadow = false;
        boolean inject = false;
        for (String rawLine : lines) {
            String line = rawLine.trim();
            int opens = count(line, '{');
            int closes = count(line, '}');
            if (!inClass && (line.contains(" class ") || line.contains(" interface ")) && line.endsWith("{")) {
                inClass = true;
                depth = 1;
                continue;
            }
            if (inClass && depth == 1) {
                if (line.startsWith("@Shadow") && !line.contains(" private ") && !line.contains(" public ") && !line.contains(" protected ")) {
                    shadow = true;
                } else if ((line.startsWith("@Inject") || line.startsWith("@Redirect") || line.startsWith("@Modify") || line.startsWith("@Overwrite") || line.startsWith("@Accessor") || line.startsWith("@Invoker")) && !line.contains(" private ") && !line.contains(" public ") && !line.contains(" protected ")) {
                    inject = true;
                } else if (!line.startsWith("@Shadow") && !line.startsWith("@Inject") && !line.startsWith("@Redirect") && !line.startsWith("@Modify") && !line.startsWith("@Overwrite") && !line.startsWith("@Accessor") && !line.startsWith("@Invoker") && !line.startsWith("@") && !line.isEmpty()) {
                    if (!shadow && !inject) {
                        Member member = parseMember(line, imports, file.getFileName().toString().replace(".java", ""));
                        if (member != null) {
                            byTarget.computeIfAbsent(target, k -> new ArrayList<>()).add(member);
                        }
                    }
                    shadow = false;
                    inject = false;
                }
            }
            if (inClass) {
                depth += opens - closes;
                if (depth <= 0) {
                    break;
                }
            }
        }
    }

    static Member parseMember(String line, Map<String, String> imports, String className) {
        if (line.startsWith("static {") || line.contains("augustus$") || line.contains(" class ") || line.contains(" interface ") || line.contains(" enum ")) {
            return null;
        }
        String declaration = line;
        int equals = indexOfTopLevel(declaration, '=');
        if (equals >= 0 && !declaration.substring(0, equals).contains("(")) {
            declaration = declaration.substring(0, equals).trim();
        }
        if (declaration.endsWith(";")) {
            declaration = declaration.substring(0, declaration.length() - 1).trim();
        }
        if (declaration.endsWith("{")) {
            declaration = declaration.substring(0, declaration.length() - 1).trim();
        }
        declaration = declaration.replaceAll("\\bthrows\\b.*$", "").trim();
        boolean isStatic = declaration.contains(" static ");
        String cleaned = declaration.replaceAll("\\b(public|private|protected|static|final|abstract|synchronized|native|transient|volatile)\\b", " ").replaceAll("\\s+", " ").trim();
        Member member = new Member();
        member.isStatic = isStatic;
        int paren = cleaned.indexOf('(');
        if (paren >= 0) {
            String before = cleaned.substring(0, paren).trim();
            int space = before.lastIndexOf(' ');
            if (space < 0) {
                return null;
            }
            String returnType = before.substring(0, space).trim();
            member.name = before.substring(space + 1).trim();
            if (member.name.equals(className) || member.name.isEmpty()) {
                return null;
            }
            int close = cleaned.lastIndexOf(')');
            if (close < paren) {
                return null;
            }
            String params = cleaned.substring(paren + 1, close).trim();
            StringBuilder descriptor = new StringBuilder("(");
            StringBuilder signature = new StringBuilder("(");
            if (!params.isEmpty()) {
                for (String param : splitTopLevel(params)) {
                    String type = paramType(param.trim());
                    String desc = descriptor(type, imports, false);
                    String sig = descriptor(type, imports, true);
                    if (desc == null) {
                        return null;
                    }
                    descriptor.append(desc);
                    signature.append(sig == null ? desc : sig);
                }
            }
            String returnDesc = descriptor(returnType, imports, false);
            String returnSig = descriptor(returnType, imports, true);
            if (returnDesc == null) {
                return null;
            }
            descriptor.append(")").append(returnDesc);
            signature.append(")").append(returnSig == null ? returnDesc : returnSig);
            member.descriptor = descriptor.toString();
            member.signature = signature.toString();
            member.field = false;
            return member;
        }
        int space = cleaned.lastIndexOf(' ');
        if (space < 0) {
            return null;
        }
        String type = cleaned.substring(0, space).trim();
        member.name = cleaned.substring(space + 1).trim().replace("[]", "");
        if (cleaned.substring(space + 1).contains("[]")) {
            type = type + "[]";
        }
        if (member.name.isEmpty() || member.name.contains("$")) {
            return null;
        }
        member.descriptor = descriptor(type, imports, false);
        member.signature = descriptor(type, imports, true);
        if (member.descriptor == null) {
            return null;
        }
        member.field = true;
        return member;
    }

    static String paramType(String param) {
        String cleaned = param.replaceAll("^final\\s+", "").trim();
        int space = cleaned.lastIndexOf(' ');
        if (space < 0) {
            return cleaned;
        }
        String type = cleaned.substring(0, space).trim();
        String name = cleaned.substring(space + 1).trim();
        if (name.endsWith("[]")) {
            type = type + "[]";
        }
        return type.replace("...", "[]");
    }

    static String descriptor(String type, Map<String, String> imports, boolean signature) {
        String cleaned = type.trim();
        int arrays = 0;
        while (cleaned.endsWith("[]")) {
            arrays++;
            cleaned = cleaned.substring(0, cleaned.length() - 2).trim();
        }
        String generic = null;
        int lt = cleaned.indexOf('<');
        if (lt >= 0) {
            generic = cleaned.substring(lt + 1, cleaned.lastIndexOf('>')).trim();
            cleaned = cleaned.substring(0, lt).trim();
        }
        String base;
        if (PRIMITIVE.containsKey(cleaned)) {
            base = PRIMITIVE.get(cleaned);
        } else {
            String resolved = resolve(cleaned, imports);
            if (resolved == null) {
                return null;
            }
            base = "L" + resolved + ";";
            if (signature && generic != null) {
                StringBuilder builder = new StringBuilder("L").append(resolved).append("<");
                for (String arg : splitTopLevel(generic)) {
                    String argDesc = descriptor(arg.trim().replaceAll("^\\?\\s*(extends|super)\\s+", ""), imports, true);
                    if (argDesc == null) {
                        return null;
                    }
                    builder.append(argDesc);
                }
                base = builder.append(">;").toString();
            }
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < arrays; i++) {
            result.append("[");
        }
        result.append(base);
        return result.toString();
    }

    static String resolve(String type, Map<String, String> imports) {
        String cleaned = type.trim();
        if (cleaned.contains(".")) {
            String first = cleaned.substring(0, cleaned.indexOf('.'));
            String rest = cleaned.substring(cleaned.indexOf('.') + 1);
            if (imports.containsKey(first)) {
                return imports.get(first) + "$" + rest.replace('.', '$');
            }
            return cleaned.replace('.', '/');
        }
        if (imports.containsKey(cleaned)) {
            String imported = imports.get(cleaned);
            String prefix = "net/minecraft/unmapped/";
            if (imported.startsWith(prefix)) {
                return prefix + imported.substring(prefix.length()).replace('/', '$');
            }
            String[] segments = imported.split("/");
            StringBuilder nested = new StringBuilder();
            boolean inClass = false;
            for (String segment : segments) {
                if (nested.length() > 0) {
                    nested.append(inClass && Character.isUpperCase(segment.charAt(0)) ? '$' : '/');
                }
                if (Character.isUpperCase(segment.charAt(0))) {
                    inClass = true;
                }
                nested.append(segment);
            }
            return nested.toString();
        }
        if (cleaned.matches("[A-Z][A-Za-z0-9_]*")) {
            return "java/lang/" + cleaned;
        }
        return null;
    }

    static byte[] inject(byte[] data, List<Member> members) {
        ClassReader reader = new ClassReader(data);
        Set<String> existing = new HashSet<>();
        reader.accept(new ClassVisitor(Opcodes.ASM9) {
            public org.objectweb.asm.FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
                existing.add(name + descriptor);
                return null;
            }
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                existing.add(name + descriptor);
                return null;
            }
        }, ClassReader.SKIP_CODE);
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        final boolean[] isInterface = new boolean[1];
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
                isInterface[0] = (access & Opcodes.ACC_INTERFACE) != 0;
                super.visit(Math.max(version, Opcodes.V1_8), access, name, signature, superName, interfaces);
            }

            public void visitEnd() {
                for (Member member : members) {
                    if (existing.contains(member.name + member.descriptor)) {
                        continue;
                    }
                    int access = Opcodes.ACC_PUBLIC | (member.isStatic ? Opcodes.ACC_STATIC : 0) | (isInterface[0] && !member.field ? Opcodes.ACC_ABSTRACT : 0);
                    if (member.field) {
                        super.visitField(access, member.name, member.descriptor, member.signature, null).visitEnd();
                    } else if (isInterface[0]) {
                        super.visitMethod(access, member.name, member.descriptor, member.signature, null).visitEnd();
                    } else {
                        MethodVisitor mv = super.visitMethod(access, member.name, member.descriptor, member.signature, null);
                        mv.visitCode();
                        String returnType = member.descriptor.substring(member.descriptor.indexOf(')') + 1);
                        if (returnType.equals("V")) {
                            mv.visitInsn(Opcodes.RETURN);
                        } else if (returnType.equals("J")) {
                            mv.visitInsn(Opcodes.LCONST_0);
                            mv.visitInsn(Opcodes.LRETURN);
                        } else if (returnType.equals("F")) {
                            mv.visitInsn(Opcodes.FCONST_0);
                            mv.visitInsn(Opcodes.FRETURN);
                        } else if (returnType.equals("D")) {
                            mv.visitInsn(Opcodes.DCONST_0);
                            mv.visitInsn(Opcodes.DRETURN);
                        } else if (returnType.startsWith("L") || returnType.startsWith("[")) {
                            mv.visitInsn(Opcodes.ACONST_NULL);
                            mv.visitInsn(Opcodes.ARETURN);
                        } else {
                            mv.visitInsn(Opcodes.ICONST_0);
                            mv.visitInsn(Opcodes.IRETURN);
                        }
                        mv.visitMaxs(2, 16);
                        mv.visitEnd();
                    }
                }
                super.visitEnd();
            }
        }, 0);
        return writer.toByteArray();
    }

    static int count(String line, char c) {
        int total = 0;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == c) {
                total++;
            }
        }
        return total;
    }

    static int indexOfTopLevel(String text, char target) {
        int depth = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '<' || c == '(') depth++;
            if (c == '>' || c == ')') depth--;
            if (c == target && depth == 0) return i;
        }
        return -1;
    }

    static List<String> splitTopLevel(String text) {
        List<String> parts = new ArrayList<>();
        int depth = 0;
        int start = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '<' || c == '(' || c == '[') depth++;
            if (c == '>' || c == ')' || c == ']') depth--;
            if (c == ',' && depth == 0) {
                parts.add(text.substring(start, i));
                start = i + 1;
            }
        }
        parts.add(text.substring(start));
        return parts;
    }

    static byte[] read(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int length;
        while ((length = in.read(buffer)) > 0) {
            out.write(buffer, 0, length);
        }
        return out.toByteArray();
    }
}
