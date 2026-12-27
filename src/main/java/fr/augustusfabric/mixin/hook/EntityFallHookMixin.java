package fr.augustusfabric.mixin.hook;

import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_81592558;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_42232651.class)
public abstract class EntityFallHookMixin {
   @Inject(
      method = "m_13230383",
      at = @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_42232651;f_80036488:F", opcode = 181, shift = Shift.AFTER),
      require = 0
   )
   private void augustus$lavaFall(CallbackInfo ci) {
      ((C_42232651)(Object)this).clientFallDistance *= 0.5F;
   }

   @Inject(method = "m_40493886", at = @At("HEAD"), require = 0)
   private void augustus$fall(double dy, boolean onGround, C_81592558 block, C_32594356 pos, CallbackInfo ci) {
      C_42232651 e = (C_42232651)(Object)this;
      if (onGround) {
         if (e.clientFallDistance > 0.0F) {
            e.clientFallDistance = 0.0F;
         }
      } else if (dy < 0.0) {
         e.clientFallDistance = (float)(e.clientFallDistance - dy);
      }
   }

   @Inject(
      method = "m_09162316",
      at = @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_42232651;f_80036488:F", opcode = 181, shift = Shift.AFTER),
      require = 0
   )
   private void augustus$waterFall(CallbackInfoReturnable<Boolean> cir) {
      ((C_42232651)(Object)this).clientFallDistance = 0.0F;
   }

   @Inject(method = "m_93037320", at = @At("TAIL"), require = 0)
   private void augustus$cobwebFall(CallbackInfo ci) {
      ((C_42232651)(Object)this).clientFallDistance = 0.0F;
   }

   @Inject(method = "m_96965405", at = @At("TAIL"), require = 0)
   private void augustus$rideFall(CallbackInfo ci) {
      ((C_42232651)(Object)this).clientFallDistance = 0.0F;
   }
}
