package fr.augustusfabric.mixin.added;

import java.util.Set;
import net.minecraft.unmapped.C_24866764;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_24866764.class)
public abstract class PlayerMoveS2CPacketAdded extends C_24866764 {
   @Shadow private java.util.Set f_55267702;

   public float responseYOffset;

   public Set getFlags() {
      return this.f_55267702;
   }

   public float getResponseYOffset() {
      return this.responseYOffset;
   }

   public void setResponseYOffset(float f) {
      this.responseYOffset = f;
   }

   @Inject(method = "<init>()V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(CallbackInfo ci) {
      this.responseYOffset = 0.0F;
   }

   @Inject(method = "<init>(DDDFFLjava/util/Set;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$1(double d, double d2, double d3, float f, float f2, Set set, CallbackInfo ci) {
      this.responseYOffset = 0.0F;
   }
}
