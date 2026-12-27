package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.ChunkUnloadListener;

public class EventChunkUnload extends AbstractEvent<ChunkUnloadListener> {
   public static final int ID = 64;
   private long chunkKey;

   private void setChunkKey(long l) {
      this.chunkKey = l;
   }

   public static void reset(EventChunkUnload event, long l) {
      event.setChunkKey(l);
   }

   public void call(ChunkUnloadListener listener) {
      listener.onChunkUnload(this.chunkKey);
   }
}
