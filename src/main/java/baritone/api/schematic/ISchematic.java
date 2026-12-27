package baritone.api.schematic;

import java.util.List;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548.C_08529626;

public interface ISchematic {
   default int size(C_08529626 axis) {
      switch (axis) {
         case f_01109032:
            return this.widthX();
         case f_23042298:
            return this.heightY();
         case f_96017453:
            return this.lengthZ();
         default:
            throw new UnsupportedOperationException(axis + "");
      }
   }

   default boolean inSchematic(int n, int n2, int n3, C_15815210 state) {
      return n >= 0 && n < this.widthX() && n2 >= 0 && n2 < this.heightY() && n3 >= 0 && n3 < this.lengthZ();
   }

   C_15815210 desiredState(int n, int n2, int n3, C_15815210 value, List<C_15815210> list);

   default void reset() {
   }

   int heightY();

   int widthX();

   int lengthZ();
}
