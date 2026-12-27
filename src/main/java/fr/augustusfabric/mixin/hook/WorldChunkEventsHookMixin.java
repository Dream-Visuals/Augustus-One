package fr.augustusfabric.mixin.hook;

import net.augustus.events.listeners.BlockChangeListener;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Événement BlockChange d'Augustus (Chunk.setBlockState patché) : BlockESP, MiniMap, BedPlates suivent les blocs posés/cassés. */
@Mixin(WorldChunk.class)
public abstract class WorldChunkEventsHookMixin {
	@Inject(method = "setBlockState", at = @At("RETURN"), require = 0)
	private void augustus$blockChange(BlockPos pos, BlockState state, CallbackInfoReturnable<BlockState> cir) {
		try {
			BlockChangeListener.onBlockChange(pos.getX(), pos.getY(), pos.getZ(), state, pos);
		} catch (Throwable ignored) {
		}
	}
}
