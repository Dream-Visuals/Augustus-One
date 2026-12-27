package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_60676429;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_60676429.class)
public abstract class EmitterParticleAdded extends C_60676429 {
   protected EmitterParticleAdded() {
      super((net.minecraft.unmapped.C_64041439)null, (net.minecraft.unmapped.C_42232651)null, (net.minecraft.unmapped.C_53395757)null);
   }

   public float yOffset;

   @Inject(
      method = "<init>(Lnet/minecraft/unmapped/C_64041439;Lnet/minecraft/unmapped/C_42232651;Lnet/minecraft/unmapped/C_53395757;)V",
      at = @At("CTOR_HEAD"),
      require = 0
   )
   private void augustus$initFields$0(C_64041439 value, C_42232651 value2, C_53395757 value3, CallbackInfo ci) {
      this.yOffset = 0.0F;
   }
}
