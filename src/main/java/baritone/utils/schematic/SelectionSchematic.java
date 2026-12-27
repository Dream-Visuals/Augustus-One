package baritone.utils.schematic;

import baritone.api.schematic.ISchematic;
import baritone.api.schematic.MaskSchematic;
import baritone.api.selection.ISelection;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_93816630;

public class SelectionSchematic extends MaskSchematic {
   private final ISelection[] selections;

   @Override
   public boolean partOfMask(int n, int n2, int n3, C_15815210 state) {
      for (ISelection selection : this.selections) {
         if (n >= selection.min().x2
            && n2 >= selection.min().y2
            && n3 >= selection.min().z2
            && n <= selection.max().x2
            && n2 <= selection.max().y2
            && n3 <= selection.max().z2) {
            return true;
         }
      }

      return false;
   }

   public SelectionSchematic(ISchematic schematic2, C_93816630 vec, ISelection[] selections2) {
      super(schematic2);
      this.selections = Stream.of(selections2)
         .map(
            selection -> selection.shift(C_28786548.f_22873477, vec.m_32364273())
               .shift(C_28786548.f_49145803, vec.m_62825721())
               .shift(C_28786548.f_85894169, vec.m_23514936())
         )
         .toArray(ISelection[]::new);
   }
}
