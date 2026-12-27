package fr.augustusfabric.mixin.hook;

import net.minecraft.unmapped.C_40996800;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_40996800.class)
public abstract class PlayerHeadHookMixin {
   @Inject(method = "m_86516838", at = @At("TAIL"), require = 0)
   private void augustus$headPitch(CallbackInfo ci) {
      C_40996800 p = (C_40996800)(Object)this;
      p.rotationPitchHead = p.f_03549461;
   }
}
