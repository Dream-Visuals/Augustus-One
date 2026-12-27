package baritone.api.cache;

import java.util.ArrayList;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_32594356;

public interface ICachedWorld {
   void save();

   boolean isCached(int n, int n2);

   ArrayList<C_32594356> getLocationsOf(String str, int n, int n2, int n3, int n4);

   void reloadAllFromDisk();

   void queueForPacking(C_14917579 value);

   ICachedRegion getRegion(int n, int n2);
}
