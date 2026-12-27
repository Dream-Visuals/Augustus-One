package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.LeftClickListener;

public class EventLeftClick extends AbstractEvent<LeftClickListener> {
   public static final int ID = 53;

   public void call(LeftClickListener listener) {
      listener.onLeftClick(this);
   }
}
