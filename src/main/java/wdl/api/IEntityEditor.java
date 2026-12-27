package wdl.api;

import net.minecraft.unmapped.C_42232651;

public interface IEntityEditor extends IWDLMod {
   void editEntity(C_42232651 value);

   boolean shouldEdit(C_42232651 value);
}
