package net.augustus.events.listeners;

import net.augustus.events.EventManager;
import net.augustus.events.EventRender;
import net.augustus.events.RenderPassType;
import net.minecraft.unmapped.C_43718703;

public interface RenderListener {
   EventRender RENDER_EVENT = new EventRender();

   default void onRender2DPost(float partialTicks, C_43718703 sr) {
   }

   default void onRender3D(float partialTicks) {
   }

   static void postRender(float f, C_43718703 sr, RenderPassType renderPassType) {
      EventRender.reset(RENDER_EVENT, f, sr, renderPassType);
      EventManager.getEventBus().post(32, RENDER_EVENT);
   }

   default void onRender2DPre(float partialTicks, C_43718703 sr) {
   }
}
