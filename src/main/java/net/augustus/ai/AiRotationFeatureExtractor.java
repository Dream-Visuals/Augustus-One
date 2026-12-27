package net.augustus.ai;

import net.augustus.ClientManagers;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;

public final class AiRotationFeatureExtractor {
   private AiRotationFeatureExtractor() {
   }

   public static float[] extractFeatures(C_57778754 player, C_74425583 entity, AiRotationFeatureState aiRotationFeatureState) {
      if (!aiRotationFeatureState.isInitialized()) {
         aiRotationFeatureState.initialize(player, entity);
      }

      double posX = player.f_78826675;
      double d = player.f_31030949 + player.m_75246573();
      double posZ = player.f_97691941;
      double posX2 = entity.f_78826675;
      double d2 = entity.f_31030949 + entity.m_75246573();
      double posZ2 = entity.f_97691941;
      double d3 = posX2 - posX;
      double d4 = d2 - d;
      double d5 = posZ2 - posZ;
      double d6 = Math.hypot(d3, d5);
      double d7 = Math.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
      float yaw = ClientManagers.rotationController.getPreviousRotation().yaw;
      float pitch = ClientManagers.rotationController.getPreviousRotation().pitch;
      float f2 = C_45510667.m_83449261((float)Math.toDegrees(-Math.atan2(d3, d5)) - yaw);
      float f4 = (float)Math.toDegrees(-Math.atan2(d4, d6)) - pitch;
      float f5 = (float)d7;
      float f6 = (float)(entity.f_78826675 - aiRotationFeatureState.getPrevTargetX());
      float f7 = (float)(entity.f_31030949 - aiRotationFeatureState.getPrevTargetY());
      float f8 = (float)(entity.f_97691941 - aiRotationFeatureState.getPrevTargetZ());
      float f9 = entity.f_47825615 ? 1.0F : 0.0F;
      float f10 = entity.f_51635995 == 10 && aiRotationFeatureState.getPrevTargetHurtTime() != 10 ? 1.0F : 0.0F;
      float f11 = player.f_51635995 == 10 && aiRotationFeatureState.getPrevPlayerHurtTime() != 10 ? 1.0F : 0.0F;
      boolean onGround = player.f_47825615;
      double motionY = player.f_35148123;
      boolean isPrevPlayerOnGround = aiRotationFeatureState.isPrevPlayerOnGround();
      String str;
      if (onGround && !isPrevPlayerOnGround) {
         str = "ground";
      } else if (!onGround && isPrevPlayerOnGround && motionY > 0.0) {
         str = "ascending";
      } else if (!onGround && motionY > 0.0) {
         str = "ascending";
      } else if (!onGround && motionY <= 0.0 && motionY > -0.1) {
         str = "peak";
      } else if (!onGround && motionY <= -0.1) {
         str = "descending";
      } else if (onGround) {
         str = "ground";
      } else {
         str = aiRotationFeatureState.getJumpPhase();
      }

      float f12 = "ground".equals(str) ? 1.0F : 0.0F;
      float f13 = "ascending".equals(str) ? 1.0F : 0.0F;
      float f14 = "peak".equals(str) ? 1.0F : 0.0F;
      float f15 = "descending".equals(str) ? 1.0F : 0.0F;
      Minecraft minecraft = Minecraft.m_20213497();
      float f16 = minecraft.f_58088711.f_15607202.m_70603120() ? 1.0F : 0.0F;
      float f17 = minecraft.f_58088711.f_20678369.m_70603120() ? 1.0F : 0.0F;
      float f18 = minecraft.f_58088711.f_25268871.m_70603120() ? 1.0F : 0.0F;
      float f19 = minecraft.f_58088711.f_46759128.m_70603120() ? 1.0F : 0.0F;
      float f20 = minecraft.f_58088711.f_94470987.m_70603120() ? 1.0F : 0.0F;
      float f21;
      if (d7 < 1.0E-6) {
         f21 = 0.0F;
      } else {
         C_94584382 vectorForRotation = player.m_17149604(
            ClientManagers.rotationController.getPreviousRotation().pitch, ClientManagers.rotationController.getLastTickRotation().yaw
         );
         double d8 = d3 / d7;
         double d9 = d4 / d7;
         double d10 = d5 / d7;
         double d11 = vectorForRotation.f_96140729 * d8 + vectorForRotation.f_95060918 * d9 + vectorForRotation.f_88390642 * d10;
         if (d11 > 1.0) {
            d11 = 1.0;
         } else if (d11 < -1.0) {
            d11 = -1.0;
         }

         f21 = (float)Math.toDegrees(Math.acos(d11));
      }

      float[] floats = new float[]{
         f2,
         f4,
         f5,
         pitch,
         entity.f_51635995,
         f6,
         f7,
         f8,
         f9,
         aiRotationFeatureState.getLastYawDelta(),
         aiRotationFeatureState.getLastPitchDelta(),
         onGround ? 1.0F : 0.0F,
         player.f_51635995,
         (float)player.f_24826402,
         (float)player.f_35148123,
         (float)player.f_21201587,
         f12,
         f13,
         f14,
         f15,
         f16,
         f17,
         f18,
         f19,
         f20,
         f21,
         f10,
         f11
      };
      aiRotationFeatureState.update(player, entity, str);
      return floats;
   }
}
