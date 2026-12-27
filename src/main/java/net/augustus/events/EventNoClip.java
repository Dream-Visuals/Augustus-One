package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.NoClipListener;

public class EventNoClip extends AbstractEvent<NoClipListener> {
   public static final int ID = 27;

   public void call(NoClipListener listener) {
      listener.onNoClip();
   }
}
