package fr.augustusfabric.mixin.hook;

import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_74425583.class)
public abstract class LivingEntityTickHookMixin {
   @Inject(method = "m_13230383", at = @At("HEAD"), require = 0)
   private void augustus$headPitch(CallbackInfo ci) {
      C_74425583 e = (C_74425583)(Object)this;
      e.prevRotationPitchHead = e.rotationPitchHead;
   }

   @Inject(
      method = "m_13230383",
      at = @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_74425583;f_13958226:F", opcode = 181, shift = Shift.AFTER),
      require = 0
   )
   private void augustus$hurtCounters(CallbackInfo ci) {
      C_74425583 e = (C_74425583)(Object)this;
      e.prevHurtTime = e.f_51635995;
      if (e.clientHurtTime > 0) {
         e.clientHurtTime--;
      }

      e.unclampedHurtTime--;
   }

   @Inject(method = "m_47773948", at = @At("HEAD"), require = 0)
   private void augustus$jump(CallbackInfo ci) {
      ((C_74425583)(Object)this).ticksSinceJump = 0;
   }
}
