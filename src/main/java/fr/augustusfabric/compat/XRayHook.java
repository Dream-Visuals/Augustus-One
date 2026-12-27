package fr.augustusfabric.compat;

import net.augustus.modules.render.XRay;
import net.augustus.modules.render.helper.XRayRenderMode;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

/** Décision XRay commune aux moteurs de rendu (vanilla et Argentum/Polydium). */
public final class XRayHook {
	private XRayHook() {}

	/** @return null pour laisser la décision au jeu, sinon la visibilité imposée par XRay. */
	public static Boolean faceVisible(Block block, WorldView world, BlockPos neighbor, Direction face) {
		if (!XRay.enabled) return null;
		try {
			BlockPos self = neighbor.offset(face.getOpposite());
			BlockState state = world.getBlockState(self);
			XRayRenderMode mode = XRay.getBlockRenderMode(block, state, self);
			if (mode == XRayRenderMode.HIDE) return false;
			if (mode == XRayRenderMode.FORCE_VISIBLE) return true;
		} catch (Throwable ignored) {
		}
		return null;
	}
}
