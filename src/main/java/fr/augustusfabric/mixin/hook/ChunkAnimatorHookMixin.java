package fr.augustusfabric.mixin.hook;

import net.augustus.ClientManagers;
import net.minecraft.client.render.world.RenderChunk;
import net.minecraft.client.render.world.RenderChunkList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** ChunkRenderContainer.preRenderChunk patché : ChunkAnimator décale le chunk pendant son animation d'apparition. */
@Mixin(RenderChunkList.class)
public abstract class ChunkAnimatorHookMixin {
	@Inject(method = "glTranslatefOrigin", at = @At("TAIL"), require = 0)
	private void augustus$animate(RenderChunk chunk, CallbackInfo ci) {
		try {
			if (ClientManagers.moduleManager != null) ClientManagers.moduleManager.chunkAnimator.applyChunkAnimation(chunk);
		} catch (Throwable ignored) { }
	}
}
