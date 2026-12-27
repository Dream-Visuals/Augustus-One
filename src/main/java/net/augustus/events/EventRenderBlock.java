package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.RenderBlockListener;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos;

public class EventRenderBlock extends AbstractEvent<RenderBlockListener> {
   private BlockPos mutablePos;
   private BlockState blockState;
   public static final int ID = 30;
   private BlockPos cachedBlockPos;

   public static BlockState setBlockState(EventRenderBlock event, BlockState state) {
      return event.blockState = state;
   }

   public static BlockPos setMutablePos(EventRenderBlock event, BlockPos blockPosM) {
      return event.mutablePos = blockPosM;
   }

   public void call(RenderBlockListener listener) {
      listener.onRenderBlock(this);
   }

   public BlockState getBlockState() {
      return this.blockState;
   }

   public static BlockPos setCachedBlockPos(EventRenderBlock event, BlockPos pos) {
      return event.cachedBlockPos = pos;
   }

   public BlockPos getMutablePos() {
      return this.mutablePos;
   }

   public EventRenderBlock(BlockPos blockPosM, BlockState state) {
      this.mutablePos = blockPosM;
      this.cachedBlockPos = null;
      this.blockState = state;
   }

   public BlockPos getImmutableBlockPos() {
      return this.cachedBlockPos != null
         ? this.cachedBlockPos
         : (this.cachedBlockPos = new BlockPos(this.mutablePos.getX(), this.mutablePos.getY(), this.mutablePos.getZ()));
   }
}
