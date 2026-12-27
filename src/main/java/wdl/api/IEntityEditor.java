package wdl.api;

import net.minecraft.entity.Entity;

public interface IEntityEditor extends IWDLMod {
   void editEntity(Entity var1);

   boolean shouldEdit(Entity var1);
}
