package fr.augustusfabric.mixin.hook;

import net.augustus.ClientManagers;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_84578911;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_84578911.class)
public abstract class ChunkAnimatorHookMixin {
   @Inject(method = "m_76734762", at = @At("TAIL"), require = 0)
   private void augustus$animate(C_68333747 chunk, CallbackInfo ci) {
      try {
         if (ClientManagers.moduleManager != null) {
            ClientManagers.moduleManager.chunkAnimator.applyChunkAnimation(chunk);
         }
      } catch (Throwable e) {
      }
   }
}
