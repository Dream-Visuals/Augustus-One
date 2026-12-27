package baritone.cache;

import baritone.Baritone;
import baritone.utils.ChunkPos;
import net.minecraft.unmapped.C_14917579;

public class CachedWorldPacker implements Runnable {
   public final CachedWorld cachedWorld;

   @Override
   public void run() {
      while (true) {
         try {
            ChunkPos chunkPos = (ChunkPos)CachedWorld.getToPackQueue(this.cachedWorld).take();
            C_14917579 chunk = (C_14917579)CachedWorld.getChunkMap(this.cachedWorld).remove(chunkPos);
            if (CachedWorld.getToPackQueue(this.cachedWorld).size() <= (Integer)Baritone.settings().chunkPackerQueueMaxSize.value) {
               CachedChunk cachedChunk = ChunkPacker.pack(chunk);
               CachedWorld.putChunk(this.cachedWorld, cachedChunk);
            }
         } catch (InterruptedException e) {
            e.printStackTrace();
            return;
         } catch (Throwable e) {
            e.printStackTrace();
         }
      }
   }

   public CachedWorldPacker(CachedWorld cachedWorld2, CachedWorld.InnerEntry obj) {
      this(cachedWorld2);
   }

   private CachedWorldPacker(CachedWorld cachedWorld2) {
      this.cachedWorld = cachedWorld2;
   }
}
