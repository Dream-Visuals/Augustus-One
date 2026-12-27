package net.augustus.utils;

import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationController;
import net.augustus.utils.rotation.YawPitchHelper;
import net.minecraft.entity.living.player.PlayerEntity;

public class PlayerRotationHandler extends YawPitchHelper implements MC {
   @Override
   public float wrapRelativeYaw(float f, float f2) {
      while (f - f2 >= 180.0F) {
         f2 += 360.0F;
      }

      while (f - f2 < -180.0F) {
         f2 -= 360.0F;
      }

      return f2;
   }

   @Override
   public float alignYawToReference(float f, float f2) {
      float f3 = 360.0F;
      if (Augustus.getInstance().getModuleManager().exploitFixer.isToggled() && Math.abs(f2 - f) > 1800000.0F) {
         f3 = (float)(Math.floor(Math.abs(f2 - f) / 360.0F) * 360.0);
      }

      while (f2 - f >= 180.0F) {
         f += f3;
      }

      while (f2 - f < -180.0F) {
         f -= f3;
      }

      return f;
   }

   @Override
   public void syncPlayerAngles(PlayerEntity player, boolean flag) {
      if (!flag) {
         Augustus.getInstance().getYawPitchHelper().realYaw = player.yaw;
         Augustus.getInstance().getYawPitchHelper().realPitch = player.pitch;
         Augustus.getInstance().getYawPitchHelper().realLastYaw = player.lastYaw;
         Augustus.getInstance().getYawPitchHelper().realLastPitch = player.lastPitch;
      }

      RotationController rotationController = ClientManagers.rotationController;
      rotationController.setPreviousRotation(new Rotation(player.lastYaw, player.lastPitch));
      rotationController = ClientManagers.rotationController;
      rotationController.setCurrentRotation(new Rotation(player.yaw, player.pitch));
      float rotationPitch = player.pitch;
      float rotationYaw = player.yaw;
      ClientManagers.rotationController.syncCameraAngles(rotationYaw, rotationPitch);
      float rotationPitch2 = player.pitch;
      float rotationYaw2 = player.yaw;
      ClientManagers.moduleManager.killAura.rotationUtil.bezierRotationEngine.syncCurrentRotation(rotationYaw2, rotationPitch2, false);
   }
}
