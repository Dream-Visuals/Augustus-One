package baritone.api.schematic;

import net.minecraft.block.state.BlockState;

public interface IStaticSchematic extends ISchematic {
   default BlockState[] getColumn(int n, int n2) {
      BlockState[] states = new BlockState[this.heightY()];

      for (int i = 0; i < this.heightY(); i++) {
         states[i] = this.getDirect(n, i, n2);
      }

      return states;
   }

   BlockState getDirect(int var1, int var2, int var3);
}
