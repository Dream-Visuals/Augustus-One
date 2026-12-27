package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_41649100;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_28786548.C_08529626;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_41649100.class)
public abstract class AnvilBlockAdded extends C_41649100 {
   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      return true;
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      if (((C_28786548)((WorldViewAdded)world).getBlockState2(n, n2, n3).m_55588988(C_41649100.f_53349688)).m_25426570() == C_08529626.f_01109032) {
         this.m_86422250(0.0F, 0.0F, 0.125F, 1.0F, 1.0F, 0.875F);
      } else {
         this.m_86422250(0.125F, 0.0F, 0.0F, 0.875F, 1.0F, 1.0F);
      }
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      return true;
   }
}
