package net.augustus.events;

import de.florianmichael.dietrichevents2.CancellableEvent;
import net.augustus.events.listeners.BlockBreakListener;

public class EventBlockBreak extends CancellableEvent<BlockBreakListener> {
   public static final int ID = 59;

   public void call(BlockBreakListener listener) {
      listener.onBlockBreak(this);
   }
}
