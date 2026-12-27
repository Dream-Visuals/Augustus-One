package net.augustus.font;

public interface IFontRenderer {
   float getFontHeight();

   int getStringWidth(String var1);

   int drawString(String var1, float var2, float var3, int var4);
}
