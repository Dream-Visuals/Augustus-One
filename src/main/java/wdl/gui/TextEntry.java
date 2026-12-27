package wdl.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_90932323.C_14718929;

public class TextEntry implements C_14718929 {
   private final String text;
   private final int color;
   public final Minecraft mc;

   public TextEntry(Minecraft mc2, String str, int n) {
      this.mc = mc2;
      this.text = str;
      this.color = n;
   }

   public void m_70745151(int n, int n2, int n3, int n4, int n5, int n6) {
   }

   public TextEntry(Minecraft mc2, String str) {
      this(mc2, str, 1048575);
   }

   public void m_79286027(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      if (n3 >= 0) {
         Utils.drawStringWithShadow(this.text, n2, n3 + 1, this.color);
      }
   }

   public void m_25078459(int n, int n2, int n3) {
   }

   public boolean m_33696468(int n, int n2, int n3, int n4, int n5, int n6) {
      return false;
   }
}
