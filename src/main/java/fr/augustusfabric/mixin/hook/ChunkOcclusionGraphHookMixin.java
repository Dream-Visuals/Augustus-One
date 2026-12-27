package fr.augustusfabric.mixin.hook;

import net.augustus.modules.render.XRay;
import net.minecraft.unmapped.C_17262725;
import net.minecraft.unmapped.C_32594356;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_17262725.class)
public abstract class ChunkOcclusionGraphHookMixin {
   @Inject(method = "m_70208903", at = @At("HEAD"), cancellable = true)
   private void augustus$xrayOcclusion(C_32594356 pos, CallbackInfo ci) {
      if (XRay.enabled) {
         ci.cancel();
      }
   }
}
