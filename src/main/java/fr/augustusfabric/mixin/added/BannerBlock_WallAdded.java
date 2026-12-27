package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_06226047.C_20351826;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_20351826.class)
public abstract class BannerBlock_WallAdded extends C_20351826 {
   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      C_28786548 value = (C_28786548)((WorldViewAdded)world).getBlockState2(n, n2, n3).m_55588988(C_20351826.f_30158118);
      float f = 0.0F;
      float f2 = 0.78125F;
      float f3 = 0.0F;
      float f4 = 1.0F;
      float f5 = 0.125F;
      this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      switch (value) {
         case f_85894169:
         default:
            this.m_86422250(f3, f, 1.0F - f5, f4, f2, 1.0F);
            break;
         case f_69435489:
            this.m_86422250(f3, f, 0.0F, f4, f2, f5);
            break;
         case f_22873477:
            this.m_86422250(1.0F - f5, f, f3, 1.0F, f2, f4);
            break;
         case f_13837784:
            this.m_86422250(0.0F, f, f3, f5, f2, f4);
      }
   }
}
