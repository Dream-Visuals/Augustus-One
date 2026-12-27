package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_16346676;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_29511213;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_16346676.class)
public abstract class FlowerPotBlockAdded extends C_16346676 {
   @Shadow protected abstract boolean m_00952684(net.minecraft.unmapped.C_81592558 value, int n);
   @Shadow protected abstract net.minecraft.unmapped.C_29511213 m_55629371(net.minecraft.unmapped.C_64041439 value, net.minecraft.unmapped.C_32594356 value2);

   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      C_88708284 currentItem = player.f_29439708.m_27760697();
      if (currentItem != null && currentItem.m_23235460() instanceof C_71827890) {
         C_29511213 tileEntity = this.m_55629371(world, pos);
         if (tileEntity == null) {
            return false;
         } else {
            return tileEntity.m_25553718() != null ? false : this.m_00952684(C_81592558.m_39854697(currentItem.m_23235460()), currentItem.m_21098843());
         }
      } else {
         return false;
      }
   }
}
