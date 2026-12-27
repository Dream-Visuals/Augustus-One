package baritone.api.selection;

import baritone.api.utils.BetterBlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;

public interface ISelection {
   Vec3i size();

   BetterBlockPos max();

   BetterBlockPos min();

   ISelection expand(Direction var1, int var2);

   BetterBlockPos pos1();

   BetterBlockPos pos2();

   ISelection shift(Direction var1, int var2);

   Box aabb();

   ISelection contract(Direction var1, int var2);
}
