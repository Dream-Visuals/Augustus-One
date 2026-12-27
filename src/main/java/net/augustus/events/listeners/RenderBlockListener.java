package net.augustus.events.listeners;

import net.augustus.events.EventManager;
import net.augustus.events.EventRenderBlock;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;

public interface RenderBlockListener {
   void onRenderBlock(EventRenderBlock eventRenderBlock);

   static void onRenderBlock(C_32594356 blockPosM, C_15815210 state, EventRenderBlock event) {
      EventRenderBlock.setMutablePos(event, blockPosM);
      EventRenderBlock.setBlockState(event, state);
      EventRenderBlock.setCachedBlockPos(event, (C_32594356)null);
      EventManager.getEventBus().post(30, event);
   }
}
