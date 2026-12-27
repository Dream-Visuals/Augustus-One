package baritone.api.selection;

import baritone.api.utils.BetterBlockPos;
import net.minecraft.unmapped.C_28786548;

public interface ISelectionManager {
   ISelection expand(ISelection selection, C_28786548 value, int n);

   ISelection addSelection(BetterBlockPos betterBlockPos, BetterBlockPos betterBlockPos2);

   ISelection shift(ISelection selection, C_28786548 value, int n);

   ISelection addSelection(ISelection selection);

   ISelection removeSelection(ISelection selection);

   ISelection getLastSelection();

   ISelection[] getSelections();

   ISelection[] removeAllSelections();

   ISelection getOnlySelection();

   ISelection contract(ISelection selection, C_28786548 value, int n);
}
