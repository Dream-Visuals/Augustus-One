package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_25781992;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_25781992.class)
public abstract class TripwireBlockAdded extends C_25781992 {
   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      return null;
   }

   public boolean hasCollisionBox() {
      return false;
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      C_15815210 blockState2 = ((WorldViewAdded)world).getBlockState2(n, n2, n3);
      boolean value = (Boolean)blockState2.m_55588988(C_25781992.f_39032685);
      boolean value2 = (Boolean)blockState2.m_55588988(C_25781992.f_97252788);
      if (!value2) {
         this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 0.09375F, 1.0F);
      } else if (!value) {
         this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
      } else {
         this.m_86422250(0.0F, 0.0625F, 0.0F, 1.0F, 0.15625F, 1.0F);
      }
   }
}
