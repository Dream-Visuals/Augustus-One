package build;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.LocalVariableNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.MultiANewArrayInsnNode;
import org.objectweb.asm.tree.TryCatchBlockNode;
import org.objectweb.asm.tree.TypeInsnNode;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * Prepares the decompiled "added" mixins for SpongePowered Mixin:
 *
 * 1. Mixin rejects mixins that directly extend their target class. The added mixins extend
 *    their target; rewrite the superclass to the target's superclass.
 * 2. Some @Shadow members point to members that are added at runtime by another mixin on a
 *    superclass. Mixin validates @Shadow against the raw target class hierarchy, so those
 *    declarations are removed (the references still resolve at runtime).
 * 3. Added mixins reference other added mixin classes as runtime types (casts, calls). Mixin
 *    cannot resolve those to their targets for unrelated classes, so rewrite them to the
 *    Minecraft target types directly.
 */
public class PatchAddedMixins {
    private static final String ADDED_PREFIX = "fr/augustusfabric/mixin/added/";

    static class GameClass {
        String superName;
        Set<String> fields = new HashSet<>();
        Set<String> methods = new HashSet<>();
    }

    public static void main(String[] args) throws Exception {
        File jarFile = new File(args[0]);
        File gameJar = new File(args[1]);

        Map<String, GameClass> game = new HashMap<>();
        try (ZipFile zip = new ZipFile(gameJar)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String name = entry.getName();
                if (!name.endsWith(".class")) continue;
                ClassNode node = new ClassNode();
                new ClassReader(read(zip.getInputStream(entry))).accept(node, 0);
                GameClass gc = new GameClass();
                gc.superName = node.superName;
                for (FieldNode field : node.fields) {
                    gc.fields.add(field.name + field.desc);
                }
                for (MethodNode method : node.methods) {
                    gc.methods.add(method.name + method.desc);
                }
                game.put(node.name, gc);
            }
        }

