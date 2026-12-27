package baritone.api.selection;

import baritone.api.utils.BetterBlockPos;
import net.minecraft.util.math.Direction;

public interface ISelectionManager {
   ISelection expand(ISelection var1, Direction var2, int var3);

   ISelection addSelection(BetterBlockPos var1, BetterBlockPos var2);

   ISelection shift(ISelection var1, Direction var2, int var3);

   ISelection addSelection(ISelection var1);

   ISelection removeSelection(ISelection var1);

   ISelection getLastSelection();

   ISelection[] getSelections();

   ISelection[] removeAllSelections();

   ISelection getOnlySelection();

   ISelection contract(ISelection var1, Direction var2, int var3);
}
