package wdl.gui;

import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_23014920;

public class GuiNumericTextField extends C_16178213 {
   private String lastSafeText = "0";

   public void m_31911570(String str) {
      String str2;
      try {
         str2 = String.valueOf(Integer.parseInt("0" + str));
      } catch (NumberFormatException e) {
         str2 = this.lastSafeText;
      }

      super.m_31911570(str2);
      this.lastSafeText = str2;
   }

   public int getValue() {
      try {
         return Integer.parseInt("0" + this.m_79292215());
      } catch (NumberFormatException e) {
         e.printStackTrace();
         return 0;
      }
   }

   public String m_79292215() {
      String text2 = super.m_79292215();

      try {
         return String.valueOf(Integer.parseInt("0" + text2));
      } catch (NumberFormatException e) {
         this.m_31911570(this.lastSafeText);
         return this.lastSafeText;
      }
   }

   public void m_30049367() {
      try {
         Integer.parseInt("0" + this.m_79292215());
         this.lastSafeText = this.m_79292215();
      } catch (NumberFormatException e) {
         this.m_31911570(this.lastSafeText);
      }

      super.m_30049367();
   }

   public void setValue(int n) {
      String str = String.valueOf(n);
      this.lastSafeText = str;
      this.m_31911570(str);
   }

   public GuiNumericTextField(int n, C_23014920 fontRenderer, int n2, int n3, int n4, int n5) {
      super(n, fontRenderer, n2, n3, n4, n5);
      this.m_31911570("0");
   }
}
