package net.augustus.utils.file;

import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

public class JarResourceListingUtil {
   public static ArrayList<String> listResourceEntries(String str) {
      ArrayList list = new ArrayList();

      try {
         String prefix = "assets/augustus/" + str.replace('\\', '/');

         while (prefix.endsWith("/")) {
            prefix = prefix.substring(0, prefix.length() - 1);
         }

         URL loc = JarResourceListingUtil.class.getProtectionDomain().getCodeSource().getLocation();
         if (loc == null) {
            return list;
         } else {
            File codeFile = new File(loc.toURI());
            if (codeFile.isDirectory()) {
               Path dir = codeFile.toPath().resolve(prefix);
               if (Files.isDirectory(dir)) {
                  Stream<Path> stream = Files.list(dir);

                  try {
                     stream.forEach(p -> list.add(p.getFileName().toString()));
                  } catch (Throwable e) {
                     if (stream != null) {
                        try {
                           stream.close();
                        } catch (Throwable e2) {
                           e2.addSuppressed(e2);
                        }
                     }

                     throw e;
                  }

                  if (stream != null) {
                     stream.close();
                  }
               }

               return list;
            } else {
               if (codeFile.isFile()) {
                  JarFile jarFile = new JarFile(codeFile);

                  try {
                     String dirPrefix = prefix + "/";
                     Set<String> seen = new LinkedHashSet<>();
                     Enumeration<JarEntry> entries = jarFile.entries();

                     while (entries.hasMoreElements()) {
                        String name = entries.nextElement().getName();
                        if (name.startsWith(dirPrefix) && name.length() > dirPrefix.length()) {
                           String rest = name.substring(dirPrefix.length());
                           int slash = rest.indexOf(47);
                           String child = slash >= 0 ? rest.substring(0, slash) : rest;
                           if (!child.isEmpty() && seen.add(child)) {
                              list.add(child);
                           }
                        }
                     }
                  } catch (Throwable e) {
                     try {
                        jarFile.close();
                     } catch (Throwable e3) {
                        e3.addSuppressed(e3);
                     }

                     throw e;
                  }

                  jarFile.close();
               }

               return list;
            }
         }
      } catch (Exception e) {
         e.printStackTrace();
         return list;
      }
   }
}
