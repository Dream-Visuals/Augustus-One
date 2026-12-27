package net.augustus.cosmetics.render;

import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;

public class CosmeticOverlayDrawer {
   public static void drawTexturedQuad(float f, float f2, float f3, float f4) {
      float f5 = 0.0F;
      float f6 = 0.0F;
      float f7 = f3 - f;
      float f8 = f4 - f2;
      float f9 = 0.00390625F;
      float f10 = 0.00390625F;
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      worldRenderer.m_90389466(7, C_90362304.f_42968381);
      worldRenderer.m_07150154(f + 0.0, f2 + f8, 0.0).m_37170459((float)(f5 + 0.0) * f9, (f6 + f8) * f10).m_27858740();
      worldRenderer.m_07150154(f + f7, f2 + f8, 0.0).m_37170459((f5 + f7) * f9, (f6 + f8) * f10).m_27858740();
      worldRenderer.m_07150154(f + f7, f2 + 0.0, 0.0).m_37170459((f5 + f7) * f9, (float)(f6 + 0.0) * f10).m_27858740();
      worldRenderer.m_07150154(f + 0.0, f2 + 0.0, 0.0).m_37170459((float)(f5 + 0.0) * f9, (float)(f6 + 0.0) * f10).m_27858740();
      instance.m_70070273();
   }

   public static void drawScaledOverlay(float f, float f2, float f3, float f4, float f5, float f6, float f7, int n) {
      float f8 = f5 / f3;
      float f9 = f6 / f4;
      C_37925375.m_55305366();
      C_37925375.m_55521633(f8, f9, 0.0);
      if (f7 < 1.0F || n != -1) {
         C_37925375.m_65692258();
         C_37925375.m_94088189();
         if (n != -1) {
            C_37925375.m_64365553((n >> 16 & 0xFF) / 255.0F, (n >> 8 & 0xFF) / 255.0F, (n & 0xFF) / 255.0F, f7);
         } else {
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, f7);
         }
      }

      drawTexturedQuad(f / f8, f2 / f9, f / f8 + f3, f2 / f9 + f4);
      if (f7 < 1.0F || n != -1) {
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      }

      C_37925375.m_23590488();
   }
}
