import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * GenAdded : recrée en bytecode les membres ajoutés par Augustus dans Minecraft.
 *
 *   java GenAdded <stub-patché-named.jar> <vanilla-named.jar> <classes-client> <sortie> <graines.tsv>
 *
 * - membres d'instance ajoutés  -> classes @Mixin  fr/augustusfabric/mixin/added/<Cible>Added
 * - membres statiques ajoutés   -> classes porteuses fr/augustusfabric/added/<Cible>Statics
 * - classes ajoutées (internes)  -> copiées sous fr/augustusfabric/added/cls/...
 * Les références vers les statiques et classes déplacées sont réécrites partout
 * (code généré + classes du client, réécrites en place).
 * Produit aussi : <sortie>/augustus-added.accesswidener.part, <sortie>/mixins-added.txt, <sortie>/rapport.txt
 */
public class GenAdded {
  static Map<String, ClassNode> stub = new HashMap<>(), van = new HashMap<>();
  static final String MIX = "fr/augustusfabric/mixin/added/", HOLD = "fr/augustusfabric/added/", CLS = "fr/augustusfabric/added/cls/";

  static Map<String, ClassNode> read(String jar, boolean code) throws IOException {
    Map<String, ClassNode> m = new HashMap<>();
    try (ZipFile z = new ZipFile(jar)) {
      for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements();) { ZipEntry en = e.nextElement();
        if (!en.getName().endsWith(".class")) continue; ClassNode cn = new ClassNode();
        new ClassReader(z.getInputStream(en)).accept(cn, code ? 0 : ClassReader.SKIP_CODE); m.put(cn.name, cn); }
    }
    return m;
  }
  static String key(String o, String n, String d) { return o + "\t" + n + "\t" + d; }
  static boolean vanHasField(String o, String n, String d) { for (String c = o; c != null; ) { ClassNode cn = van.get(c); if (cn == null) return false;
      for (FieldNode f : cn.fields) if (f.name.equals(n) && f.desc.equals(d)) return true; c = cn.superName; } return false; }
  static boolean vanHasMethod(String o, String n, String d, boolean st) { Deque<String> q = new ArrayDeque<>(List.of(o)); Set<String> s0 = new HashSet<>();
    while (!q.isEmpty()) { String c = q.poll(); if (!s0.add(c)) continue; ClassNode cn = van.get(c); if (cn == null) continue;
      for (MethodNode m : cn.methods) if (m.name.equals(n) && m.desc.equals(d)) return ((m.access & Opcodes.ACC_STATIC) != 0) == st;
      if (cn.superName != null) q.add(cn.superName); q.addAll(cn.interfaces); } return false; }
  static boolean vanHasMethod(String o, String n, String d) { Deque<String> q = new ArrayDeque<>(List.of(o)); Set<String> s = new HashSet<>();
    while (!q.isEmpty()) { String c = q.poll(); if (!s.add(c)) continue; ClassNode cn = van.get(c); if (cn == null) continue;
      for (MethodNode m : cn.methods) if (m.name.equals(n) && m.desc.equals(d)) return true;
      if (cn.superName != null) q.add(cn.superName); q.addAll(cn.interfaces); } return false; }
  /** Classe du stub qui déclare réellement le membre (en remontant la hiérarchie). */
  static String declField(String o, String n, String d) { for (String c = o; c != null; ) { ClassNode cn = stub.get(c); if (cn == null) return null;
      for (FieldNode f : cn.fields) if (f.name.equals(n) && f.desc.equals(d)) return c; c = cn.superName; } return null; }
  static String declMethod(String o, String n, String d) { Deque<String> q = new ArrayDeque<>(List.of(o)); Set<String> s = new HashSet<>();
    while (!q.isEmpty()) { String c = q.poll(); if (!s.add(c)) continue; ClassNode cn = stub.get(c); if (cn == null) continue;
      for (MethodNode m : cn.methods) if (m.name.equals(n) && m.desc.equals(d)) return c;
      if (cn.superName != null) q.add(cn.superName); q.addAll(cn.interfaces); } return null; }
  static FieldNode field(String c, String n, String d) { for (FieldNode f : stub.get(c).fields) if (f.name.equals(n) && f.desc.equals(d)) return f; return null; }
  static MethodNode method(String c, String n, String d) { for (MethodNode m : stub.get(c).methods) if (m.name.equals(n) && m.desc.equals(d)) return m; return null; }
  static boolean isMc(String o) { return o.startsWith("net/minecraft/"); }
  static boolean addedClass(String c) { return isMc(c) && stub.containsKey(c) && !van.containsKey(c); }

  // état
  static Set<String> replaced = new LinkedHashSet<>();
  static MethodNode tickInput; static StringBuilder preRep = new StringBuilder();
  static Set<String> needF = new LinkedHashSet<>(), needM = new LinkedHashSet<>(), needC = new LinkedHashSet<>();
  static Set<String> ctorsNeeded = new TreeSet<>(), optifine = new TreeSet<>(), aw = new TreeSet<>();

  static void needField(String o, String n, String d) { String c = declField(o, n, d); if (c == null) return; if (needF.add(key(c, n, d))) work.add("F" + key(c, n, d)); }
  static void needMethod(String o, String n, String d) {
    String c = declMethod(o, n, d); if (c == null) return;
    if (n.equals("<init>")) { if (!addedClass(c)) { if (!CTORS.containsKey(c + d)) ctorsNeeded.add(key(c, n, d)); } else needClass(c); return; }
    if (needM.add(key(c, n, d))) { work.add("M" + key(c, n, d));
      // redéfinitions de cette méthode ajoutée dans les sous-classes (sinon seule la version de base existerait)
      MethodNode base = method(c, n, d);
      if (base != null && (base.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) == 0)
        for (ClassNode sc : stub.values()) { if (sc.name.equals(c) || !isSubclass(sc.name, c)) continue;
          for (MethodNode sm : sc.methods) if (sm.name.equals(n) && sm.desc.equals(d) && !vanHasMethod(sc.name, n, d)) { if (needM.add(key(sc.name, n, d))) work.add("M" + key(sc.name, n, d)); } } } }
  static boolean isSubclass(String sub, String sup) { Deque<String> q = new ArrayDeque<>(List.of(sub)); Set<String> seen = new HashSet<>();
    while (!q.isEmpty()) { String x = q.poll(); if (!seen.add(x)) continue; if (x.equals(sup)) return true; ClassNode cn = stub.get(x); if (cn == null) continue;
      if (cn.superName != null) q.add(cn.superName); q.addAll(cn.interfaces); } return false; }
  static void needClass(String c) { if (addedClass(c) && needC.add(c)) work.add("C" + c); }
  static Deque<String> work = new ArrayDeque<>();

  static void scanType(Type t) { if (t.getSort() == Type.ARRAY) t = t.getElementType(); if (t.getSort() == Type.OBJECT) { String n = t.getInternalName(); if (addedClass(n)) needClass(n); if (n.startsWith("net/optifine")) optifine.add("type " + n); } }
  static void scanDesc(String d) { Type t = Type.getType(d); if (t.getSort() == Type.METHOD) { scanType(t.getReturnType()); for (Type a : t.getArgumentTypes()) scanType(a); } else scanType(t); }
  /** Analyse un corps de méthode : membres ajoutés / statiques / OptiFine référencés. */
  static void scanCode(String where, MethodNode m) {
    scanDesc(m.desc);
    if (m.instructions == null) return;
    for (AbstractInsnNode in : m.instructions) {
      if (in instanceof FieldInsnNode) { FieldInsnNode f = (FieldInsnNode) in; scanDesc(f.desc);
        if (f.owner.startsWith("net/optifine") || !f.owner.contains("/")) optifine.add(where + " -> " + f.owner + "." + f.name);
        if (isMc(f.owner)) { if (addedClass(f.owner)) needClass(f.owner); else if (!vanHasField(f.owner, f.name, f.desc)) needField(f.owner, f.name, f.desc); } }
      else if (in instanceof MethodInsnNode) { MethodInsnNode mi = (MethodInsnNode) in; scanDesc(mi.desc);
        if (mi.owner.startsWith("net/optifine") || !mi.owner.contains("/")) optifine.add(where + " -> " + mi.owner + "." + mi.name);
        if (isMc(mi.owner)) { if (addedClass(mi.owner)) needClass(mi.owner); else if (!vanHasMethod(mi.owner, mi.name, mi.desc, mi.getOpcode() == Opcodes.INVOKESTATIC)) needMethod(mi.owner, mi.name, mi.desc); } }
      else if (in instanceof TypeInsnNode) scanType(Type.getObjectType(((TypeInsnNode) in).desc));
      else if (in instanceof LdcInsnNode && ((LdcInsnNode) in).cst instanceof Type) scanType((Type) ((LdcInsnNode) in).cst);
      else if (in instanceof InvokeDynamicInsnNode) { InvokeDynamicInsnNode id = (InvokeDynamicInsnNode) in;
        for (Object a : id.bsmArgs) if (a instanceof Handle) { Handle h = (Handle) a;
          if (isMc(h.getOwner())) { if (addedClass(h.getOwner())) needClass(h.getOwner());
            else if (h.getTag() <= Opcodes.H_PUTSTATIC) { if (!vanHasField(h.getOwner(), h.getName(), h.getDesc())) needField(h.getOwner(), h.getName(), h.getDesc()); }
            else if (!vanHasMethod(h.getOwner(), h.getName(), h.getDesc())) needMethod(h.getOwner(), h.getName(), h.getDesc()); } } }
      else if (in instanceof MultiANewArrayInsnNode) scanDesc(((MultiANewArrayInsnNode) in).desc);
    }
    if (m.tryCatchBlocks != null) for (TryCatchBlockNode t : m.tryCatchBlocks) if (t.type != null) scanType(Type.getObjectType(t.type));
  }

  // ----- renommage des statiques et classes déplacées -----
  static Map<String, String> staticOwner = new HashMap<>();   // clé membre -> nouvelle classe
  static String holder(String c) { return HOLD + c.substring(c.lastIndexOf('/') + 1).replace('$', '_') + "Statics"; }
  static String movedCls(String c) { return CLS + c.substring("net/minecraft/".length()); }

  static final Map<String, String> CTORS = new HashMap<>();
  static {
    String[][] t = {
      {"net/minecraft/util/math/Vec3d", "(Lnet/minecraft/util/math/Vec3d;)V"},
      {"net/minecraft/util/math/Box", "(Lnet/minecraft/util/math/Box;)V"},
      {"net/minecraft/util/math/Box", "(Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;)V"},
      {"net/minecraft/world/HitResult", "(Lnet/minecraft/world/HitResult$Type;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Direction;Lnet/minecraft/util/math/BlockPos;Z)V"},
      {"net/minecraft/world/HitResult", "(Lnet/minecraft/world/HitResult;)V"},
      {"net/minecraft/client/render/Window", "(DDI)V"},
      {"net/minecraft/client/render/texture/SimpleTexture", "(Lnet/minecraft/resource/Identifier;Z)V"},
      {"net/minecraft/inventory/menu/PlayerMenu", "(Lnet/minecraft/entity/living/player/PlayerInventory;ZLnet/minecraft/entity/living/player/PlayerEntity;Z)V"},
      {"net/minecraft/client/entity/particle/EmitterParticle", "(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/particle/ParticleType;F)V"},
      {"net/minecraft/client/Session", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lnet/raphimc/minecraftauth/step/java/StepPlayerCertificates$PlayerCertificates;Lnet/augustus/ui/account/AccountEntry;)V"},
      {"net/minecraft/client/gui/screen/menu/multiplayer/DirectConnectScreen", "(Lnet/augustus/ui/multiplayer/ServerListHost;Lnet/minecraft/client/options/ServerListEntry;)V"},
      {"net/minecraft/client/gui/widget/ServerListEntryWidget", "(Lnet/augustus/ui/multiplayer/ServerListHost;Lnet/minecraft/client/options/ServerListEntry;)V"},
      {"net/minecraft/network/packet/c2s/play/InventoryMenuConfirmC2SPacket", "(I)V"},
      {"net/minecraft/client/gui/widget/ButtonWidget", "(IIIIILjava/lang/String;Z)V"},
      {"net/minecraft/client/render/world/RenderChunkRegion", "(Lnet/minecraft/world/World;IIIIIII)V"},
    };
    for (String[] e : t) CTORS.put(e[0] + e[1], "new_" + e[0].substring(e[0].lastIndexOf('/') + 1));
    // fabriques sans arguments (les arguments d'origine sont ignorés) ; clé avec descripteur avant ou après déplacement des classes
    CTORS.put("net/minecraft/client/gui/overlay/PlayerTabOverlay$PlayerInfoComparator(Lnet/minecraft/client/gui/GuiPlayerTabOverlay$InnerEntry;)V", "!new_PlayerInfoComparator");
    CTORS.put("net/minecraft/client/gui/overlay/PlayerTabOverlay$PlayerInfoComparator(Lfr/augustusfabric/added/cls/client/gui/GuiPlayerTabOverlay$InnerEntry;)V", "!new_PlayerInfoComparator");
  }
  /** new X; dup; args; invokespecial X.<init>(ajouté)  ->  args; invokestatic Ctors.new_X(args)X */
  static boolean redirectCtors(ClassNode cn) {
    boolean ch = false;
    for (MethodNode m : cn.methods) {
      if (m.instructions == null || m.instructions.size() == 0) continue;
      List<MethodInsnNode> calls = new ArrayList<>();
      for (AbstractInsnNode in : m.instructions) if (in instanceof MethodInsnNode && in.getOpcode() == Opcodes.INVOKESPECIAL) {
        MethodInsnNode mi = (MethodInsnNode) in; if (mi.name.equals("<init>") && CTORS.containsKey(mi.owner + mi.desc)) calls.add(mi); }
      if (calls.isEmpty()) continue;
      org.objectweb.asm.tree.analysis.Frame<org.objectweb.asm.tree.analysis.SourceValue>[] frames;
      try { frames = new org.objectweb.asm.tree.analysis.Analyzer<>(new org.objectweb.asm.tree.analysis.SourceInterpreter()).analyze(cn.name, m); }
      catch (Exception e) { System.err.println("analyse impossible " + cn.name + "." + m.name + " : " + e); continue; }
      // 1) analyser toutes les positions AVANT de modifier quoi que ce soit (les indices bougent ensuite)
      List<Object[]> plan = new ArrayList<>();
      for (MethodInsnNode mi : calls) {
        int idx = m.instructions.indexOf(mi); org.objectweb.asm.tree.analysis.Frame<org.objectweb.asm.tree.analysis.SourceValue> f = frames[idx];
        if (f == null) continue;
        int nargs = Type.getArgumentTypes(mi.desc).length;
        org.objectweb.asm.tree.analysis.SourceValue recv = f.getStack(f.getStackSize() - nargs - 1);
        List<AbstractInsnNode[]> pairs = new ArrayList<>(); boolean okRecv = !recv.insns.isEmpty();
        for (AbstractInsnNode dup : recv.insns) {
          if (dup.getOpcode() != Opcodes.DUP) { okRecv = false; break; }
          AbstractInsnNode nw = dup.getPrevious(); while (nw instanceof LabelNode || nw instanceof LineNumberNode || nw instanceof FrameNode) nw = nw.getPrevious();
          if (nw == null || nw.getOpcode() != Opcodes.NEW || !((TypeInsnNode) nw).desc.equals(mi.owner)) { okRecv = false; break; }
          pairs.add(new AbstractInsnNode[]{nw, dup}); }
        if (!okRecv) { System.err.println("receveur non réécrit " + cn.name + "." + m.name + " " + mi.owner); continue; }
        plan.add(new Object[]{mi, pairs});
      }
      // 2) appliquer
      for (Object[] pl : plan) {
        MethodInsnNode mi = (MethodInsnNode) pl[0]; @SuppressWarnings("unchecked") List<AbstractInsnNode[]> pairs = (List<AbstractInsnNode[]>) pl[1];
        for (AbstractInsnNode[] pr : pairs) { m.instructions.remove(pr[0]); m.instructions.remove(pr[1]); }
        String ret = Type.getObjectType(mi.owner).getDescriptor(); String fac = CTORS.get(mi.owner + mi.desc);
        if (fac.startsWith("!")) {
          InsnList pops = new InsnList(); Type[] at = Type.getArgumentTypes(mi.desc);
          for (int k = at.length - 1; k >= 0; k--) pops.add(new InsnNode(at[k].getSize() == 2 ? Opcodes.POP2 : Opcodes.POP));
          m.instructions.insertBefore(mi, pops);
          m.instructions.set(mi, new MethodInsnNode(Opcodes.INVOKESTATIC, "fr/augustusfabric/compat/Ctors", fac.substring(1), "()" + ret, false));
        } else
        m.instructions.set(mi, new MethodInsnNode(Opcodes.INVOKESTATIC, "fr/augustusfabric/compat/Ctors", fac, mi.desc.substring(0, mi.desc.length() - 1) + ret, false));
        ch = true;
      }
    }
    return ch;
  }

  static class Redirect extends org.objectweb.asm.commons.Remapper {
    @Override public String map(String n) {
      if (needC.contains(n)) return movedCls(n);
      if (n.startsWith("net/optifine/")) return "fr/augustusfabric/compat/optifine/" + n.substring(n.lastIndexOf('/') + 1);
      return n; }
  }
  /** Réécrit owner des accès aux statiques déplacées (après le remapping des classes). */
  /** Propriétaire Minecraft effectif : remonte la hiérarchie d'une classe du client jusqu'à Minecraft. */
  static String mcOwner(String o) { for (String c = o; c != null; c = superOf(c)) if (isMc(c)) return c; return null; }
  static boolean redirectStatics(ClassNode cn) {
    boolean ch = false;
    for (MethodNode m : cn.methods) { if (m.instructions == null) continue;
      for (AbstractInsnNode in : m.instructions) {
        if (in instanceof FieldInsnNode) { FieldInsnNode f = (FieldInsnNode) in;
          if (f.getOpcode() == Opcodes.GETSTATIC || f.getOpcode() == Opcodes.PUTSTATIC) { String mo = mcOwner(f.owner); String h = mo != null ? staticOwner.get(key(mo, f.name, f.desc)) : null;
            if (h == null) { String c = mo != null ? declField(mo, f.name, f.desc) : null; h = c == null ? null : staticOwner.get(key(c, f.name, f.desc)); }
            if (h != null) { f.owner = h; ch = true; } } }
        else if (in instanceof MethodInsnNode) { MethodInsnNode mi = (MethodInsnNode) in;
          if (mi.getOpcode() == Opcodes.INVOKESTATIC) { String mo = mcOwner(mi.owner); String h = mo != null ? staticOwner.get(key(mo, mi.name, mi.desc)) : null;
            if (h == null) { String c = mo != null ? declMethod(mo, mi.name, mi.desc) : null; h = c == null ? null : staticOwner.get(key(c, mi.name, mi.desc)); }
            if (h != null) { mi.owner = h; mi.itf = false; ch = true; } } }
        else if (in instanceof InvokeDynamicInsnNode) { InvokeDynamicInsnNode id = (InvokeDynamicInsnNode) in;
          for (int i = 0; i < id.bsmArgs.length; i++) if (id.bsmArgs[i] instanceof Handle) { Handle hd = (Handle) id.bsmArgs[i];
            if ((hd.getTag() == Opcodes.H_INVOKESTATIC) && isMc(hd.getOwner())) { String c = declMethod(hd.getOwner(), hd.getName(), hd.getDesc());
              String h = c == null ? null : staticOwner.get(key(c, hd.getName(), hd.getDesc()));
              if (h != null) { id.bsmArgs[i] = new Handle(hd.getTag(), h, hd.getName(), hd.getDesc(), false); ch = true; } } } }
      } }
    return ch;
  }
  /** Ouvertures nécessaires quand du code d'une autre classe touche un membre vanilla non public. */
  static void collectAw(String fromClass, ClassNode cn) {
    for (MethodNode m : cn.methods) { if (m.instructions == null) continue;
      for (AbstractInsnNode in : m.instructions) {
        if (in instanceof FieldInsnNode) { FieldInsnNode f = (FieldInsnNode) in; if (!isMc(f.owner) || f.owner.equals(fromClass)) continue;
          for (String c = f.owner; c != null; ) { ClassNode v = van.get(c); if (v == null) break; FieldNode fn = null;
            for (FieldNode x : v.fields) if (x.name.equals(f.name) && x.desc.equals(f.desc)) fn = x;
            if (fn != null) { if ((fn.access & Opcodes.ACC_PUBLIC) == 0) aw.add("accessible field " + c + " " + fn.name + " " + fn.desc);
              if ((fn.access & Opcodes.ACC_FINAL) != 0 && (in.getOpcode() == Opcodes.PUTFIELD || in.getOpcode() == Opcodes.PUTSTATIC)) aw.add("mutable field " + c + " " + fn.name + " " + fn.desc);
              if ((v.access & Opcodes.ACC_PUBLIC) == 0) aw.add("accessible class " + c); break; }
            c = v.superName; } }
        else if (in instanceof MethodInsnNode) { MethodInsnNode mi = (MethodInsnNode) in; if (!isMc(mi.owner) || mi.owner.equals(fromClass)) continue;
          ClassNode v = van.get(mi.owner); if (v == null) continue;
          for (MethodNode x : v.methods) if (x.name.equals(mi.name) && x.desc.equals(mi.desc) && (x.access & Opcodes.ACC_PUBLIC) == 0)
            aw.add(((x.access & Opcodes.ACC_STATIC) != 0 || x.name.equals("<init>") ? "accessible" : "accessible") + " method " + mi.owner + " " + x.name + " " + x.desc);
          if ((v.access & Opcodes.ACC_PUBLIC) == 0) aw.add("accessible class " + mi.owner); }
        else if (in instanceof TypeInsnNode) { String t = ((TypeInsnNode) in).desc; ClassNode v = van.get(t); if (v != null && (v.access & Opcodes.ACC_PUBLIC) == 0) aw.add("accessible class " + t); }
      } }
  }

  // ----- alias : champs vanilla qu'Augustus nomme autrement (alias.tsv) -----
  static final Map<String, String> fieldAlias = new HashMap<>();
  static String aliasOf(String owner, String name, String desc) {
    for (String c = owner; c != null; c = superOf(c)) { String v = fieldAlias.get(c + "\t" + name + "\t" + desc); if (v != null) return v; }
    return null; }
  /** Ramène les noms Augustus des champs vanilla à leur nom Feather (déclarations et accès). */
  static boolean applyAliases(ClassNode cn) {
    boolean ch = false;
    for (FieldNode f : cn.fields) { String v = fieldAlias.get(cn.name + "\t" + f.name + "\t" + f.desc); if (v != null) { f.name = v; ch = true; } }
    for (MethodNode m : cn.methods) { if (m.instructions == null) continue;
      for (AbstractInsnNode in : m.instructions) if (in instanceof FieldInsnNode) { FieldInsnNode fi = (FieldInsnNode) in;
        String v = aliasOf(fi.owner, fi.name, fi.desc); if (v != null) { fi.name = v; ch = true; } } }
    return ch; }

  public static void main(String[] a) throws Exception {
    stub = read(a[0], true); van = read(a[1], false);
    for (ClassNode c : van.values()) addHier(c); for (ClassNode c : stub.values()) addHier(c);
    Path aliasFile = Paths.get(a[4]).resolveSibling("alias.tsv");
    if (Files.exists(aliasFile)) for (String l : Files.readAllLines(aliasFile)) { if (l.startsWith("#") || l.isBlank()) continue; String[] p = l.split("\t"); fieldAlias.put(p[0] + "\t" + p[1] + "\t" + p[2], p[3]); }
    for (ClassNode c : stub.values()) applyAliases(c);
    Path clientDir = Paths.get(a[2]), out = Paths.get(a[3]); clientRoot = clientDir;
    loadNames(Paths.get(a[4]).resolveSibling("mcp2feather.tiny"));
    Path si = clientDir.resolve("fr/augustusfabric/compat/StaticInits.class");
    if (Files.exists(si)) { ClassNode c = new ClassNode(); new ClassReader(Files.readAllBytes(si)).accept(c, ClassReader.SKIP_CODE); for (MethodNode m : c.methods) manualStaticInits.add(m.name); }
    // graines : références du client (refs.tsv) + graines manuelles
    for (String l : Files.readAllLines(Paths.get(a[4]))) { String[] p = l.split("\t"); if (p.length < 4) continue;
      if (p[0].equals("MISSINGF")) { if (aliasOf(p[1], p[2], p[3]) == null) needField(p[1], p[2], p[3]); } else if (p[0].equals("MISSINGM")) needMethod(p[1], p[2], p[3]); else if (p[0].equals("MISSINGCLASS")) needClass(p[1]); }
    // méthodes vanilla remplacées par la version patchée (remplacements.txt)
    Path remp = Paths.get(a[4]).resolveSibling("remplacements.txt");
    if (Files.exists(remp)) for (String l : Files.readAllLines(remp)) { if (l.startsWith("#") || l.isBlank()) continue; String[] p = l.split("\t");
      if (stub.containsKey(p[0]) && method(p[0], p[1], p[2]) != null) { replaced.add(key(p[0], p[1], p[2])); work.add("R" + key(p[0], p[1], p[2])); } }
    // surcharges ajoutées par Augustus (méthode absente de la classe vanilla mais définie par un parent vanilla) qui appellent le client
    int nOv = 0;
    for (ClassNode c : stub.values()) { ClassNode v = van.get(c.name); if (v == null || v.superName == null) continue;
      Set<String> own = new HashSet<>(); for (MethodNode m : v.methods) own.add(m.name + m.desc);
      for (MethodNode m : c.methods) { if (m.name.startsWith("<") || own.contains(m.name + m.desc) || (m.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE | Opcodes.ACC_SYNTHETIC)) != 0) continue;
        if (!vanHasMethod(v.superName, m.name, m.desc, false) || !callsClient(c, m)) continue;
        needMethod(c.name, m.name, m.desc); nOv++; } }
    System.out.println("surcharges ajoutées par Augustus : " + nOv);
    // interfaces ajoutées par Augustus aux classes de Minecraft
    Map<String, List<String>> extraItf = new TreeMap<>();
    for (ClassNode c : stub.values()) { ClassNode v = van.get(c.name); if (v == null) continue;
      List<String> ex = new ArrayList<>(); for (String i : c.interfaces) if (!v.interfaces.contains(i) && !i.startsWith("net/optifine/")) ex.add(i);
      if (ex.isEmpty()) continue; extraItf.put(c.name, ex);
      for (String i : ex) for (String[] im : itfMethods(i)) if (!vanHasMethod(c.name, im[0], im[1]) && declMethod(c.name, im[0], im[1]) != null) needMethod(c.name, im[0], im[1]); }
    // bloc d'entrées du tick patché (analysé avant la fermeture pour entraîner ses dépendances)
    tickInput = extractTickInput(stub.get("net/minecraft/client/Minecraft"), preRep);
    // fermeture transitive
    while (!work.isEmpty()) { String w = work.poll(); char k = w.charAt(0); String[] p = w.substring(1).split("\t");
      if (k == 'F') { FieldNode f = field(p[0], p[1], p[2]); scanDesc(f.desc); }
      else if (k == 'R') { MethodNode m = method(p[0], p[1], p[2]); scanCode(p[0] + "." + p[1] + " (remplacée)", m); }
      else if (k == 'M') { MethodNode m = method(p[0], p[1], p[2]); scanCode(p[0] + "." + p[1], m); }
      else { ClassNode c = stub.get(w.substring(1)); if (c.superName != null && addedClass(c.superName)) needClass(c.superName);
        for (String i : c.interfaces) if (addedClass(i)) needClass(i);
        if (c.outerClass != null && addedClass(c.outerClass)) needClass(c.outerClass);
        for (FieldNode f : c.fields) scanDesc(f.desc); for (MethodNode m : c.methods) scanCode(c.name + "." + m.name, m); } }

    // répartition
    Map<String, List<FieldNode>> instF = new TreeMap<>(), statF = new TreeMap<>();
    Map<String, List<MethodNode>> instM = new TreeMap<>(), statM = new TreeMap<>();
    for (String k : needF) { String[] p = k.split("\t"); FieldNode f = field(p[0], p[1], p[2]);
      if ((f.access & Opcodes.ACC_STATIC) != 0) { statF.computeIfAbsent(p[0], x -> new ArrayList<>()).add(f); staticOwner.put(k, holder(p[0])); }
      else instF.computeIfAbsent(p[0], x -> new ArrayList<>()).add(f); }
    for (String k : needM) { String[] p = k.split("\t"); MethodNode m = method(p[0], p[1], p[2]);
      if ((m.access & Opcodes.ACC_STATIC) != 0) { statM.computeIfAbsent(p[0], x -> new ArrayList<>()).add(m); staticOwner.put(k, holder(p[0])); }
      else instM.computeIfAbsent(p[0], x -> new ArrayList<>()).add(m); }

    Files.createDirectories(out);
    Redirect rm = new Redirect();
    for (Map.Entry<String, String> e : new ArrayList<>(staticOwner.entrySet())) { String[] p = e.getKey().split("\t");
      String d2 = p[2].startsWith("(") ? rm.mapMethodDesc(p[2]) : rm.mapDesc(p[2]); staticOwner.put(key(p[0], p[1], d2), e.getValue()); }
    List<String> mixins = new ArrayList<>();
    Set<String> targets = new TreeSet<>(); targets.addAll(instF.keySet()); targets.addAll(instM.keySet()); targets.addAll(extraItf.keySet());
    Map<String, List<String>> replByOwner = new TreeMap<>(); for (String k : replaced) replByOwner.computeIfAbsent(k.split("\t")[0], x -> new ArrayList<>()).add(k);
    targets.addAll(replByOwner.keySet());
    StringBuilder rep = new StringBuilder();
    for (String t : targets) {
      ClassNode src = stub.get(t);
      boolean itf = (src.access & Opcodes.ACC_INTERFACE) != 0;
      String mname = MIX + t.substring(t.lastIndexOf('/') + 1).replace('$', '_') + "Added";
      ClassNode mx = new ClassNode(); mx.version = Opcodes.V1_8;
      mx.access = Opcodes.ACC_PUBLIC | Opcodes.ACC_ABSTRACT | (itf ? Opcodes.ACC_INTERFACE : 0); mx.name = mname;
      mx.superName = "java/lang/Object";
      mx.interfaces = new ArrayList<>(extraItf.getOrDefault(t, List.of()));
      for (String itfName : mx.interfaces) for (String nd : itfDeclared(itfName)) {
        int ip = nd.indexOf('('); String n = nd.substring(0, ip), d = nd.substring(ip);
        if (declMethod(t, n, d) != null && !vanHasMethod(t, n, d)) continue; // copiée telle quelle par ailleurs
        if (vanHasMethod(t, n, d)) continue;
        String fn = featherName(t, n, d);
        if (fn == null || fn.equals(n) || !vanHasMethod(t, fn, d)) {
          // méthode ajoutée par Augustus mais renommée en Feather au renommage (via une autre classe) : on la recopie et on fait le pont
          fn = null;
          for (MethodNode sm : stub.get(t).methods) if (sm.desc.equals(d) && !sm.name.equals(n) && rev.getOrDefault(sm.name + d, Set.of()).contains(n)) { fn = sm.name; break; }
          if (fn == null) continue;
          if (!vanHasMethod(t, fn, d) && !needM.contains(key(t, fn, d))) { MethodNode orig = method(t, fn, d); if (orig == null) continue;
            MethodNode cp2 = new MethodNode(Opcodes.ASM9, orig.access, orig.name, orig.desc, orig.signature, orig.exceptions == null ? null : orig.exceptions.toArray(new String[0])); orig.accept(cp2);
            cp2.access = (orig.access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED | Opcodes.ACC_FINAL)) | Opcodes.ACC_PUBLIC;
            if (mx.methods.stream().noneMatch(x -> x.name.equals(cp2.name) && x.desc.equals(cp2.desc))) mx.methods.add(cp2); }
        }
        MethodNode br = new MethodNode(Opcodes.ACC_PUBLIC, n, d, null, null); int lv = 1;
        br.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        for (Type at2 : Type.getArgumentTypes(d)) { br.instructions.add(new VarInsnNode(at2.getOpcode(Opcodes.ILOAD), lv)); lv += at2.getSize(); }
        br.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, t, fn, d, false));
        br.instructions.add(new InsnNode(Type.getReturnType(d).getOpcode(Opcodes.IRETURN)));
        br.maxLocals = lv; br.maxStack = lv + 1; mx.methods.add(br);
        rep.append("pont ").append(t).append('.').append(n).append(d).append(" -> ").append(fn).append('\n'); }
      for (String i : mx.interfaces) rep.append("interface ").append(t).append(" implements ").append(i).append('\n');
      AnnotationNode an = new AnnotationNode("Lorg/spongepowered/asm/mixin/Mixin;"); an.values = new ArrayList<>(List.of("value", List.of(Type.getObjectType(t))));
      mx.invisibleAnnotations = new ArrayList<>(List.of(an));
      for (FieldNode f : instF.getOrDefault(t, List.of())) { FieldNode c = new FieldNode((f.access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED | Opcodes.ACC_FINAL)) | Opcodes.ACC_PUBLIC, f.name, f.desc, f.signature, f.value); mx.fields.add(c); rep.append("champ  ").append(t).append('.').append(f.name).append('\n'); }
      for (MethodNode m : instM.getOrDefault(t, List.of())) { MethodNode c = new MethodNode(Opcodes.ASM9, (m.access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED | Opcodes.ACC_FINAL)) | Opcodes.ACC_PUBLIC, m.name, m.desc, m.signature, m.exceptions == null ? null : m.exceptions.toArray(new String[0])); m.accept(c); c.access = (m.access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED | Opcodes.ACC_FINAL)) | Opcodes.ACC_PUBLIC; mx.methods.add(c); rep.append("méthode ").append(t).append('.').append(m.name).append(m.desc).append('\n'); }
      if (t.equals("net/minecraft/client/Minecraft") && tickInput != null) mx.methods.add(tickInput);
      int ri = 0;
      for (String rk : replByOwner.getOrDefault(t, List.of())) { String[] rp = rk.split("\t"); MethodNode m = method(rp[0], rp[1], rp[2]);
        if ((src.access & Opcodes.ACC_INTERFACE) != 0 || (m.access & Opcodes.ACC_ABSTRACT) != 0) continue;
        boolean st = (m.access & Opcodes.ACC_STATIC) != 0;
        // nom unique par classe : sinon une copie de sous-classe intercepte l'appel virtuel de la super-classe (récursion)
        String copyName = "augustus$patch$" + t.substring(t.lastIndexOf('/') + 1).replace('$', '_') + "$" + rp[1];
        MethodNode c = new MethodNode(Opcodes.ASM9, m.access, copyName, m.desc, m.signature, m.exceptions == null ? null : m.exceptions.toArray(new String[0])); m.accept(c);
        c.name = copyName; c.access = (m.access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED | Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL | Opcodes.ACC_SYNCHRONIZED)) | (st ? Opcodes.ACC_PRIVATE : Opcodes.ACC_PUBLIC);
        c.visibleAnnotations = null; c.invisibleAnnotations = null; mx.methods.add(c);
        Type mt = Type.getMethodType(m.desc); Type rt = mt.getReturnType(); boolean isVoid = rt.getSort() == Type.VOID;
        String cbType = isVoid ? "org/spongepowered/asm/mixin/injection/callback/CallbackInfo" : "org/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable";
        StringBuilder hd = new StringBuilder("("); for (Type at : mt.getArgumentTypes()) hd.append(at.getDescriptor()); hd.append("L").append(cbType).append(";)V");
        MethodNode h = new MethodNode(Opcodes.ACC_PRIVATE | (st ? Opcodes.ACC_STATIC : 0), "augustus$replace$" + rp[1] + "$" + (ri++), hd.toString(), null, null);
        AnnotationNode inj = new AnnotationNode("Lorg/spongepowered/asm/mixin/injection/Inject;");
        AnnotationNode at = new AnnotationNode("Lorg/spongepowered/asm/mixin/injection/At;"); at.values = new ArrayList<>(List.of("value", "HEAD"));
        inj.values = new ArrayList<>(List.of("method", List.of(rp[1] + rp[2]), "at", List.of(at), "cancellable", true, "require", 1));
        h.visibleAnnotations = new ArrayList<>(List.of(inj));
        int lv = 0; if (!st) h.instructions.add(new VarInsnNode(Opcodes.ALOAD, lv++));
        for (Type at2 : mt.getArgumentTypes()) { h.instructions.add(new VarInsnNode(at2.getOpcode(Opcodes.ILOAD), lv)); lv += at2.getSize(); }
        int cbVar = lv; int tmp = lv + 1;
        h.instructions.add(new MethodInsnNode(st ? Opcodes.INVOKESTATIC : Opcodes.INVOKEVIRTUAL, t, copyName, m.desc, false));
        if (isVoid) { h.instructions.add(new VarInsnNode(Opcodes.ALOAD, cbVar)); h.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, cbType, "cancel", "()V", false)); }
        else { box(h.instructions, rt); h.instructions.add(new VarInsnNode(Opcodes.ASTORE, tmp)); h.instructions.add(new VarInsnNode(Opcodes.ALOAD, cbVar)); h.instructions.add(new VarInsnNode(Opcodes.ALOAD, tmp));
          h.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, cbType, "setReturnValue", "(Ljava/lang/Object;)V", false)); }
        h.instructions.add(new InsnNode(Opcodes.RETURN)); h.maxLocals = tmp + 1; h.maxStack = lv + 4;
        mx.methods.add(h); rep.append("remplacement ").append(t).append('.').append(rp[1]).append(rp[2]).append('\n');
      }
      // initialiseurs des champs ajoutés : un injecteur en fin de chaque constructeur vanilla (mêmes arguments, mêmes emplacements)
      List<FieldNode> fs = instF.getOrDefault(t, List.of());
      if (!fs.isEmpty()) {
        Set<String> names = new HashSet<>(); for (FieldNode f : fs) names.add(f.name + f.desc);
        ClassNode vc = van.get(t); Set<String> vanCtors = new HashSet<>(); if (vc != null) for (MethodNode vm : vc.methods) if (vm.name.equals("<init>")) vanCtors.add(vm.desc);
        int ci = 0; Set<String> doneFields = new HashSet<>();
        for (MethodNode ctor : src.methods) {
          if (!ctor.name.equals("<init>") || !vanCtors.contains(ctor.desc)) continue;
          int paramSlots = 1; for (Type at : Type.getArgumentTypes(ctor.desc)) paramSlots += at.getSize();
          InsnList early = new InsnList(), late = new InsnList(); Set<String> got = new HashSet<>();
          lateOut = late; extractFieldInits(t, ctor, names, early, rep, paramSlots, got); lateOut = null;
          doneFields.addAll(got);
          String cbt = "org/spongepowered/asm/mixin/injection/callback/CallbackInfo";
          String hdesc = ctor.desc.substring(0, ctor.desc.lastIndexOf(')')) + "L" + cbt + ";)V";
          if (early.size() > 0) mx.methods.add(initHandler("augustus$initFields$" + (ci++), hdesc, "<init>" + ctor.desc, "CTOR_HEAD", early, paramSlots + 1));
          if (late.size() > 0) mx.methods.add(initHandler("augustus$initFields$" + (ci++), hdesc, "<init>" + ctor.desc, "RETURN", late, paramSlots + 1));
        }
        // seconde passe : initialisations sans paramètre, prises dans n'importe quel constructeur patché, exécutées pour tous
        Set<String> rest = new HashSet<>(); for (FieldNode f : fs) if (!doneFields.contains(f.name + f.desc)) rest.add(f.name + f.desc);
        if (!rest.isEmpty()) {
          InsnList early = new InsnList(), late = new InsnList(); Set<String> got = new HashSet<>();
          lateOut = late;
          for (MethodNode ctor : src.methods) { if (!ctor.name.equals("<init>")) continue; Set<String> left = new HashSet<>(rest); left.removeAll(got); if (left.isEmpty()) break;
            extractFieldInits(t, ctor, left, early, rep, 1, got); }
          lateOut = null; doneFields.addAll(got);
          String d0 = "(Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;)V";
          if (early.size() > 0) mx.methods.add(initHandler("augustus$initFieldsAll", d0, "<init>*", "CTOR_HEAD", early, 2));
          if (late.size() > 0) mx.methods.add(initHandler("augustus$initFieldsAllLate", d0, "<init>*", "RETURN", late, 2));
        }
        for (FieldNode f : fs) if (!doneFields.contains(f.name + f.desc)) rep.append("  ⚠ champ sans initialisation reproduite ").append(t).append('.').append(f.name).append('\n');
      }
      write(out, mx, rm, t); mixins.add(mname.substring("fr/augustusfabric/mixin/".length()).replace('/', '.'));
    }
    // porteurs de statiques
    Set<String> hs = new TreeSet<>(); hs.addAll(statF.keySet()); hs.addAll(statM.keySet());
    for (String t : hs) {
      ClassNode h = new ClassNode(); h.version = Opcodes.V1_8; h.access = Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL | Opcodes.ACC_SUPER; h.name = holder(t); h.superName = "java/lang/Object";
      for (FieldNode f : statF.getOrDefault(t, List.of())) { h.fields.add(new FieldNode((f.access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED | Opcodes.ACC_FINAL)) | Opcodes.ACC_PUBLIC, f.name, f.desc, f.signature, f.value)); rep.append("statique ").append(t).append('.').append(f.name).append('\n'); }
      for (MethodNode m : statM.getOrDefault(t, List.of())) { MethodNode c = new MethodNode(Opcodes.ASM9, m.access, m.name, m.desc, m.signature, m.exceptions == null ? null : m.exceptions.toArray(new String[0])); m.accept(c); c.access = (m.access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED)) | Opcodes.ACC_PUBLIC;
        // hors de sa classe d'origine, un invokespecial (méthode privée) devient invokevirtual
        for (AbstractInsnNode in : c.instructions) if (in.getOpcode() == Opcodes.INVOKESPECIAL && !((MethodInsnNode) in).name.equals("<init>")) {
          MethodInsnNode mi = (MethodInsnNode) in; mi.setOpcode(mi.itf ? Opcodes.INVOKEINTERFACE : Opcodes.INVOKEVIRTUAL); }
        h.methods.add(c); rep.append("statique ").append(t).append('.').append(m.name).append(m.desc).append('\n'); }
      // initialiseurs statiques des champs déplacés
      MethodNode cl = stub.get(t).methods.stream().filter(x -> x.name.equals("<clinit>")).findFirst().orElse(null);
      Set<String> names = new HashSet<>(); for (FieldNode f : statF.getOrDefault(t, List.of())) names.add(f.name + f.desc);
      InsnList init = new InsnList();
      if (cl != null && !names.isEmpty()) extractStaticInits(t, cl, names, init, rep);
      // initialisation écrite à la main (compat/StaticInits.<NomDuPorteur>) si elle existe
      String hs0 = h.name.substring(h.name.lastIndexOf('/') + 1);
      if (manualStaticInits.contains(hs0)) { init.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "fr/augustusfabric/compat/StaticInits", hs0, "()V", false)); rep.append("init statique manuelle ").append(hs0).append('\n'); }
      if (init.size() > 0) { MethodNode c = new MethodNode(Opcodes.ACC_STATIC, "<clinit>", "()V", null, null); c.instructions = init; c.instructions.add(new InsnNode(Opcodes.RETURN)); c.maxStack = 8; c.maxLocals = 2; c.tryCatchBlocks = new ArrayList<>(pendingTcb); h.methods.add(c); }
      pendingTcb.clear();
      write(out, h, rm, null);
    }
    // classes ajoutées déplacées
    for (String c : needC) { ClassNode src = stub.get(c); ClassNode cp = new ClassNode(); src.accept(cp);
      cp.access |= Opcodes.ACC_PUBLIC; cp.access &= ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED);
      for (MethodNode m : cp.methods) if ((m.access & Opcodes.ACC_PRIVATE) == 0 && !m.name.startsWith("<")) m.access = (m.access & ~Opcodes.ACC_PROTECTED) | Opcodes.ACC_PUBLIC;
      cp.outerClass = null; cp.outerMethod = null; cp.outerMethodDesc = null; cp.nestHostClass = null; cp.nestMembers = null;
      if (cp.innerClasses != null) cp.innerClasses.removeIf(ic -> !needC.contains(ic.name));
      write(out, cp, rm, null); rep.append("classe ").append(c).append(" -> ").append(movedCls(c)).append('\n'); }

    // réécriture des classes du client
    int nCli = 0;
    List<Path> files = new ArrayList<>(); Files.walk(clientDir).filter(p -> p.toString().endsWith(".class")).forEach(files::add);
    for (Path p : files) { ClassNode c0 = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(c0, ClassReader.SKIP_CODE); addHier(c0); }
    for (Path p : files) { if (p.toString().contains("/fr/augustusfabric/mixin/added/") || p.toString().contains("/fr/augustusfabric/added/")) continue;
      ClassNode cn = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(cn, 0);
      ClassNode r = new ClassNode(); cn.accept(new org.objectweb.asm.commons.ClassRemapper(r, rm));
      boolean al = applyAliases(r);
      boolean ct = redirectCtors(r);
      boolean ch = redirectStatics(r) | ct | al | !Arrays.equals(bytes(cn), bytes(r));
      collectAw(r.name, r);
      if (ch) { Files.write(p, ct ? bytesFrames(r) : bytes(r)); nCli++; } }

    // équivalents « OptiFine désactivé » pour les membres OptiFine encore référencés et non écrits à la main
    int nStubs = genOptifineStubs(clientDir, out);
    rep.append("\n# stubs OptiFine générés : ").append(nStubs).append('\n');
    Files.write(out.resolve("mixins-added.txt"), mixins);
    Files.write(out.resolve("augustus-added.accesswidener.part"), aw);
    rep.append(preRep);
    rep.append("\n# constructeurs ajoutés à remplacer à la main\n"); for (String s : ctorsNeeded) rep.append(s).append('\n');
    rep.append("\n# références OptiFine dans le code copié\n"); for (String s : optifine) rep.append(s).append('\n');
    Files.write(out.resolve("rapport.txt"), rep.toString().getBytes());
    System.out.printf("mixins %d, porteurs %d, classes %d, champs %d, méthodes %d, client réécrit %d, AW %d, ctors %d, optifine %d%n",
      mixins.size(), hs.size(), needC.size(), needF.size(), needM.size(), nCli, aw.size(), ctorsNeeded.size(), optifine.size());
  }

  /** Extrait du constructeur les séquences « this.<champ> = … » des champs ajoutés (ALOAD 0 … PUTFIELD). */
  static MethodNode initHandler(String name, String desc, String target, String at, InsnList code, int maxLocals) {
    MethodNode h = new MethodNode(Opcodes.ACC_PRIVATE, name, desc, null, null);
    AnnotationNode inj = new AnnotationNode("Lorg/spongepowered/asm/mixin/injection/Inject;");
    AnnotationNode an = new AnnotationNode("Lorg/spongepowered/asm/mixin/injection/At;"); an.values = new ArrayList<>(List.of("value", at));
    inj.values = new ArrayList<>(List.of("method", List.of(target), "at", List.of(an), "require", 0));
    h.visibleAnnotations = new ArrayList<>(List.of(inj)); h.instructions = code; h.instructions.add(new InsnNode(Opcodes.RETURN)); h.maxLocals = maxLocals; h.maxStack = 10;
    return h;
  }
  static InsnList lateOut; // initialisations qui lisent d'autres champs de l'objet : en fin de constructeur
  static void extractFieldInits(String owner, MethodNode ctor, Set<String> names, InsnList out, StringBuilder rep, int paramSlots, Set<String> got) {
    AbstractInsnNode[] ins = ctor.instructions.toArray();
    for (int i = 0; i < ins.length; i++) {
      if (!(ins[i] instanceof FieldInsnNode) || ins[i].getOpcode() != Opcodes.PUTFIELD) continue;
      FieldInsnNode f = (FieldInsnNode) ins[i]; if (!f.owner.equals(owner) || !names.contains(f.name + f.desc)) continue;
      // remonter jusqu'au ALOAD 0 qui ouvre l'affectation (pile équilibrée, code linéaire seulement)
      int depth = 1 + Type.getType(f.desc).getSize(), j = i - 1; boolean ok = true;
      for (; j >= 0; j--) { AbstractInsnNode x = ins[j]; if (x instanceof LabelNode || x instanceof LineNumberNode || x instanceof FrameNode) continue;
        if (x instanceof JumpInsnNode || x instanceof TableSwitchInsnNode || x instanceof LookupSwitchInsnNode) { ok = false; break; }
        depth -= stackDelta(x); if (depth <= 0) break; }
      if (ok && j >= 0 && !(depth == 0 && ins[j].getOpcode() == Opcodes.ALOAD && ((VarInsnNode) ins[j]).var == 0)) ok = false;
      if (!ok || j < 0) continue;
      Map<LabelNode, LabelNode> lm = new HashMap<>(); for (int k = j; k <= i; k++) if (ins[k] instanceof LabelNode) lm.put((LabelNode) ins[k], new LabelNode());
      for (int k = j; k <= i; k++) { AbstractInsnNode x = ins[k]; if (x instanceof LineNumberNode || x instanceof FrameNode || x instanceof LabelNode) continue;
        if (x instanceof IincInsnNode || (x instanceof VarInsnNode && (((VarInsnNode) x).var >= paramSlots || x.getOpcode() >= Opcodes.ISTORE))) { ok = false; break; } }
      if (!ok) continue;
      boolean late = false; for (int k = j + 1; k < i; k++) if (ins[k] instanceof VarInsnNode && ins[k].getOpcode() == Opcodes.ALOAD && ((VarInsnNode) ins[k]).var == 0) late = true;
      InsnList dst = late && lateOut != null ? lateOut : out;
      for (int k = j; k <= i; k++) { AbstractInsnNode x = ins[k]; if (x instanceof LineNumberNode || x instanceof FrameNode || x instanceof LabelNode) continue; dst.add(x.clone(lm)); }
      got.add(f.name + f.desc);
    }
  }
  static void extractStaticInits(String owner, MethodNode cl, Set<String> names, InsnList out, StringBuilder rep) {
    AbstractInsnNode[] ins = cl.instructions.toArray();
    for (int i = 0; i < ins.length; i++) {
      if (!(ins[i] instanceof FieldInsnNode) || ins[i].getOpcode() != Opcodes.PUTSTATIC) continue;
      FieldInsnNode f = (FieldInsnNode) ins[i]; if (!f.owner.equals(owner) || !names.contains(f.name + f.desc)) continue;
      int depth = Type.getType(f.desc).getSize(), j = i - 1;
      for (; j >= 0; j--) { AbstractInsnNode x = ins[j]; if (x instanceof LabelNode || x instanceof LineNumberNode || x instanceof FrameNode) continue;
        if (x instanceof JumpInsnNode) { j = -1; break; }
        depth -= stackDelta(x); if (depth <= 0) break; }
      if (j >= 0 && depth != 0) j = -1;
      if (j < 0) { rep.append("  ⚠ init statique non extrait ").append(owner).append('.').append(f.name).append('\n'); continue; }
      Map<LabelNode, LabelNode> lm = new HashMap<>(); for (int k = j; k <= i; k++) if (ins[k] instanceof LabelNode) lm.put((LabelNode) ins[k], new LabelNode());
      boolean usesLocals = false; for (int k = j; k <= i; k++) if (ins[k] instanceof VarInsnNode || ins[k] instanceof IincInsnNode) usesLocals = true;
      if (usesLocals) { rep.append("  ⚠ init statique avec variables locales ").append(owner).append('.').append(f.name).append('\n'); continue; }
      for (int k = j; k <= i; k++) { AbstractInsnNode x = ins[k]; if (x instanceof LineNumberNode || x instanceof FrameNode || x instanceof LabelNode) continue; out.add(x.clone(lm)); }
    }
    // Remplissage des tables de switch sur enum ($SwitchMap$...) : « table[CONST.ordinal()] = n », chacun dans son try/catch
    // comme dans l'original (constante absente => ligne ignorée). Sans ça les tables restent à zéro et les switch tombent
    // tous dans « default » (ex. clic droit : ni bloc ni entité).
    int filled = 0;
    for (int i = 0; i + 4 < ins.length; i++) {
      if (ins[i].getOpcode() != Opcodes.GETSTATIC) continue;
      FieldInsnNode a = (FieldInsnNode) ins[i];
      if (!a.owner.equals(owner) || !a.name.startsWith("$SwitchMap$") || !names.contains(a.name + a.desc)) continue;
      AbstractInsnNode[] seq = new AbstractInsnNode[4]; int k = i + 1, n = 0;
      while (k < ins.length && n < 4) { AbstractInsnNode x = ins[k++]; if (x instanceof LabelNode || x instanceof LineNumberNode || x instanceof FrameNode) continue; seq[n++] = x; }
      if (n < 4 || seq[0].getOpcode() != Opcodes.GETSTATIC || seq[1].getOpcode() != Opcodes.INVOKEVIRTUAL || !((MethodInsnNode) seq[1]).name.equals("ordinal")
        || seq[3].getOpcode() != Opcodes.IASTORE) continue;
      int c = seq[2].getOpcode();
      if (!(c >= Opcodes.ICONST_M1 && c <= Opcodes.ICONST_5) && c != Opcodes.BIPUSH && c != Opcodes.SIPUSH) continue;
      LabelNode start = new LabelNode(), end = new LabelNode(), handler = new LabelNode(), after = new LabelNode();
      out.add(start); out.add(a.clone(null)); for (AbstractInsnNode x : seq) out.add(x.clone(null)); out.add(end);
      out.add(new JumpInsnNode(Opcodes.GOTO, after)); out.add(handler); out.add(new InsnNode(Opcodes.POP)); out.add(after);
      pendingTcb.add(new TryCatchBlockNode(start, end, handler, "java/lang/Throwable")); filled++;
    }
    if (filled > 0) rep.append("tables de switch remplies ").append(owner).append(" : ").append(filled).append('\n');
  }
  /** Blocs try/catch produits par extractStaticInits, à rattacher au <clinit> du porteur. */
  static final List<TryCatchBlockNode> pendingTcb = new ArrayList<>();
  /** Effet net sur la pile (approximatif mais suffisant pour des initialiseurs simples). */
  static int stackDelta(AbstractInsnNode x) {
    int op = x.getOpcode();
    if (x instanceof MethodInsnNode) { MethodInsnNode m = (MethodInsnNode) x; Type t = Type.getMethodType(m.desc); int d = (t.getReturnType().getSize()) - argSize(t); if (op != Opcodes.INVOKESTATIC) d -= 1; return d; }
    if (x instanceof InvokeDynamicInsnNode) { Type t = Type.getMethodType(((InvokeDynamicInsnNode) x).desc); return t.getReturnType().getSize() - argSize(t); }
    if (x instanceof FieldInsnNode) { int s = Type.getType(((FieldInsnNode) x).desc).getSize();
      switch (op) { case Opcodes.GETSTATIC: return s; case Opcodes.PUTSTATIC: return -s; case Opcodes.GETFIELD: return s - 1; default: return -s - 1; } }
    if (x instanceof TypeInsnNode) return op == Opcodes.NEW ? 1 : 0;
    if (x instanceof LdcInsnNode) { Object c = ((LdcInsnNode) x).cst; return (c instanceof Long || c instanceof Double) ? 2 : 1; }
    if (x instanceof IntInsnNode) return op == Opcodes.NEWARRAY ? 0 : 1;
    if (x instanceof VarInsnNode) { switch (op) { case Opcodes.LLOAD: case Opcodes.DLOAD: return 2; case Opcodes.ILOAD: case Opcodes.FLOAD: case Opcodes.ALOAD: return 1; case Opcodes.LSTORE: case Opcodes.DSTORE: return -2; default: return -1; } }
    if (x instanceof MultiANewArrayInsnNode) return 1 - ((MultiANewArrayInsnNode) x).dims;
    switch (op) {
      case Opcodes.ACONST_NULL: case Opcodes.ICONST_M1: case Opcodes.ICONST_0: case Opcodes.ICONST_1: case Opcodes.ICONST_2: case Opcodes.ICONST_3: case Opcodes.ICONST_4: case Opcodes.ICONST_5: case Opcodes.FCONST_0: case Opcodes.FCONST_1: case Opcodes.FCONST_2: case Opcodes.DUP: return 1;
      case Opcodes.LCONST_0: case Opcodes.LCONST_1: case Opcodes.DCONST_0: case Opcodes.DCONST_1: case Opcodes.DUP2: return 2;
      case Opcodes.AASTORE: case Opcodes.IASTORE: case Opcodes.FASTORE: case Opcodes.BASTORE: case Opcodes.CASTORE: case Opcodes.SASTORE: return -3;
      case Opcodes.LASTORE: case Opcodes.DASTORE: return -4;
      case Opcodes.AALOAD: case Opcodes.IALOAD: case Opcodes.FALOAD: case Opcodes.BALOAD: case Opcodes.CALOAD: case Opcodes.SALOAD: return -1;
      case Opcodes.POP: return -1; case Opcodes.POP2: return -2;
      case Opcodes.I2L: case Opcodes.I2D: case Opcodes.F2L: case Opcodes.F2D: return 1;
      case Opcodes.L2I: case Opcodes.L2F: case Opcodes.D2I: case Opcodes.D2F: return -1;
      case Opcodes.IADD: case Opcodes.ISUB: case Opcodes.IMUL: case Opcodes.IDIV: case Opcodes.FADD: case Opcodes.FSUB: case Opcodes.FMUL: case Opcodes.FDIV: case Opcodes.IAND: case Opcodes.IOR: case Opcodes.ISHL: case Opcodes.ISHR: return -1;
      case Opcodes.LADD: case Opcodes.LSUB: case Opcodes.LMUL: case Opcodes.DADD: case Opcodes.DSUB: case Opcodes.DMUL: case Opcodes.DDIV: return -2;
      default: return 0;
    }
  }
  static int argSize(Type t) { int s = 0; for (Type a : t.getArgumentTypes()) s += a.getSize(); return s; }
  /** Méthodes abstraites d'une interface du client (et de ses super-interfaces), lues depuis les classes compilées. */
  static Path clientRoot;
  /** (classe Feather, nom MCP, descripteur Feather) -> nom Feather ; et (nom Feather, descripteur) -> noms MCP possibles. */
  static Map<String, String> fwd = new HashMap<>(); static Map<String, Set<String>> rev = new HashMap<>();
  static void loadNames(Path tiny) throws IOException {
    if (!Files.exists(tiny)) return;
    Map<String, String> cls = new HashMap<>(); List<String[]> ms = new ArrayList<>(); String cur = null;
    for (String l : Files.readAllLines(tiny)) { String[] p = l.split("\t", -1);
      if (p[0].equals("c")) { cur = p[2]; cls.put(p[1], p[2]); }
      else if (p.length > 4 && p[1].equals("m") && cur != null) ms.add(new String[]{cur, p[3], p[2], p[4]}); }
    for (String[] m : ms) { String d = mapDescStr(m[2], cls);
      fwd.put(m[0] + "\t" + m[1] + "\t" + d, m[3]); rev.computeIfAbsent(m[3] + d, k -> new HashSet<>()).add(m[1]); }
  }
  static String mapDescStr(String d, Map<String, String> cls) { StringBuilder b = new StringBuilder(); int i = 0;
    while (i < d.length()) { char c = d.charAt(i); if (c == 'L') { int e = d.indexOf(';', i); String n = d.substring(i + 1, e); b.append('L').append(cls.getOrDefault(n, n)).append(';'); i = e + 1; } else { b.append(c); i++; } }
    return b.toString(); }
  /** Nom Feather d'une méthode MCP, en remontant la hiérarchie vanilla de la classe. */
  static String featherName(String owner, String mcpName, String desc) {
    Deque<String> q = new ArrayDeque<>(List.of(owner)); Set<String> seen = new HashSet<>();
    while (!q.isEmpty()) { String c = q.poll(); if (!seen.add(c)) continue; String n = fwd.get(c + "\t" + mcpName + "\t" + desc); if (n != null) return n;
      ClassNode v = van.get(c); if (v == null) continue; if (v.superName != null) q.add(v.superName); q.addAll(v.interfaces); }
    return null; }
  /** Méthodes (nom+desc) déclarées par une interface du client et ses super-interfaces. */
  static Set<String> itfDeclared(String itf) { Set<String> r = new HashSet<>();
    try { Path p = clientRoot.resolve(itf + ".class"); if (!Files.exists(p)) return r; ClassNode cn = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(cn, ClassReader.SKIP_CODE);
      for (MethodNode m : cn.methods) if ((m.access & Opcodes.ACC_STATIC) == 0) r.add(m.name + m.desc); for (String sup : cn.interfaces) r.addAll(itfDeclared(sup)); } catch (IOException e) { throw new UncheckedIOException(e); }
    return r; }
  /** Appels d'interface du client sous un nom Feather : ramenés au nom déclaré par l'interface. */
  static void fixInterfaceCalls(ClassNode cn) {
    for (MethodNode m : cn.methods) { if (m.instructions == null) continue;
      for (AbstractInsnNode in : m.instructions) { if (!(in instanceof MethodInsnNode) || in.getOpcode() != Opcodes.INVOKEINTERFACE) continue; MethodInsnNode mi = (MethodInsnNode) in;
        if (isMc(mi.owner) || !Files.exists(clientRoot.resolve(mi.owner + ".class"))) continue;
        Set<String> decl = itfDeclared(mi.owner); if (decl.contains(mi.name + mi.desc)) continue;
        for (String cand : rev.getOrDefault(mi.name + mi.desc, Set.of())) if (decl.contains(cand + mi.desc)) { mi.name = cand; break; } } } }
  static Set<String> manualStaticInits = new HashSet<>();
  static List<String[]> itfMethods(String itf) {
    List<String[]> r = new ArrayList<>();
    try { Path p = clientRoot.resolve(itf + ".class"); if (!Files.exists(p)) return r;
      ClassNode cn = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(cn, ClassReader.SKIP_CODE);
      for (MethodNode m : cn.methods) if ((m.access & Opcodes.ACC_STATIC) == 0 && !m.name.startsWith("<")) r.add(new String[]{m.name, m.desc});
      for (String sup : cn.interfaces) r.addAll(itfMethods(sup)); } catch (IOException e) { throw new UncheckedIOException(e); }
    return r;
  }
  static final String OF = "fr/augustusfabric/compat/optifine/";
  /** Génère les classes/membres OptiFine manquants (comportement neutre). Retourne le nombre de membres créés. */
  static int genOptifineStubs(Path clientDir, Path out) throws IOException {
    Map<String, Set<String>> mRefs = new TreeMap<>(), fRefs = new TreeMap<>(); Set<String> classes = new TreeSet<>();
    Map<String, Boolean> staticOf = new HashMap<>();
    List<Path> all = new ArrayList<>(); Files.walk(clientDir).filter(p -> p.toString().endsWith(".class")).forEach(all::add); Files.walk(out.resolve("classes")).filter(p -> p.toString().endsWith(".class")).forEach(all::add);
    for (Path p : all) { ClassNode cn = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(cn, 0); if (cn.name.startsWith(OF)) continue;
      for (FieldNode f : cn.fields) for (String t : typesOf(f.desc)) if (t.startsWith(OF)) classes.add(t);
      for (MethodNode m : cn.methods) { for (String t : typesOf(m.desc)) if (t.startsWith(OF)) classes.add(t); if (m.instructions == null) continue;
        for (AbstractInsnNode in : m.instructions) {
          if (in instanceof MethodInsnNode) { MethodInsnNode mi = (MethodInsnNode) in; for (String t : typesOf(mi.desc)) if (t.startsWith(OF)) classes.add(t);
            if (mi.owner.startsWith(OF)) { classes.add(mi.owner); mRefs.computeIfAbsent(mi.owner, k -> new TreeSet<>()).add(mi.name + mi.desc); staticOf.put(mi.owner + "." + mi.name + mi.desc, mi.getOpcode() == Opcodes.INVOKESTATIC); } }
          else if (in instanceof FieldInsnNode) { FieldInsnNode fi = (FieldInsnNode) in; for (String t : typesOf(fi.desc)) if (t.startsWith(OF)) classes.add(t);
            if (fi.owner.startsWith(OF)) { classes.add(fi.owner); fRefs.computeIfAbsent(fi.owner, k -> new TreeSet<>()).add(fi.name + ":" + fi.desc); staticOf.put(fi.owner + "." + fi.name + ":" + fi.desc, fi.getOpcode() == Opcodes.GETSTATIC || fi.getOpcode() == Opcodes.PUTSTATIC); } }
          else if (in instanceof TypeInsnNode) { String t = ((TypeInsnNode) in).desc; if (t.startsWith(OF)) classes.add(t); }
          else if (in instanceof LdcInsnNode && ((LdcInsnNode) in).cst instanceof Type) { String t = ((Type) ((LdcInsnNode) in).cst).getInternalName(); if (t.startsWith(OF)) classes.add(t); }
        } } }
    int n = 0;
    for (String c : classes) {
      Path hand = clientDir.resolve(c + ".class"); ClassNode cn;
      boolean exists = Files.exists(hand);
      if (exists) { cn = new ClassNode(); new ClassReader(Files.readAllBytes(hand)).accept(cn, 0); }
      else { cn = new ClassNode(); cn.version = Opcodes.V1_8; cn.access = Opcodes.ACC_PUBLIC | Opcodes.ACC_SUPER; cn.name = c; cn.superName = "java/lang/Object";
        MethodNode ct = new MethodNode(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null); ct.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0)); ct.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false)); ct.instructions.add(new InsnNode(Opcodes.RETURN)); ct.maxLocals = 1; ct.maxStack = 1; cn.methods.add(ct); }
      Set<String> have = new HashSet<>(); for (MethodNode m : cn.methods) have.add(m.name + m.desc); for (FieldNode f : cn.fields) have.add(f.name + ":" + f.desc);
      boolean added = false;
      for (String f : fRefs.getOrDefault(c, Set.of())) { if (have.contains(f)) continue; String[] p = f.split(":", 2);
        cn.fields.add(new FieldNode(Opcodes.ACC_PUBLIC | (Boolean.TRUE.equals(staticOf.get(c + "." + f)) ? Opcodes.ACC_STATIC : 0), p[0], p[1], null, null)); n++; added = true; }
      for (String md : mRefs.getOrDefault(c, Set.of())) { if (have.contains(md)) continue; int i = md.indexOf('('); String name = md.substring(0, i), desc = md.substring(i);
        boolean st = Boolean.TRUE.equals(staticOf.get(c + "." + md));
        MethodNode m = new MethodNode(Opcodes.ACC_PUBLIC | (st ? Opcodes.ACC_STATIC : 0), name, desc, null, null);
        if (name.equals("<init>")) { m.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0)); m.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false)); m.instructions.add(new InsnNode(Opcodes.RETURN)); }
        else { Type rt = Type.getReturnType(desc); Type[] args = Type.getArgumentTypes(desc);
          int lv = st ? 0 : 1, pass = -1; for (Type at : args) { if (pass < 0 && rt.getSort() >= Type.ARRAY && at.equals(rt)) pass = lv; lv += at.getSize(); }
          switch (rt.getSort()) {
            case Type.VOID: m.instructions.add(new InsnNode(Opcodes.RETURN)); break;
            case Type.BOOLEAN: case Type.BYTE: case Type.CHAR: case Type.SHORT: case Type.INT: m.instructions.add(new InsnNode(Opcodes.ICONST_0)); m.instructions.add(new InsnNode(Opcodes.IRETURN)); break;
            case Type.LONG: m.instructions.add(new InsnNode(Opcodes.LCONST_0)); m.instructions.add(new InsnNode(Opcodes.LRETURN)); break;
            case Type.FLOAT: m.instructions.add(new InsnNode(Opcodes.FCONST_0)); m.instructions.add(new InsnNode(Opcodes.FRETURN)); break;
            case Type.DOUBLE: m.instructions.add(new InsnNode(Opcodes.DCONST_0)); m.instructions.add(new InsnNode(Opcodes.DRETURN)); break;
            default: if (pass >= 0) m.instructions.add(new VarInsnNode(Opcodes.ALOAD, pass)); else m.instructions.add(new InsnNode(Opcodes.ACONST_NULL)); m.instructions.add(new InsnNode(Opcodes.ARETURN)); } }
        m.maxLocals = 32; m.maxStack = 4; cn.methods.add(m); n++; added = true; }
      if (!exists || added) { Path p = out.resolve("classes").resolve(c + ".class"); Files.createDirectories(p.getParent());
        if (exists) { /* complète la classe écrite à la main : on écrit la version enrichie dans les classes du client */ p = hand; }
        ClassWriter w = new ClassWriter(ClassWriter.COMPUTE_MAXS); cn.accept(w); Files.write(p, w.toByteArray()); }
    }
    return n;
  }
  static List<String> typesOf(String desc) { List<String> r = new ArrayList<>(); Type t = Type.getType(desc);
    List<Type> ts = new ArrayList<>(); if (t.getSort() == Type.METHOD) { ts.add(t.getReturnType()); ts.addAll(Arrays.asList(t.getArgumentTypes())); } else ts.add(t);
    for (Type x : ts) { if (x.getSort() == Type.ARRAY) x = x.getElementType(); if (x.getSort() == Type.OBJECT) r.add(x.getInternalName()); } return r; }
  /** Le corps (ou une de ses lambdas) appelle-t-il le client ? */
  static boolean callsClient(ClassNode c, MethodNode m) {
    if (m.instructions == null) return false;
    for (AbstractInsnNode in : m.instructions) { String o = in instanceof MethodInsnNode ? ((MethodInsnNode) in).owner : in instanceof FieldInsnNode ? ((FieldInsnNode) in).owner : in instanceof TypeInsnNode ? ((TypeInsnNode) in).desc : null;
      if (o != null && (o.startsWith("net/augustus/") || o.startsWith("baritone/") || o.startsWith("com/viaversion") || o.startsWith("net/raphimc"))) return true;
      if (in instanceof InvokeDynamicInsnNode) for (Object ba : ((InvokeDynamicInsnNode) in).bsmArgs) if (ba instanceof Handle && ((Handle) ba).getOwner().equals(c.name) && ((Handle) ba).getName().startsWith("lambda$"))
        for (MethodNode lm : c.methods) if (lm.name.equals(((Handle) ba).getName()) && lm != m && callsClient(c, lm)) return true; }
    return false; }
  /**
   * Extrait de runTick(II) patché le bloc « entrées en jeu » (slots, inventaire, clics, utilisation, cassage)
   * dans une méthode publique augustus$tickInput()V. Bornes : le test player != null qui précède
   * SaveMoveKeys.incrementInGameTicks, jusqu'à sa cible (juste avant isNotInGui).
   */
  static MethodNode extractTickInput(ClassNode src, StringBuilder rep) {
    MethodNode rt = null; for (MethodNode m : src.methods) if (m.name.equals("runTick") && m.desc.equals("(II)V")) rt = m;
    if (rt == null) { rep.append("  ⚠ runTick(II) introuvable\n"); return null; }
    AbstractInsnNode anchor = null;
    for (AbstractInsnNode in : rt.instructions) if (in instanceof MethodInsnNode && ((MethodInsnNode) in).name.equals("incrementInGameTicks")) { anchor = in; break; }
    if (anchor == null) { rep.append("  ⚠ ancre du bloc d'entrées introuvable\n"); return null; }
    JumpInsnNode ifnull = null; for (AbstractInsnNode x = anchor; x != null; x = x.getPrevious()) if (x.getOpcode() == Opcodes.IFNULL) { ifnull = (JumpInsnNode) x; break; }
    AbstractInsnNode getPlayer = null; for (AbstractInsnNode x = ifnull; x != null; x = x.getPrevious()) if (x instanceof FieldInsnNode && ((FieldInsnNode) x).name.equals("player")) { getPlayer = x; break; }
    AbstractInsnNode start = getPlayer; int real = 0;
    for (AbstractInsnNode x = getPlayer.getPrevious(); x != null && real < 3; x = x.getPrevious()) { if (x.getOpcode() >= 0) { real++; start = x; } }
    LabelNode end = ifnull.label;
    // copie
    Map<LabelNode, LabelNode> lm = new HashMap<>(); boolean in = false; List<AbstractInsnNode> seg = new ArrayList<>();
    for (AbstractInsnNode x : rt.instructions) { if (x == start) in = true; if (x == end) break; if (in) { seg.add(x); if (x instanceof LabelNode) lm.put((LabelNode) x, new LabelNode()); } }
    LabelNode endCopy = new LabelNode(); lm.put(end, endCopy);
    MethodNode out = new MethodNode(Opcodes.ACC_PUBLIC, "augustus$tickInput", "()V", null, null);
    for (AbstractInsnNode x : seg) {
      if (x instanceof JumpInsnNode && !lm.containsKey(((JumpInsnNode) x).label)) { rep.append("  ⚠ saut hors du bloc d'entrées\n"); return null; }
      if (x instanceof FrameNode || x instanceof LineNumberNode) continue;
      out.instructions.add(x.clone(lm)); }
    out.instructions.add(endCopy); out.instructions.add(new InsnNode(Opcodes.RETURN));
    if (rt.tryCatchBlocks != null) for (TryCatchBlockNode tc : rt.tryCatchBlocks)
      if (lm.containsKey(tc.start) && lm.containsKey(tc.end) && lm.containsKey(tc.handler)) out.tryCatchBlocks.add(new TryCatchBlockNode(lm.get(tc.start), lm.get(tc.end), lm.get(tc.handler), tc.type));
    out.maxLocals = rt.maxLocals; out.maxStack = rt.maxStack;
    scanCode("Minecraft.augustus$tickInput", out);
    rep.append("bloc d'entrées extrait : ").append(out.instructions.size()).append(" instructions\n");
    return out;
  }
  static void box(InsnList l, Type t) {
    String w; switch (t.getSort()) { case Type.BOOLEAN: w = "java/lang/Boolean"; break; case Type.BYTE: w = "java/lang/Byte"; break; case Type.CHAR: w = "java/lang/Character"; break;
      case Type.SHORT: w = "java/lang/Short"; break; case Type.INT: w = "java/lang/Integer"; break; case Type.LONG: w = "java/lang/Long"; break; case Type.FLOAT: w = "java/lang/Float"; break; case Type.DOUBLE: w = "java/lang/Double"; break; default: return; }
    l.add(new MethodInsnNode(Opcodes.INVOKESTATIC, w, "valueOf", "(" + t.getDescriptor() + ")L" + w + ";", false)); }
  static byte[] bytes(ClassNode cn) { ClassWriter w = new ClassWriter(0); cn.accept(w); return w.toByteArray(); }
  static Map<String, String[]> hier = new HashMap<>(); // nom -> {super, interface?}
  static void addHier(ClassNode c) { hier.put(c.name, new String[]{c.superName, (c.access & Opcodes.ACC_INTERFACE) != 0 ? "i" : "c"}); }
  static String superOf(String n) { String[] h = hier.get(n); if (h != null) return h[0];
    try { ClassNode j = new ClassNode(); new ClassReader(n).accept(j, ClassReader.SKIP_CODE); addHier(j); return j.superName; } catch (Exception e) { return "java/lang/Object"; } }
  static boolean isItf(String n) { superOf(n); String[] h = hier.get(n); return h != null && h[1].equals("i"); }
  static class FrameWriter extends ClassWriter {
    FrameWriter() { super(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS); }
    @Override protected String getCommonSuperClass(String a, String b) {
      if (isItf(a) || isItf(b)) return "java/lang/Object";
      Set<String> anc = new HashSet<>(); for (String c = a; c != null; c = superOf(c)) anc.add(c);
      for (String c = b; c != null; c = superOf(c)) if (anc.contains(c)) return c;
      return "java/lang/Object"; }
  }
  static byte[] bytesFrames(ClassNode cn) { ClassWriter w = new FrameWriter(); cn.accept(w); return w.toByteArray(); }
  static void write(Path out, ClassNode cn, org.objectweb.asm.commons.Remapper rm, String mixinTarget) throws IOException {
    ClassNode r = new ClassNode(); cn.accept(new org.objectweb.asm.commons.ClassRemapper(r, rm));
    fixInterfaceCalls(r); redirectStatics(r); boolean ct = redirectCtors(r); collectAw(mixinTarget != null ? mixinTarget : r.name, r);
    Path p = out.resolve("classes").resolve(r.name + ".class"); Files.createDirectories(p.getParent());
    boolean needFrames = ct || r.methods.stream().anyMatch(x -> x.name.equals("augustus$tickInput") || (x.tryCatchBlocks != null && !x.tryCatchBlocks.isEmpty() && x.name.equals("<clinit>")));
    ClassWriter w = needFrames ? new FrameWriter() : new ClassWriter(ClassWriter.COMPUTE_MAXS); r.accept(w); Files.write(p, w.toByteArray());
  }
}
