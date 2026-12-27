package baritone.api.schematic;

import java.util.List;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.Direction.Axis;

public interface ISchematic {
   default int size(Axis axis) {
      switch (axis) {
         case X:
            return this.widthX();
         case Y:
            return this.heightY();
         case Z:
            return this.lengthZ();
         default:
            throw new UnsupportedOperationException(axis + "");
      }
   }

   default boolean inSchematic(int n, int n2, int n3, BlockState state) {
      return n >= 0 && n < this.widthX() && n2 >= 0 && n2 < this.heightY() && n3 >= 0 && n3 < this.lengthZ();
   }

   BlockState desiredState(int var1, int var2, int var3, BlockState var4, List var5);

   default void reset() {
   }

   int heightY();

   int widthX();

   int lengthZ();
}
