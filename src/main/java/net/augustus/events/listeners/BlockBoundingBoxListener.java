package net.augustus.events.listeners;

import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventManager;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public interface BlockBoundingBoxListener {
   EventBlockBoundingBox BLOCK_BOUNDING_BOX_EVENT = new EventBlockBoundingBox();

   void onBlockBoundingBox(EventBlockBoundingBox var1);

   static EventBlockBoundingBox onBlockBoundingBox(Box box, Block block, BlockPos pos) {
      EventBlockBoundingBox event = new EventBlockBoundingBox(box, block, pos);
      EventManager.getEventBus().post(3, event);
      return event;
   }
}
