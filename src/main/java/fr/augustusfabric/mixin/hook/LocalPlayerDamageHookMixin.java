package fr.augustusfabric.mixin.hook;

import net.minecraft.unmapped.C_57778754;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_57778754.class)
public abstract class LocalPlayerDamageHookMixin {
   @Inject(
      method = "m_66920212",
      at = @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_57778754;f_51635995:I", opcode = 181, shift = Shift.AFTER),
      require = 0
   )
   private void augustus$hurt(float f, CallbackInfo ci) {
      C_57778754 p = (C_57778754)(Object)this;
      p.clientHurtTime = 10;
      p.unclampedHurtTime = 10;
   }
}
