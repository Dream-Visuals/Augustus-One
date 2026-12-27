package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.RayCastListener;

public class EventRayCast extends AbstractEvent<RayCastListener> {
   public static final int ID = 29;

   public void call(RayCastListener listener) {
      listener.onRayCast();
   }
}
