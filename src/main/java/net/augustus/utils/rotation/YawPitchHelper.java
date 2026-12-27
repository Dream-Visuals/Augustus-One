package net.augustus.utils.rotation;

import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.minecraft.entity.living.player.PlayerEntity;

public class YawPitchHelper {
   public float realLastYaw;
   public float realLastPitch;
   public float realYaw = 0.0F;
   public float realPitch = 0.0F;

   public float alignYawToReference(float f, float f2) {
      float f3 = 360.0F;
      if (Augustus.getInstance().getModuleManager().exploitFixer.isToggled() && Math.abs(f2 - f) > 1800000.0F) {
         f3 = (float)(Math.floor(Math.abs(f2 - f) / 360.0F) * 360.0);
      }

      while (f2 - f >= 360.0F) {
         f += f3;
      }

      while (f2 - f < -360.0F) {
         f -= f3;
      }

      return f;
   }

   public YawPitchHelper() {
      this.realLastYaw = 0.0F;
      this.realLastPitch = 0.0F;
   }

   public float wrapRelativeYaw(float f, float f2) {
      while (f - f2 >= 360.0F) {
         f2 += 360.0F;
      }

      while (f - f2 < -360.0F) {
         f2 -= 360.0F;
      }

      return f2;
   }

   public void syncPlayerAngles(PlayerEntity player, boolean flag) {
      if (flag) {
         Augustus.getInstance().getYawPitchHelper().realYaw = player.yaw;
         Augustus.getInstance().getYawPitchHelper().realPitch = player.pitch;
         Augustus.getInstance().getYawPitchHelper().realLastYaw = player.lastYaw;
         Augustus.getInstance().getYawPitchHelper().realLastPitch = player.lastPitch;
      } else if (player.yaw < 500.0F) {
         RotationController rotationController = ClientManagers.rotationController;
         rotationController.setPreviousRotation(new Rotation(player.lastYaw, player.lastPitch));
         rotationController = ClientManagers.rotationController;
         rotationController.setCurrentRotation(new Rotation(player.yaw, player.pitch));
         float rotationPitch = player.pitch;
         float rotationYaw = player.yaw;
         ClientManagers.rotationController.syncCameraAngles(rotationYaw, rotationPitch);
      }
   }
}
