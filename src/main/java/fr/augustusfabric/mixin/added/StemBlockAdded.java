package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_96081713;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_96081713.class)
public abstract class StemBlockAdded extends C_96081713 {
   protected StemBlockAdded() {
      super((net.minecraft.unmapped.C_81592558)null);
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      super.f_93913410 = ((Integer)((WorldViewAdded)world).getBlockState2(n, n2, n3).m_55588988(C_96081713.f_25100886) * 2 + 2) / 16.0F;
      float f = 0.125F;
      this.m_86422250(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, (float)super.f_93913410, 0.5F + f);
   }
}
