package net.augustus.events;

import de.florianmichael.dietrichevents2.CancellableEvent;
import net.augustus.events.listeners.RenderGuiBackgroundListener;
import net.minecraft.client.gui.screen.Screen;

public class EventRenderGuiBackground extends CancellableEvent<RenderGuiBackgroundListener> {
   public static final int ID = 54;
   private Screen guiScreen;

   public Screen getGuiScreen() {
      return this.guiScreen;
   }

   public void call(RenderGuiBackgroundListener listener) {
      listener.onRenderGuiBackground(this);
   }

   public static Screen setGuiScreen(EventRenderGuiBackground event, Screen screen) {
      return event.guiScreen = screen;
   }
}
