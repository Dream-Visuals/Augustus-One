package fr.augustusfabric.mixin.hook;

import net.augustus.events.listeners.ChunkUnloadListener;
import net.minecraft.client.world.chunk.ClientChunkCache;
import net.minecraft.util.math.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Événement ChunkUnload d'Augustus (ChunkProviderClient.unloadChunk patché) : les modules vident leurs caches du chunk. */
@Mixin(ClientChunkCache.class)
public abstract class ClientChunkCacheHookMixin {
	@Inject(method = "unloadChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/chunk/WorldChunk;unload()V", shift = At.Shift.AFTER), require = 0)
	private void augustus$chunkUnload(int x, int z, CallbackInfo ci) {
		try {
			ChunkUnloadListener.postChunkUnload(ChunkPos.toLong(x, z));
		} catch (Throwable ignored) {
		}
	}
}
