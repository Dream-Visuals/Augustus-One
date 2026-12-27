package baritone.api.cache;

import java.util.ArrayList;
import net.minecraft.world.chunk.WorldChunk;

public interface ICachedWorld {
   void save();

   boolean isCached(int var1, int var2);

   ArrayList getLocationsOf(String var1, int var2, int var3, int var4, int var5);

   void reloadAllFromDisk();

   void queueForPacking(WorldChunk var1);

   ICachedRegion getRegion(int var1, int var2);
}
