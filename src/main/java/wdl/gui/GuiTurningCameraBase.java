package wdl.gui;

import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_40996800.C_42934102;
import wdl.WDL;

public abstract class GuiTurningCameraBase extends C_85740840 {
   private float yaw;
   private float yawNextTick;
   private int oldCameraMode;
   private boolean oldHideHud;
   private boolean oldShowDebug;
   private C_42934102 oldChatVisibility;
   private C_57778754 cam;
   private C_42232651 oldRenderViewEntity;
   private boolean initializedCamera = false;
   private static final float ROTATION_SPEED = 1.0F;
   private static final float ROTATION_VARIANCE = 0.7F;

   public void m_41805697() {
      if (!this.initializedCamera) {
         this.cam = new C_57778754(WDL.mc, WDL.worldClient, WDL.thePlayer.f_92520382, WDL.thePlayer.m_82713258());
         this.cam
            .m_12877971(
               WDL.thePlayer.f_78826675, WDL.thePlayer.f_31030949 - WDL.thePlayer.m_03779218(), WDL.thePlayer.f_97691941, WDL.thePlayer.f_80130373, 0.0F
            );
         this.yaw = this.yawNextTick = WDL.thePlayer.f_80130373;
         this.oldShowDebug = WDL.mc.f_58088711.f_25049607;
         this.oldChatVisibility = WDL.mc.f_58088711.f_29432737;
         WDL.mc.f_58088711.f_25049607 = false;
         WDL.mc.f_58088711.f_29432737 = C_42934102.f_03841634;
         this.oldRenderViewEntity = WDL.mc.m_67314413();
         this.initializedCamera = true;
      }

      C_57778754 cam2 = this.cam;
      WDL.mc.m_07664876(cam2);
   }

   private double truncateDistanceIfBlockInWay(double d, double d2, double d3) {
      C_94584382 vec = WDL.thePlayer.m_22446477().m_88858529(0.0, WDL.thePlayer.m_75246573(), 0.0);
      C_94584382 vec2 = new C_94584382(WDL.thePlayer.f_78826675 - d3 * d, WDL.thePlayer.f_31030949 + WDL.thePlayer.m_75246573(), WDL.thePlayer.f_97691941 + d2);

      for (int i = 0; i < 9; i++) {
         float f = (i & 1) != 0 ? -0.1F : 0.1F;
         float f2 = (i & 2) != 0 ? -0.1F : 0.1F;
         float f3 = (i & 4) != 0 ? -0.1F : 0.1F;
         if (i == 8) {
            f = 0.0F;
            f2 = 0.0F;
            f3 = 0.0F;
         }

         C_94584382 vec3 = vec.m_88858529(f, f2, f3);
         C_94584382 vec4 = vec2.m_88858529(f, f2, f3);
         C_24654288 hit = this.f_78495264
            .f_26407825
            .rayTraceBlocks(vec3.f_96140729, vec3.f_95060918, vec3.f_88390642, vec4.f_96140729, vec4.f_95060918, vec4.f_88390642);
         if (hit != null) {
            double d4 = hit.f_94083482.m_74339345(vec);
            if (d4 < d3 && d4 > 0.0) {
               d3 = d4;
            }
         }
      }

      return d3 - 0.25;
   }

   public void m_47002234() {
      super.m_47002234();
      WDL.mc.f_58088711.f_25049607 = this.oldShowDebug;
      WDL.mc.f_58088711.f_29432737 = this.oldChatVisibility;
      C_42232651 oldRenderViewEntity2 = this.oldRenderViewEntity;
      WDL.mc.m_07664876(oldRenderViewEntity2);
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      if (this.cam != null) {
         float f = this.yaw + (this.yawNextTick - this.yaw) * partialTicks;
         this.cam.f_45219594 = this.cam.f_03549461 = 0.0F;
         this.cam.f_74900774 = this.cam.f_80130373 = f;
         double d = Math.cos(f / 180.0 * Math.PI);
         double d2 = Math.sin((f - 90.0F) / 180.0 * Math.PI);

         double d3;
         try {
            d3 = this.truncateDistanceIfBlockInWay(d, d2, 0.5);
         } catch (NullPointerException e) {
            return;
         }

         this.cam.f_93723721 = this.cam.f_90348373 = this.cam.f_31030949 = WDL.thePlayer.f_31030949;
         this.cam.f_09368719 = this.cam.f_59999765 = this.cam.f_78826675 = WDL.thePlayer.f_78826675 - d3 * d;
         this.cam.f_84066837 = this.cam.f_88346412 = this.cam.f_97691941 = WDL.thePlayer.f_97691941 + d3 * d2;
      }

      super.m_93956703(mouseX, mouseY, partialTicks);
   }

   public void m_53520780() {
      this.yaw = this.yawNextTick;
      this.yawNextTick = this.yaw + 1.0F * (float)(1.0 + 0.7F * Math.cos((this.yaw + 45.0F) / 45.0 * Math.PI));
   }
}
