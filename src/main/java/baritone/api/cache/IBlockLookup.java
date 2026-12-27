package baritone.api.cache;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;

public interface IBlockLookup {
   default C_15815210 getBlock(C_32594356 pos) {
      return this.getBlock(pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
   }

   C_15815210 getBlock(int n, int n2, int n3);
}
