package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.AsyncTickListener;

public class EventAsyncTick extends AbstractEvent<AsyncTickListener> {
   public static final int ID = 61;

   public void call(AsyncTickListener listener) {
      listener.onAsyncTick();
   }
}
