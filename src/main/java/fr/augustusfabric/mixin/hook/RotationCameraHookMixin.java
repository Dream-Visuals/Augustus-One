package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.AugustusMod;
import fr.augustusfabric.diag.DiagRot;
import net.augustus.Augustus;
import net.augustus.utils.rotation.YawPitchHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_03140863.class)
public abstract class RotationCameraHookMixin {
   @Unique
   private C_42232651 augustus$swappedCamera;
   @Unique
   private static boolean augustus$announced;
   @Unique
   private float augustus$serverYaw;
   @Unique
   private float augustus$serverPitch;
   @Unique
   private float augustus$serverLastYaw;
   @Unique
   private float augustus$serverLastPitch;

   @Inject(
      method = "m_66460096(FJ)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_03140863;m_09175101(F)V", shift = Shift.AFTER),
      require = 0
   )
   private void augustus$useRealCamera(float tickDelta, long limit, CallbackInfo ci) {
      try {
         Minecraft mc = Minecraft.m_20213497();
         C_42232651 cam = mc.m_67314413();
         if (cam == null || cam != mc.f_28396371) {
            return;
         }

         if (this.augustus$swappedCamera == null) {
            this.augustus$serverYaw = cam.f_80130373;
            this.augustus$serverPitch = cam.f_03549461;
            this.augustus$serverLastYaw = cam.f_74900774;
            this.augustus$serverLastPitch = cam.f_45219594;
            this.augustus$swappedCamera = cam;
         }

         YawPitchHelper h = Augustus.getInstance().getYawPitchHelper();
         cam.f_80130373 = h.realYaw;
         cam.f_03549461 = h.realPitch;
         cam.f_74900774 = h.realLastYaw;
         cam.f_45219594 = h.realLastPitch;
         if (!augustus$announced) {
            augustus$announced = true;
            DiagRot.log("caméra réelle active");
         }
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Caméra réelle", e);
      }
   }

   @Inject(method = "m_08357947(FJ)V", at = @At("RETURN"), require = 0)
   private void augustus$restoreServerRotation(float tickDelta, long nanoTime, CallbackInfo ci) {
      C_42232651 cam = this.augustus$swappedCamera;
      if (cam != null) {
         this.augustus$swappedCamera = null;
         cam.f_80130373 = this.augustus$serverYaw;
         cam.f_03549461 = this.augustus$serverPitch;
         cam.f_74900774 = this.augustus$serverLastYaw;
         cam.f_45219594 = this.augustus$serverLastPitch;
      }
   }
}