        Map<String, byte[]> original = new HashMap<>();
        List<String> order = new ArrayList<>();
        try (ZipFile zip = new ZipFile(jarFile)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                order.add(entry.getName());
                original.put(entry.getName(), read(zip.getInputStream(entry)));
            }
        }

        // name of added mixin class -> Minecraft target internal name
        Map<String, String> addedTargets = new HashMap<>();
        for (String name : order) {
            if (!name.startsWith(ADDED_PREFIX) || !name.endsWith(".class")) continue;
            ClassNode node = new ClassNode();
            new ClassReader(original.get(name)).accept(node, 0);
            String target = mixinTarget(node);
            if (target == null && node.superName != null && game.containsKey(node.superName)) {
                target = node.superName;
            }
            if (target != null && game.containsKey(target)) {
                addedTargets.put(node.name, target);
            }
        }

        Map<String, byte[]> contents = new HashMap<>();
        int patchedSuper = 0;
        int removedShadows = 0;
        int rewrittenRefs = 0;
        for (String name : order) {
            byte[] data = original.get(name);
            if (name.startsWith(ADDED_PREFIX) && name.endsWith(".class")) {
                ClassNode node = new ClassNode();
                new ClassReader(data).accept(node, 0);
                boolean changed = false;
                String target = addedTargets.get(node.name);
                String superAfterPatch = target;
                boolean extendsTarget = target != null && target.equals(node.superName);
                if (extendsTarget) {
                    GameClass targetInfo = game.get(target);
                    if (targetInfo != null && targetInfo.superName != null) {
                        superAfterPatch = targetInfo.superName;
                    }
                }

                Rewriter rewriter = new Rewriter(node.name, addedTargets);
                for (FieldNode field : node.fields) {
                    String mapped = rewriter.mapDescriptor(field.desc);
                    if (!mapped.equals(field.desc)) {
                        field.desc = mapped;
                        changed = true;
                        rewrittenRefs++;
                    }
                }
                for (MethodNode method : node.methods) {
                    String mapped = rewriter.mapMethodDescriptor(method.desc);
                    if (!mapped.equals(method.desc)) {
                        method.desc = mapped;
                        changed = true;
                        rewrittenRefs++;
                    }
                    if (method.localVariables != null) {
                        for (LocalVariableNode local : method.localVariables) {
                            String localMapped = rewriter.mapDescriptor(local.desc);
                            if (!localMapped.equals(local.desc)) {
                                local.desc = localMapped;
                                changed = true;
                            }
                        }
                    }
                    if (method.tryCatchBlocks != null) {
                        for (TryCatchBlockNode block : method.tryCatchBlocks) {
                            if (block.type != null) {
                                String mappedType = rewriter.mapType(block.type);
                                if (!mappedType.equals(block.type)) {
                                    block.type = mappedType;
                                    changed = true;
                                }
                            }
                        }
                    }
                    for (AbstractInsnNode insn : method.instructions.toArray()) {
                        if (insn instanceof TypeInsnNode) {
                            TypeInsnNode typeInsn = (TypeInsnNode) insn;
                            String mappedType = rewriter.mapType(typeInsn.desc);
                            if (!mappedType.equals(typeInsn.desc)) {
                                typeInsn.desc = mappedType;
                                changed = true;
                                rewrittenRefs++;
                            }
                        } else if (insn instanceof FieldInsnNode) {
                            FieldInsnNode fieldInsn = (FieldInsnNode) insn;
                            String mappedOwner = rewriter.mapType(fieldInsn.owner);
                            String mappedDesc = rewriter.mapDescriptor(fieldInsn.desc);
                            if (!mappedOwner.equals(fieldInsn.owner) || !mappedDesc.equals(fieldInsn.desc)) {
                                fieldInsn.owner = mappedOwner;
                                fieldInsn.desc = mappedDesc;
                                changed = true;
                                rewrittenRefs++;
                            }
                        } else if (insn instanceof MethodInsnNode) {
                            MethodInsnNode methodInsn = (MethodInsnNode) insn;
                            String mappedOwner = rewriter.mapType(methodInsn.owner);
                            String mappedDesc = rewriter.mapMethodDescriptor(methodInsn.desc);
                            if (!mappedOwner.equals(methodInsn.owner) || !mappedDesc.equals(methodInsn.desc)) {
                                methodInsn.owner = mappedOwner;
                                methodInsn.desc = mappedDesc;
                                changed = true;
                                rewrittenRefs++;
                            }
                            if (extendsTarget
                                    && methodInsn.getOpcode() == Opcodes.INVOKESPECIAL
                                    && !"<init>".equals(methodInsn.name)
                                    && target.equals(methodInsn.owner)) {
                                // Source was compiled with "class Mixin extends Target"; "super.m()"
                                // therefore targets the mixin's target class. After the superclass is
                                // moved up to Target's parent, the invokespecial must follow it.
                                methodInsn.owner = superAfterPatch;
                                changed = true;
                                rewrittenRefs++;
                            }
                        } else if (insn instanceof MultiANewArrayInsnNode) {
                            MultiANewArrayInsnNode arrayInsn = (MultiANewArrayInsnNode) insn;
                            String mappedDesc = rewriter.mapDescriptor(arrayInsn.desc);
                            if (!mappedDesc.equals(arrayInsn.desc)) {
                                arrayInsn.desc = mappedDesc;
                                changed = true;
                                rewrittenRefs++;
                            }
                        } else if (insn instanceof LdcInsnNode) {
                            LdcInsnNode ldc = (LdcInsnNode) insn;
                            if (ldc.cst instanceof Type) {
                                Type type = (Type) ldc.cst;
                                String mappedDesc = rewriter.mapTypeDescriptor(type);
                                if (!mappedDesc.equals(type.getDescriptor())) {
                                    ldc.cst = Type.getType(mappedDesc);
                                    changed = true;
                                    rewrittenRefs++;
                                }
                            }
                        } else if (insn instanceof InvokeDynamicInsnNode) {
                            InvokeDynamicInsnNode indy = (InvokeDynamicInsnNode) insn;
                            String mappedDesc = rewriter.mapMethodDescriptor(indy.desc);
                            if (!mappedDesc.equals(indy.desc)) {
                                indy.desc = mappedDesc;
                                changed = true;
                                rewrittenRefs++;
                            }
                            if (indy.bsmArgs != null) {
                                for (int i = 0; i < indy.bsmArgs.length; i++) {
                                    Object arg = indy.bsmArgs[i];
                                    if (arg instanceof Type) {
                                        Type type = (Type) arg;
                                        String mappedArgDesc = rewriter.mapTypeDescriptor(type);
                                        if (!mappedArgDesc.equals(type.getDescriptor())) {
                                            indy.bsmArgs[i] = Type.getType(mappedArgDesc);
                                            changed = true;
                                        }
                                    } else if (arg instanceof Handle) {
                                        Handle handle = (Handle) arg;
                                        String mappedOwner = rewriter.mapType(handle.getOwner());
                                        String mappedHandleDesc = handle.getDesc().startsWith("(")
                                                ? rewriter.mapMethodDescriptor(handle.getDesc())
                                                : rewriter.mapDescriptor(handle.getDesc());
                                        if (!mappedOwner.equals(handle.getOwner()) || !mappedHandleDesc.equals(handle.getDesc())) {
                                            indy.bsmArgs[i] = new Handle(handle.getTag(), mappedOwner, handle.getName(), mappedHandleDesc, handle.isInterface());
                                            changed = true;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (node.superName != null && node.superName.equals(target)) {
                    GameClass targetInfo = game.get(target);
                    if (targetInfo != null && targetInfo.superName != null && !targetInfo.superName.equals(node.superName)) {
                        node.superName = targetInfo.superName;
                        patchedSuper++;
                        changed = true;
                    }
                }

                if (target != null) {
                    Iterator<FieldNode> fieldIt = node.fields.iterator();
                    while (fieldIt.hasNext()) {
                        FieldNode field = fieldIt.next();
                        if (hasShadow(field.visibleAnnotations, field.invisibleAnnotations)
                                && !hasField(game, target, field.name + field.desc)) {
                            fieldIt.remove();
                            removedShadows++;
                            changed = true;
                        }
                    }
                    Iterator<MethodNode> methodIt = node.methods.iterator();
                    while (methodIt.hasNext()) {
                        MethodNode method = methodIt.next();
                        if (method.name.startsWith("<")) continue;
                        if (hasShadow(method.visibleAnnotations, method.invisibleAnnotations)
                                && !hasMethod(game, target, method.name + method.desc)) {
                            methodIt.remove();
                            removedShadows++;
                            changed = true;
                        }
                    }
                }

                if (changed) {
                    ClassWriter writer = new ClassWriter(0);
                    node.accept(writer);
                    data = writer.toByteArray();
                }
            }
            contents.put(name, data);
        }

        File tmp = new File(jarFile.getParentFile(), jarFile.getName() + ".tmp");
        try (ZipOutputStream out = new ZipOutputStream(new FileOutputStream(tmp))) {
            for (String name : order) {
                out.putNextEntry(new ZipEntry(name));
                out.write(contents.get(name));
                out.closeEntry();
            }
        }
        Files.move(tmp.toPath(), jarFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Patched added mixins: " + patchedSuper + " superclasses, " + removedShadows
                + " runtime shadows, " + rewrittenRefs + " mixin type references");
    }

    static class Rewriter {
        final String self;
        final Map<String, String> map;

        Rewriter(String self, Map<String, String> map) {
            this.self = self;
            this.map = map;
        }

        String mapType(String internalName) {
            if (internalName == null || internalName.equals(self)) return internalName;
            String replacement = map.get(internalName);
            return replacement != null ? replacement : internalName;
        }

        String mapDescriptor(String desc) {
            if (desc == null || desc.isEmpty()) return desc;
            if (desc.charAt(0) == 'L' && desc.indexOf(';') == desc.length() - 1) {
                return "L" + mapType(desc.substring(1, desc.length() - 1)) + ";";
            }
            if (desc.charAt(0) == '[') {
                return mapTypeDescriptor(Type.getType(desc));
            }
            return desc;
        }

        String mapMethodDescriptor(String desc) {
            if (desc == null || desc.isEmpty() || desc.charAt(0) != '(') return mapDescriptor(desc);
            Type type = Type.getMethodType(desc);
            StringBuilder builder = new StringBuilder("(");
            for (Type arg : type.getArgumentTypes()) {
                builder.append(mapTypeDescriptor(arg));
            }
            builder.append(')').append(mapTypeDescriptor(type.getReturnType()));
            return builder.toString();
        }

        String mapTypeDescriptor(Type type) {
            switch (type.getSort()) {
                case Type.ARRAY:
                    StringBuilder builder = new StringBuilder();
                    for (int i = 0; i < type.getDimensions(); i++) builder.append('[');
                    builder.append(mapTypeDescriptor(type.getElementType()));
                    return builder.toString();
                case Type.OBJECT:
                    return "L" + mapType(type.getInternalName()) + ";";
                default:
                    return type.getDescriptor();
            }
        }
    }

    static String mixinTarget(ClassNode node) {
        List<AnnotationNode> annotations = new ArrayList<>();
        if (node.visibleAnnotations != null) annotations.addAll(node.visibleAnnotations);
        if (node.invisibleAnnotations != null) annotations.addAll(node.invisibleAnnotations);
        for (AnnotationNode annotation : annotations) {
            if (!"Lorg/spongepowered/asm/mixin/Mixin;".equals(annotation.desc)) continue;
            if (annotation.values == null) continue;
            List<String> targets = new ArrayList<>();
            for (int i = 0; i + 1 < annotation.values.size(); i += 2) {
                String key = (String) annotation.values.get(i);
                Object value = annotation.values.get(i + 1);
                if ("value".equals(key)) {
                    if (value instanceof Type) {
                        targets.add(((Type) value).getInternalName());
                    } else if (value instanceof List) {
                        for (Object item : (List<?>) value) {
                            if (item instanceof Type) targets.add(((Type) item).getInternalName());
                        }
                    }
                } else if ("targets".equals(key)) {
                    if (value instanceof String) {
                        targets.add(((String) value).replace('.', '/'));
                    } else if (value instanceof List) {
                        for (Object item : (List<?>) value) {
                            if (item instanceof String) targets.add(((String) item).replace('.', '/'));
                        }
                    }
                }
            }
            if (!targets.isEmpty()) return targets.get(0);
        }
        return null;
    }

    static boolean hasShadow(List<AnnotationNode> visible, List<AnnotationNode> invisible) {
        if (containsShadow(visible) || containsShadow(invisible)) return true;
        return false;
    }

    static boolean containsShadow(List<AnnotationNode> annotations) {
        if (annotations == null) return false;
        for (AnnotationNode annotation : annotations) {
            if ("Lorg/spongepowered/asm/mixin/Shadow;".equals(annotation.desc)) return true;
        }
        return false;
    }

    static boolean hasField(Map<String, GameClass> game, String start, String key) {
        String current = start;
        while (current != null) {
            GameClass gc = game.get(current);
            if (gc == null) return false;
            if (gc.fields.contains(key)) return true;
            current = gc.superName;
        }
        return false;
    }

    static boolean hasMethod(Map<String, GameClass> game, String start, String key) {
        String current = start;
        while (current != null) {
            GameClass gc = game.get(current);
            if (gc == null) return false;
            if (gc.methods.contains(key)) return true;
            current = gc.superName;
        }
        return false;
    }

    static byte[] read(InputStream in) throws IOException {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
            return out.toByteArray();
        } finally {
            in.close();
        }
    }
}
