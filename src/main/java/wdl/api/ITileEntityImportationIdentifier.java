package wdl.api;

import net.minecraft.block.Block;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

public interface ITileEntityImportationIdentifier extends IWDLMod {
   boolean shouldImportTileEntity(String var1, BlockPos var2, Block var3, NbtCompound var4, WorldChunk var5);
}
