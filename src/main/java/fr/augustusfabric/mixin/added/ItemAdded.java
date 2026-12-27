package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_98888256;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_98888256.class)
public abstract class ItemAdded extends C_98888256 {
   public int attackCooldownTicks;

   @Inject(method = "<init>()V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(CallbackInfo ci) {
      this.attackCooldownTicks = 3;
   }
}
