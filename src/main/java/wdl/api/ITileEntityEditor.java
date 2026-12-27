package wdl.api;

import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_74087615;

public interface ITileEntityEditor extends IWDLMod {
   void editTileEntity(C_32594356 value, C_74087615 value2, TileEntityCreationMode tileEntityCreationMode);

   boolean shouldEdit(C_32594356 value, C_74087615 value2, TileEntityCreationMode tileEntityCreationMode);
}
