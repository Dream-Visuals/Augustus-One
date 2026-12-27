package baritone.utils.schematic;

import baritone.api.schematic.AbstractSchematic;
import baritone.api.schematic.IStaticSchematic;
import java.util.List;
import net.minecraft.block.state.BlockState;

public class StaticSchematic extends AbstractSchematic implements IStaticSchematic {
   public BlockState[][][] states;

   @Override
   public BlockState[] getColumn(int n, int n2) {
      return this.states[n][n2];
   }

   @Override
   public BlockState getDirect(int n, int n2, int n3) {
      return this.states[n][n3][n2];
   }

   @Override
   public BlockState desiredState(int n, int n2, int n3, BlockState state, List list) {
      return this.states[n][n3][n2];
   }
}
