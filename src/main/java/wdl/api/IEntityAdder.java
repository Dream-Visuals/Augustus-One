package wdl.api;

import java.util.List;

public interface IEntityAdder extends IWDLMod {
   int getDefaultEntityTrackDistance(String var1);

   String getEntityCategory(String var1);

   List getModEntities();
}
