package net.augustus.events;

import de.florianmichael.dietrichevents2.CancellableEvent;
import net.augustus.events.listeners.BlockOverlayListener;

public class EventBlockOverlay extends CancellableEvent<BlockOverlayListener> {
   public static final int ID = 4;

   public void call(BlockOverlayListener listener) {
      listener.onBlockOverlay(this);
   }
}
