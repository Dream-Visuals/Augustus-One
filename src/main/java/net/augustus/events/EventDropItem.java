package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.DropItemListener;

public class EventDropItem extends AbstractEvent<DropItemListener> {
   public static final int ID = 9;

   public void call(DropItemListener listener) {
      listener.onDropItem();
   }
}
