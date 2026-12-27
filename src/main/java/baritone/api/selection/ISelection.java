package baritone.api.selection;

import baritone.api.utils.BetterBlockPos;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_93816630;

public interface ISelection {
   C_93816630 size();

   BetterBlockPos max();

   BetterBlockPos min();

   ISelection expand(C_28786548 value, int n);

   BetterBlockPos pos1();

   BetterBlockPos pos2();

   ISelection shift(C_28786548 value, int n);

   C_82690114 aabb();

   ISelection contract(C_28786548 value, int n);
}
