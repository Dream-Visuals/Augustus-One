package net.augustus.cosmetics.render;

import net.augustus.cosmetics.CosmeticMathHelper;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_94760802;

public class CloakRenderer {
   private C_94760802 cloakModel;

   private void initCloakModel(C_06682593 modelPlayer) {
      this.cloakModel = new C_94760802(modelPlayer, 0, 0);
      this.cloakModel.m_92004176(22, 17);
      this.cloakModel.m_31532571(-5.0F, 0.0F, -1.0F, 10, 16, 1, false);
   }

   public void renderCloak(C_23527099 clientPlayer, C_82920792 textureManager, C_06682593 modelPlayer, C_22168528 location, float f) {
      if (this.cloakModel == null) {
         this.initCloakModel(modelPlayer);
      }

      C_37925375.m_55305366();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      textureManager.m_69671809(location);
      if (clientPlayer.m_40164672()) {
         C_37925375.m_36201038(0.0F, 0.2F, 0.0F);
      }

      C_37925375.m_36201038(0.0F, 0.0F, 0.125F);
      double d = clientPlayer.f_99890177
         + (clientPlayer.f_22466577 - clientPlayer.f_99890177) * f
         - (clientPlayer.f_59999765 + (clientPlayer.f_78826675 - clientPlayer.f_59999765) * f);
      double d2 = clientPlayer.f_62909408
         + (clientPlayer.f_60272612 - clientPlayer.f_62909408) * f
         - (clientPlayer.f_90348373 + (clientPlayer.f_31030949 - clientPlayer.f_90348373) * f);
      double d3 = clientPlayer.f_49011524
         + (clientPlayer.f_22361063 - clientPlayer.f_49011524) * f
         - (clientPlayer.f_88346412 + (clientPlayer.f_97691941 - clientPlayer.f_88346412) * f);
      float f2 = clientPlayer.f_14416847 + (clientPlayer.f_21972499 - clientPlayer.f_14416847) * f;
      double d4 = CosmeticMathHelper.sin(f2 * (float) Math.PI / 180.0F);
      double d5 = -CosmeticMathHelper.cos(f2 * (float) Math.PI / 180.0F);
      float f3 = (float)d2 * 10.0F;
      f3 = CosmeticMathHelper.clampFloat(f3, -6.0F, 32.0F);
      float f4 = (float)(d * d4 + d3 * d5) * 100.0F;
      float f5 = (float)(d * d5 - d3 * d4) * 100.0F;
      if (f4 < 0.0F) {
         f4 = 0.0F;
      }

      if (f4 >= 130.0F) {
         f4 = 130.0F + (f4 - 180.0F) * 0.2F;
      }

      float f6 = clientPlayer.f_50213638 + (clientPlayer.f_03780072 - clientPlayer.f_50213638) * f;
      f3 += CosmeticMathHelper.sin((clientPlayer.f_47980428 + (clientPlayer.f_37851489 - clientPlayer.f_47980428) * f) * 6.0F) * 32.0F * f6;
      if (clientPlayer.m_40164672()) {
         f3 += 25.0F;
      }

      C_37925375.m_51248307(6.0F + f4 / 2.0F + f3, 1.0F, 0.0F, 0.0F);
      C_37925375.m_51248307(f5 / 2.0F, 0.0F, 0.0F, 1.0F);
      C_37925375.m_51248307(-f5 / 2.0F, 0.0F, 1.0F, 0.0F);
      C_37925375.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
      if (clientPlayer.m_40164672()) {
         C_37925375.m_77345436(1.0F, 1.0F, 1.11F);
         C_37925375.m_36201038(0.0F, -0.06F, 0.0F);
      }

      C_37925375.m_77345436(1.01F, 1.01F, 1.01F);
      this.cloakModel.m_71968273(0.0625F);
      C_37925375.m_23590488();
   }
}
