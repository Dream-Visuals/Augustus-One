package wdl.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.math.MathHelper;

public class GuiSlider extends ButtonWidget {
   private float sliderValue;
   private boolean dragging;
   private final String text;
   private final int max;

   public void setValue(int n) {
      this.sliderValue = (float)n / this.max;
      this.message = I18n.translate(this.text, this.getValue());
   }

   public GuiSlider(int n, int n2, int n3, int n4, int n5, String str, int n6, int n7) {
      super(n, n2, n3, n4, n5, str);
      this.text = str;
      this.max = n7;
      this.setValue(n6);
   }

   @Override
   public void renderBackground(Minecraft mc, int n, int n2) {
      if (this.visible) {
         if (this.dragging) {
            this.sliderValue = (float)(n - (this.x + 4)) / (this.width - 8);
            this.sliderValue = MathHelper.clamp(this.sliderValue, 0.0F, 1.0F);
            this.dragging = true;
            this.message = I18n.translate(this.text, this.getValue());
         }

         mc.getTextureManager().bind(WIDGETS_LOCATION);
         GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
         if (this.active) {
            this.drawTexture(this.x + (int)(this.sliderValue * (this.width - 8)), this.y, 0, 66, 4, 20);
            this.drawTexture(this.x + (int)(this.sliderValue * (this.width - 8)) + 4, this.y, 196, 66, 4, 20);
         } else {
            this.drawTexture(this.x + (int)(this.sliderValue * (this.width - 8)), this.y, 0, 46, 4, 20);
            this.drawTexture(this.x + (int)(this.sliderValue * (this.width - 8)) + 4, this.y, 196, 46, 4, 20);
         }
      }
   }

   public int getValue() {
      return (int)(this.sliderValue * this.max);
   }

   @Override
   public int getYImage(boolean flag) {
      return 0;
   }

   @Override
   public void mouseReleased(int n, int n2) {
      this.dragging = false;
   }

   @Override
   public boolean mouseClicked(Minecraft mc, int n, int n2) {
      if (super.mouseClicked(mc, n, n2)) {
         this.sliderValue = (float)(n - (this.x + 4)) / (this.width - 8);
         this.sliderValue = MathHelper.clamp(this.sliderValue, 0.0F, 1.0F);
         this.message = I18n.translate(this.text, this.getValue());
         this.dragging = true;
         return true;
      } else {
         return false;
      }
   }
}
