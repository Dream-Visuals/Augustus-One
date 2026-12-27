package net.augustus.events;

import de.florianmichael.dietrichevents2.CancellableEvent;
import net.augustus.events.listeners.RenderGuiBackgroundListener;
import net.minecraft.unmapped.C_85740840;

public class EventRenderGuiBackground extends CancellableEvent<RenderGuiBackgroundListener> {
   public static final int ID = 54;
   private C_85740840 guiScreen;

   public C_85740840 getGuiScreen() {
      return this.guiScreen;
   }

   public void call(RenderGuiBackgroundListener listener) {
      listener.onRenderGuiBackground(this);
   }

   public static C_85740840 setGuiScreen(EventRenderGuiBackground event, C_85740840 screen) {
      return event.guiScreen = screen;
   }
}
