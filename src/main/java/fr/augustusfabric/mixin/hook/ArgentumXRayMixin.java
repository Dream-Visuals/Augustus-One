package fr.augustusfabric.mixin.hook;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.augustusfabric.compat.XRayHook;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** XRay sur le moteur de rendu d'Argentum (utilisé par Polydium dans OneClient), seulement s'il est présent. */
@Pseudo
@Mixin(targets = "dev.rdh.argentum.impl.render.terrain.compile.pipeline.FastBlockRenderer")
public abstract class ArgentumXRayMixin {
	@WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;shouldRenderFace(Lnet/minecraft/world/WorldView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z"), require = 0)
	private boolean augustus$xray(Block block, WorldView world, BlockPos pos, Direction face, Operation<Boolean> original) {
		Boolean forced = XRayHook.faceVisible(block, world, pos, face);
		return forced != null ? forced : original.call(block, world, pos, face);
	}
}
