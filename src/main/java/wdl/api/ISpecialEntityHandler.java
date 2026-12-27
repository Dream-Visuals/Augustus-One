package wdl.api;

import com.google.common.collect.Multimap;
import net.minecraft.unmapped.C_42232651;

public interface ISpecialEntityHandler extends IWDLMod {
   String getSpecialEntityCategory(String str);

   String getSpecialEntityName(C_42232651 value);

   Multimap getSpecialEntities();

   int getSpecialEntityTrackDistance(String str);
}
