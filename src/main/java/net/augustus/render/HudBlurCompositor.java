package net.augustus.render;

import net.augustus.utils.interfaces.MC;
import net.augustus.utils.render.BlurShadowManager;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;

public final class HudBlurCompositor implements MC {
   public static void beginHudCapture() {
      if (BlurShadowManager.isShadersCompatible()) {
         BlurShadowManager.beginHudComposition();
         C_37925375.m_50954362(0.0F, 0.0F, 0.0F, 0.0F);
         mc.m_17688331().m_33031986(true);
         C_37925375.m_10221654(16640);
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 771);
      }
   }

   private static void drawHudFramebufferOverlay(C_43718703 sr) {
      C_37925375.m_94088189();
      C_37925375.m_12614319(1, 771);
      C_37925375.m_21251773();
      C_37925375.m_34926523();
      C_37925375.m_52015173();
      C_37925375.m_33736929();
      C_06196994 blurFramebuffer = mc.blurFramebuffer;
      blurFramebuffer.m_69513026();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      float f = (float)blurFramebuffer.f_18064323 / blurFramebuffer.f_30707394;
      float f2 = (float)blurFramebuffer.f_76989541 / blurFramebuffer.f_78498832;
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      worldRenderer.m_90389466(7, C_90362304.f_42968381);
      double scaledWidthDouble = sr.m_31221441();
      double scaledHeightDouble = sr.m_98453558();
      worldRenderer.m_07150154(0.0, scaledHeightDouble, 0.0).m_37170459(0.0, 0.0).m_27858740();
      worldRenderer.m_07150154(scaledWidthDouble, scaledHeightDouble, 0.0).m_37170459(f, 0.0).m_27858740();
      worldRenderer.m_07150154(scaledWidthDouble, 0.0, 0.0).m_37170459(f, f2).m_27858740();
      worldRenderer.m_07150154(0.0, 0.0, 0.0).m_37170459(0.0, f2).m_27858740();
      instance.m_70070273();
      blurFramebuffer.m_45321787();
      C_37925375.m_62426402();
      C_37925375.m_65692258();
   }

   private HudBlurCompositor() {
   }

   public static void compositeHud(C_43718703 sr, boolean flag, Runnable runnable) {
      BlurShadowManager.endHudComposition();
      if (!BlurShadowManager.isShadersCompatible()) {
         if (runnable != null) {
            runnable.run();
         }

         C_37925375.m_62426402();
         C_37925375.m_65692258();
         C_37925375.m_72824863();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      } else {
         BlurShadowManager.endHudComposition();
         mc.m_17688331().m_33031986(true);
         BlurShadowManager.flushRenderQueues(sr, flag);
         mc.f_19113424.setupOverlayRendering(sr);
         if (runnable != null) {
            runnable.run();
         }

         drawHudFramebufferOverlay(sr);
      }
   }
}
