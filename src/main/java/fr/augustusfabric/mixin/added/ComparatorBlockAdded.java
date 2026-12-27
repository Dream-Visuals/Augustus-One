package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81168785;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_81168785.class)
public abstract class ComparatorBlockAdded extends C_81168785 {
   protected ComparatorBlockAdded() {
      super(false);
   }

   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      return player.f_77844715.f_90521408;
   }
}
