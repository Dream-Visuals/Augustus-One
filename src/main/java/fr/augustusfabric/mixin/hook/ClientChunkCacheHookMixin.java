package fr.augustusfabric.mixin.hook;

import net.augustus.events.listeners.ChunkUnloadListener;
import net.minecraft.unmapped.C_30731159;
import net.minecraft.unmapped.C_97313606;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_30731159.class)
public abstract class ClientChunkCacheHookMixin {
   @Inject(method = "m_48873348", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_14917579;m_89451805()V", shift = Shift.AFTER), require = 0)
   private void augustus$chunkUnload(int x, int z, CallbackInfo ci) {
      try {
         ChunkUnloadListener.postChunkUnload(C_97313606.m_72770831(x, z));
      } catch (Throwable e) {
      }
   }
}
