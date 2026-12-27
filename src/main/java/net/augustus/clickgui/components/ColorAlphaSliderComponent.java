package net.augustus.clickgui.components;

import java.awt.Color;
import net.augustus.font.CustomFontUtil;
import net.augustus.render.RenderUtil;
import net.minecraft.unmapped.C_45510667;

public class ColorAlphaSliderComponent extends SliderComponent {
   public double drawAlphaSlider(
      int n, int n2, int n3, int n4, int n5, int n6, double d, double d2, double d3, int n7, CustomFontUtil customFontUtil, int n8, float[] floats
   ) {
      super.updateLayout(n, n2, n5, n6, customFontUtil);
      int n9 = n3 - 1;
      int n10 = n + 1;
      this.sliderWidth = n3;
      this.sliderHeight = n4;

      for (int i = 0; i < n9; i++) {
         Color color = new Color(Color.getHSBColor(floats[0], floats[1], floats[2]).getRGB());
         int n11 = n10 + i;
         RenderUtil.drawBatchedRect(
            n11, n2, n10 + 1 + i, n2 + n4, color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, (float)i / n9, i == n9 - 1
         );
      }

      RenderUtil.drawRectOutline(n, n2, n + n3, n2 + n4, 2.0F, n8);
      if (this.dragging && RenderUtil.isHovered(n, n2, n3, n4, this.clickX, this.clickY)) {
         d = d2 + C_45510667.m_07556073((double)(n5 - n10) / n9, 0.0, 1.0) * (d3 - d2);
      }

      double d5 = n10 + C_45510667.m_07556073((d - d2) / (d3 - d2), 0.0, 1.0) * (n9 - 2);
      RenderUtil.drawRect(d5, (double)(n2 + 1), d5 + 2.0, (double)(n2 + n4 - 1), Color.black.getRGB());
      return C_45510667.m_07556073(d, 0.0, 255.0);
   }
}
