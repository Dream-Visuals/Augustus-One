package fr.augustusfabric.mixin.hook;

import net.augustus.modules.render.XRay;
import net.minecraft.client.render.world.ChunkOcclusionGraph;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** XRay : aucun bloc n'occulte la vue pendant XRay (VisGraph.setOpaqueCube patché). */
@Mixin(ChunkOcclusionGraph.class)
public abstract class ChunkOcclusionGraphHookMixin {
	@Inject(method = "close", at = @At("HEAD"), cancellable = true)
	private void augustus$xrayOcclusion(BlockPos pos, CallbackInfo ci) {
		if (XRay.enabled) ci.cancel();
	}
}
