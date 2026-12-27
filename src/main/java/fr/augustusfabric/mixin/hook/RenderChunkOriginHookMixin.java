package fr.augustusfabric.mixin.hook;

import net.augustus.ClientManagers;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_68333747.class)
public abstract class RenderChunkOriginHookMixin {
   @Inject(method = "m_12806155", at = @At("HEAD"), require = 0)
   private void augustus$chunkMoved(C_32594356 pos, CallbackInfo ci) {
      try {
         if (ClientManagers.moduleManager != null) {
            ClientManagers.moduleManager.chunkAnimator.onChunkPositionSet((C_68333747)(Object)this, pos);
         }
      } catch (Throwable e) {
      }
   }
}
