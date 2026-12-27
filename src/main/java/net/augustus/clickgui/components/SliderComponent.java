package net.augustus.clickgui.components;

import java.io.IOException;
import net.augustus.font.CustomFontUtil;
import net.augustus.render.RenderUtil;
import net.minecraft.unmapped.C_45510667;

public class SliderComponent extends GuiComponent {
   public int sliderWidth;
   public boolean dragging = false;
   public int clickY;
   public int sliderHeight;
   public int clickX = 0;

   @Override
   public void mouseClickMove(int mouseX2, int mouseY2, int clickedMouseButton, long timeSinceLastClick) {
      if (clickedMouseButton == 0 && RenderUtil.isHovered(this.x, this.y, this.sliderWidth, this.sliderHeight, this.clickX, this.clickY)) {
         this.dragging = true;
      }
   }

   public int getClickX() {
      return this.clickX;
   }

   public double drawSlider(
      int n, int n2, int n3, int n4, int n5, int n6, double d, double d2, double d3, int n7, CustomFontUtil customFontUtil, int n8, int n9
   ) {
      super.updateLayout(n, n2, n5, n6, customFontUtil);
      this.sliderWidth = n3;
      this.sliderHeight = n4;
      RenderUtil.drawRectOutline(n, n2, n + n3, n2 + n4, 2.0F, n8);
      if (d == Double.MAX_VALUE) {
         d = 0.0;
      }

      if (this.dragging && RenderUtil.isHovered(n, n2, n3, n4, this.clickX, this.clickY)) {
         d = d2 + C_45510667.m_07556073((double)(n5 - n) / n3, 0.0, 1.0) * (d3 - d2);
      }

      d = this.roundToDecimalPlaces(d, n7);
      RenderUtil.drawRect(
         (double)(n + 2), (double)(n2 + 2), n + 2 + C_45510667.m_07556073((d - d2) / (d3 - d2), 0.0, 1.0) * (n3 - 3), (double)(n2 + n4 - 2), n9
      );
      return d;
   }

   @Override
   public void mouseClicked(int mouseX2, int mouseY2, int mouseButton) throws IOException {
      this.clickX = mouseX2;
      this.clickY = mouseY2;
   }

   public void setDragging(boolean flag) {
      this.dragging = flag;
   }

   public int getSliderHeight() {
      return this.sliderHeight;
   }

   public boolean isDragging() {
      return this.dragging;
   }

   public SliderComponent() {
      this.clickY = 0;
   }

   private double roundToDecimalPlaces(double d, int n) {
      if (n == 0) {
         return (int)d;
      } else {
         double d2 = Math.pow(10.0, n);
         return Math.round(d * d2) / d2;
      }
   }

   @Override
   public void mouseReleased(int mouseX2, int mouseY2, int state) {
      this.dragging = false;
      this.clickX = Integer.MAX_VALUE;
      this.clickY = Integer.MAX_VALUE;
   }

   public int getSliderWidth() {
      return this.sliderWidth;
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) throws IOException {
      if (keyCode == 1) {
         this.dragging = false;
      }
   }

   @Override
   public void onClose() {
      this.dragging = false;
      this.clickX = Integer.MAX_VALUE;
      this.clickY = Integer.MAX_VALUE;
   }

   public int getClickY() {
      return this.clickY;
   }
}
