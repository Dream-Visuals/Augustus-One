package wdl.api;

import com.google.common.collect.Multimap;
import net.minecraft.entity.Entity;

public interface ISpecialEntityHandler extends IWDLMod {
   String getSpecialEntityCategory(String var1);

   String getSpecialEntityName(Entity var1);

   Multimap getSpecialEntities();

   int getSpecialEntityTrackDistance(String var1);
}
