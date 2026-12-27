package build;
import org.objectweb.asm.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
public class Aw {
  static Map<String,Integer> classes=new HashMap<>();
  static Map<String,Integer> members=new HashMap<>();
  public static void main(String[] a) throws Exception {
    for(String line: Files.readAllLines(Paths.get(a[2]))) {
      String[] p=line.split("\t");
      if(p.length<3) continue;
      int acc=p[0].equals("accessible")?Opcodes.ACC_PUBLIC:p[0].equals("extendable")?Opcodes.ACC_PUBLIC|Opcodes.ACC_PROTECTED:-1;
      if(acc<0) continue;
      if(p[1].equals("class")) classes.put(p[2],acc);
      else if(p.length>=5) members.put(p[2]+"."+p[3]+p[4],acc);
    }
    ZipFile in=new ZipFile(a[0]);
    ZipOutputStream out=new ZipOutputStream(new FileOutputStream(a[1]));
    Enumeration<? extends ZipEntry> e=in.entries();
    while(e.hasMoreElements()){
      ZipEntry en=e.nextElement();
      byte[] data=read(in.getInputStream(en));
      if(en.getName().endsWith(".class")){
        String name=en.getName().substring(0,en.getName().length()-6);
        ClassReader cr=new ClassReader(data);
        ClassWriter cw=new ClassWriter(0);
        cr.accept(new ClassVisitor(Opcodes.ASM9,cw){
          public void visit(int v,int acc,String n,String s,String sup,String[] itf){
            Integer t=classes.get(n);
            if(t!=null) acc=(acc&~(Opcodes.ACC_PRIVATE|Opcodes.ACC_PROTECTED))|Opcodes.ACC_PUBLIC;
            super.visit(v,acc,n,s,sup,itf);
          }
          public void visitInnerClass(String n,String o,String i,int acc){
            Integer t=classes.get(n);
            if(t!=null) acc=(acc&~(Opcodes.ACC_PRIVATE|Opcodes.ACC_PROTECTED))|Opcodes.ACC_PUBLIC;
            super.visitInnerClass(n,o,i,acc);
          }
          public FieldVisitor visitField(int acc,String n,String d,String s,Object val){
            Integer t=members.get(cr.getClassName()+"."+n+d);
            if(t!=null) acc=(acc&~(Opcodes.ACC_PRIVATE|Opcodes.ACC_PROTECTED|Opcodes.ACC_FINAL))|Opcodes.ACC_PUBLIC;
            return super.visitField(acc,n,d,s,val);
          }
          public MethodVisitor visitMethod(int acc,String n,String d,String s,String[] ex){
            Integer t=members.get(cr.getClassName()+"."+n+d);
            if(t!=null) acc=(acc&~(Opcodes.ACC_PRIVATE|Opcodes.ACC_PROTECTED|Opcodes.ACC_FINAL))|Opcodes.ACC_PUBLIC;
            return super.visitMethod(acc,n,d,s,ex);
          }
        },0);
        data=cw.toByteArray();
      }
      out.putNextEntry(new ZipEntry(en.getName()));
      out.write(data);
      out.closeEntry();
    }
    out.close();
  }
  static byte[] read(InputStream in) throws Exception {
    ByteArrayOutputStream b=new ByteArrayOutputStream();
    byte[] buf=new byte[8192]; int n;
    while((n=in.read(buf))>0) b.write(buf,0,n);
    return b.toByteArray();
  }
}
