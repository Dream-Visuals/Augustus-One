package wdl.api;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

public interface ITileEntityEditor extends IWDLMod {
   void editTileEntity(BlockPos var1, NbtCompound var2, TileEntityCreationMode var3);

   boolean shouldEdit(BlockPos var1, NbtCompound var2, TileEntityCreationMode var3);
}
