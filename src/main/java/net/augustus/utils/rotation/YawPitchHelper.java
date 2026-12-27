package net.augustus.utils.rotation;

import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.minecraft.unmapped.C_40996800;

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

   public void syncPlayerAngles(C_40996800 player, boolean flag) {
      if (flag) {
         Augustus.getInstance().getYawPitchHelper().realYaw = player.f_80130373;
         Augustus.getInstance().getYawPitchHelper().realPitch = player.f_03549461;
         Augustus.getInstance().getYawPitchHelper().realLastYaw = player.f_74900774;
         Augustus.getInstance().getYawPitchHelper().realLastPitch = player.f_45219594;
      } else if (player.f_80130373 < 500.0F) {
         RotationController rotationController = ClientManagers.rotationController;
         rotationController.setPreviousRotation(new Rotation(player.f_74900774, player.f_45219594));
         rotationController = ClientManagers.rotationController;
         rotationController.setCurrentRotation(new Rotation(player.f_80130373, player.f_03549461));
         float rotationPitch = player.f_03549461;
         float rotationYaw = player.f_80130373;
         ClientManagers.rotationController.syncCameraAngles(rotationYaw, rotationPitch);
      }
   }
}
