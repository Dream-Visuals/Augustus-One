package baritone.utils.schematic;

import baritone.api.schematic.AbstractSchematic;
import baritone.api.schematic.IStaticSchematic;
import java.util.List;
import net.minecraft.unmapped.C_15815210;

public class StaticSchematic extends AbstractSchematic implements IStaticSchematic {
   public C_15815210[][][] states;

   @Override
   public C_15815210[] getColumn(int n, int n2) {
      return this.states[n][n2];
   }

   @Override
   public C_15815210 getDirect(int n, int n2, int n3) {
      return this.states[n][n3][n2];
   }

   @Override
   public C_15815210 desiredState(int n, int n2, int n3, C_15815210 state, List list) {
      return this.states[n][n3][n2];
   }
}
