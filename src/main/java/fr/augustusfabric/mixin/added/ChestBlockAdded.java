package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_57247398;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_57247398.class)
public abstract class ChestBlockAdded extends C_57247398 {
   protected ChestBlockAdded() {
      super((int)0);
   }

   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      return true;
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      if (((WorldViewAdded)world).getBlockState2(n, n2, n3 - 1).m_41958956() == this) {
         this.m_86422250(0.0625F, 0.0F, 0.0F, 0.9375F, 0.875F, 0.9375F);
      } else if (((WorldViewAdded)world).getBlockState2(n, n2, n3 + 1).m_41958956() == this) {
         this.m_86422250(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 1.0F);
      } else if (((WorldViewAdded)world).getBlockState2(n - 1, n2, n3).m_41958956() == this) {
         this.m_86422250(0.0F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
      } else if (((WorldViewAdded)world).getBlockState2(n + 1, n2, n3).m_41958956() == this) {
         this.m_86422250(0.0625F, 0.0F, 0.0625F, 1.0F, 0.875F, 0.9375F);
      } else {
         this.m_86422250(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
      }
   }
}
