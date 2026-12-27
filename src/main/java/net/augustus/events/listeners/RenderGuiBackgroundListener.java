package net.augustus.events.listeners;

import net.augustus.events.EventManager;
import net.augustus.events.EventRenderGuiBackground;
import net.minecraft.unmapped.C_85740840;

public interface RenderGuiBackgroundListener {
   EventRenderGuiBackground RENDER_GUI_BACKGROUND_EVENT = new EventRenderGuiBackground();

   void onRenderGuiBackground(EventRenderGuiBackground eventRenderGuiBackground);

   static EventRenderGuiBackground postRenderGuiBackground(C_85740840 screen) {
      RENDER_GUI_BACKGROUND_EVENT.setCancelled(false);
      EventRenderGuiBackground.setGuiScreen(RENDER_GUI_BACKGROUND_EVENT, screen);
      EventManager.getEventBus().post(54, RENDER_GUI_BACKGROUND_EVENT);
      return RENDER_GUI_BACKGROUND_EVENT;
   }
}
