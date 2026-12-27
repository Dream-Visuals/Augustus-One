package fr.augustusfabric.mixin.added;

import java.util.List;
import net.minecraft.unmapped.C_04411667;
import net.minecraft.unmapped.C_94584382;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_04411667.class)
public abstract class ExplosionS2CPacketAdded extends C_04411667 {
   @Shadow private float f_01074667;
   @Shadow private float f_37183581;
   @Shadow private float f_58067149;

   public boolean resetHorizontalMotion;
   public boolean resetVerticalMotion;

   public float getMotionX() {
      return this.f_01074667;
   }

   public float getMotionY() {
      return this.f_37183581;
   }

   public float getMotionZ() {
      return this.f_58067149;
   }

   public void setMotionX(float f) {
      this.f_01074667 = f;
   }

   public void setMotionY(float f) {
      this.f_37183581 = f;
   }

   public void setMotionZ(float f) {
      this.f_58067149 = f;
   }

   public void setResetHorizontalMotion(boolean flag) {
      this.resetHorizontalMotion = flag;
   }

   public void setResetVerticalMotion(boolean flag) {
      this.resetVerticalMotion = flag;
   }

   @Inject(method = "<init>(DDDFLjava/util/List;Lnet/minecraft/unmapped/C_94584382;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(double d, double d2, double d3, float f, List list, C_94584382 value, CallbackInfo ci) {
      this.resetHorizontalMotion = false;
      this.resetVerticalMotion = false;
   }

   @Inject(method = "<init>()V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$1(CallbackInfo ci) {
      this.resetHorizontalMotion = false;
      this.resetVerticalMotion = false;
   }
}
