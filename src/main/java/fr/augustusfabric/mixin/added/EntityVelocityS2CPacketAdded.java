package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_27971442;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_27971442.class)
public abstract class EntityVelocityS2CPacketAdded extends C_27971442 {
   @Shadow private int f_24394355;
   @Shadow private int f_70389458;
   @Shadow private int f_90860806;

   public boolean applyHorizontalVelocity;
   public boolean applyVerticalVelocity;

   public void setApplyHorizontalVelocity(boolean flag) {
      this.applyHorizontalVelocity = flag;
   }

   public void setApplyVerticalVelocity(boolean flag) {
      this.applyVerticalVelocity = flag;
   }

   public void setMotionX(int n) {
      this.f_90860806 = n;
   }

   public void setMotionY(int n) {
      this.f_24394355 = n;
   }

   public void setMotionZ(int n) {
      this.f_70389458 = n;
   }

   @Inject(method = "<init>()V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(CallbackInfo ci) {
      this.applyHorizontalVelocity = true;
      this.applyVerticalVelocity = true;
   }

   @Inject(method = "<init>(IDDD)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$1(int n, double d, double d2, double d3, CallbackInfo ci) {
      this.applyHorizontalVelocity = true;
      this.applyVerticalVelocity = true;
   }
}
