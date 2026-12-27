package wdl.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_85125467;

public class GuiSlider extends C_85125467 {
   private float sliderValue;
   private boolean dragging;
   private final String text;
   private final int max;

   public void setValue(int n) {
      this.sliderValue = (float)n / this.max;
      this.f_35112386 = C_38554624.m_54126296(this.text, new Object[]{this.getValue()});
   }

   public GuiSlider(int n, int n2, int n3, int n4, int n5, String str, int n6, int n7) {
      super(n, n2, n3, n4, n5, str);
      this.text = str;
      this.max = n7;
      this.setValue(n6);
   }

   public void m_77395853(Minecraft mc, int n, int n2) {
      if (this.f_59331544) {
         if (this.dragging) {
            this.sliderValue = (float)(n - (this.f_99054304 + 4)) / (this.f_64784750 - 8);
            this.sliderValue = C_45510667.m_08389758(this.sliderValue, 0.0F, 1.0F);
            this.dragging = true;
            this.f_35112386 = C_38554624.m_54126296(this.text, new Object[]{this.getValue()});
         }

         mc.m_65924382().m_69671809(f_57413165);
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         if (this.f_89460239) {
            this.m_66359748(this.f_99054304 + (int)(this.sliderValue * (this.f_64784750 - 8)), this.f_24716782, 0, 66, 4, 20);
            this.m_66359748(this.f_99054304 + (int)(this.sliderValue * (this.f_64784750 - 8)) + 4, this.f_24716782, 196, 66, 4, 20);
         } else {
            this.m_66359748(this.f_99054304 + (int)(this.sliderValue * (this.f_64784750 - 8)), this.f_24716782, 0, 46, 4, 20);
            this.m_66359748(this.f_99054304 + (int)(this.sliderValue * (this.f_64784750 - 8)) + 4, this.f_24716782, 196, 46, 4, 20);
         }
      }
   }

   public int getValue() {
      return (int)(this.sliderValue * this.max);
   }

   public int m_12559000(boolean flag) {
      return 0;
   }

   public void m_77579459(int n, int n2) {
      this.dragging = false;
   }

   public boolean m_07260289(Minecraft mc, int n, int n2) {
      if (super.m_07260289(mc, n, n2)) {
         this.sliderValue = (float)(n - (this.f_99054304 + 4)) / (this.f_64784750 - 8);
         this.sliderValue = C_45510667.m_08389758(this.sliderValue, 0.0F, 1.0F);
         this.f_35112386 = C_38554624.m_54126296(this.text, new Object[]{this.getValue()});
         this.dragging = true;
         return true;
      } else {
         return false;
      }
   }
}
