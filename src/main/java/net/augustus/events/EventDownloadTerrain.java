package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.DownloadTerrainListener;

public class EventDownloadTerrain extends AbstractEvent<DownloadTerrainListener> {
   public static final int ID = 8;

   public void call(DownloadTerrainListener listener) {
      listener.onDownloadTerrain();
   }
}
