package baritone.api.schematic;

import net.minecraft.unmapped.C_15815210;

public interface IStaticSchematic extends ISchematic {
   default C_15815210[] getColumn(int n, int n2) {
      C_15815210[] states = new C_15815210[this.heightY()];

      for (int i = 0; i < this.heightY(); i++) {
         states[i] = this.getDirect(n, i, n2);
      }

      return states;
   }

   C_15815210 getDirect(int n, int n2, int n3);
}
