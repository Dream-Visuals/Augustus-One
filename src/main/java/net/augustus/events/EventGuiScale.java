package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.GuiScaleListener;

public class EventGuiScale extends AbstractEvent<GuiScaleListener> {
   public static final int ID = 11;

   public void call(GuiScaleListener listener) {
      listener.onGuiScale();
   }
}
