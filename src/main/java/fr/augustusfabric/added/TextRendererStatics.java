package fr.augustusfabric.added;

import fr.augustusfabric.compat.StaticInits;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Pattern;

public final class TextRendererStatics {
   public static int[] ASCII_CHAR_LOOKUP;
   public static int[] COLOR_CODE_LOOKUP = new int[128];
   public static char[] REGEX_SPECIAL_CHARS = new char[]{'\\', '^', '$', '.', '|', '?', '*', '+', '(', ')', '[', ']', '{', '}'};

   public static String replaceWithCachedPattern(
      String str, String str2, String str3, Supplier supplier, Supplier supplier2, Consumer<Pattern> consumer, boolean flag
   ) {
      Pattern pattern = (Pattern)supplier.get();
      if (pattern == null || !((String)supplier2.get()).equals(str2)) {
         byte b = 82;
         if (flag) {
            String str4 = "(?:§(?:[0-9]|a|b|c|d|e|f|k|l|m|n|o|r|)|-)*";
            StringBuilder sb = new StringBuilder(str2.length() * (str4.length() + 1));

            for (int i = 0; i < str2.length(); i++) {
               char ch = str2.charAt(i);

               for (char ch2 : REGEX_SPECIAL_CHARS) {
                  if (ch2 == ch) {
                     sb.append("\\");
                     break;
                  }
               }

               sb.append(str2.charAt(i));
               if (ch == '-') {
                  sb.append('?');
               }

               sb.append(str4);
            }

            str2 = sb.substring(0, sb.length() - str4.length()).toString();
            b = 66;
         }

         consumer.accept(pattern = Pattern.compile(str2, b));
      }

      return pattern.matcher(str).replaceAll(str3);
   }

   static {
      StaticInits.TextRendererStatics();
   }
}
