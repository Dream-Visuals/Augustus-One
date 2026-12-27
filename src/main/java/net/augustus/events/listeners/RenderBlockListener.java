package net.augustus.events.listeners;

import net.augustus.events.EventManager;
import net.augustus.events.EventRenderBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos;

public interface RenderBlockListener {
   void onRenderBlock(EventRenderBlock var1);

   static void onRenderBlock(BlockPos blockPosM, BlockState state, EventRenderBlock event) {
      EventRenderBlock.setMutablePos(event, blockPosM);
      EventRenderBlock.setBlockState(event, state);
      EventRenderBlock.setCachedBlockPos(event, (BlockPos)null);
      EventManager.getEventBus().post(30, event);
   }
}
