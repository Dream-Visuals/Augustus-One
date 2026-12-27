package wdl.api;

import net.minecraft.block.Block;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;

public interface IBlockEventListener extends IWDLMod {
   void onBlockEvent(ClientWorld var1, BlockPos var2, Block var3, int var4, int var5);
}
