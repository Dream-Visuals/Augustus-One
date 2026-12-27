package net.augustus.events.listeners;

import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventManager;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;

public interface BlockBoundingBoxListener {
   EventBlockBoundingBox BLOCK_BOUNDING_BOX_EVENT = new EventBlockBoundingBox();

   void onBlockBoundingBox(EventBlockBoundingBox eventBlockBoundingBox);

   static EventBlockBoundingBox onBlockBoundingBox(C_82690114 box, C_81592558 block, C_32594356 pos) {
      EventBlockBoundingBox event = new EventBlockBoundingBox(box, block, pos);
      EventManager.getEventBus().post(3, event);
      return event;
   }
}
