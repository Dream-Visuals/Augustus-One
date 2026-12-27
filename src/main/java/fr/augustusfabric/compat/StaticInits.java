package fr.augustusfabric.compat;

import fr.augustusfabric.added.TextRendererStatics;
import java.util.Arrays;

public final class StaticInits {
   public static final String CHARS = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000";

   private StaticInits() {
   }

   public static void TextRendererStatics() {
      int[] colors = new int[128];
      Arrays.fill(colors, -1);
      String codes = "0123456789abcdefklmnor";

      for (int i = 0; i < codes.length(); i++) {
         char ch = codes.charAt(i);
         colors[ch] = i;
         colors[Character.toLowerCase(ch)] = i;
      }

      TextRendererStatics.COLOR_CODE_LOOKUP = colors;

      char max = 0;
      for (int i = 0; i < CHARS.length(); i++) {
         if (CHARS.charAt(i) > max) {
            max = CHARS.charAt(i);
         }
      }

      int[] ascii = new int[max + 1];
      Arrays.fill(ascii, -1);

      for (int i = 0; i < CHARS.length(); i++) {
         if (ascii[CHARS.charAt(i)] == -1) {
            ascii[CHARS.charAt(i)] = i;
         }
      }

      TextRendererStatics.ASCII_CHAR_LOOKUP = ascii;
   }
}
