package baritone.api.cache;

import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;

public interface IBlockLookup {
   default BlockState getBlock(BlockPos pos) {
      return this.getBlock(pos.getX(), pos.getY(), pos.getZ());
   }

   BlockState getBlock(int var1, int var2, int var3);
}
