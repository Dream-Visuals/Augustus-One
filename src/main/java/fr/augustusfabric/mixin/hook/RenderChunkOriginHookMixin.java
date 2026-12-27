package fr.augustusfabric.mixin.hook;

import net.augustus.ClientManagers;
import net.minecraft.client.render.world.RenderChunk;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** RenderChunk.setPosition patché : ChunkAnimator démarre l'animation quand un chunk de rendu change de place. */
@Mixin(RenderChunk.class)
public abstract class RenderChunkOriginHookMixin {
	@Inject(method = "setOrigin", at = @At("HEAD"), require = 0)
	private void augustus$chunkMoved(BlockPos pos, CallbackInfo ci) {
		try {
			if (ClientManagers.moduleManager != null) ClientManagers.moduleManager.chunkAnimator.onChunkPositionSet((RenderChunk) (Object) this, pos);
		} catch (Throwable ignored) { }
	}
}
