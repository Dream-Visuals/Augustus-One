package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.DisconnectListener;

public class EventDisconnect extends AbstractEvent<DisconnectListener> {
   public static final int ID = 62;

   public void call(DisconnectListener listener) {
      listener.onDisconnect();
   }
}
