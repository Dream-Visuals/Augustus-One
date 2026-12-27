package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_67691656;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_67691656.class)
public abstract class VineBlockAdded extends C_67691656 {
   @Shadow protected abstract boolean m_17806146(net.minecraft.unmapped.C_81592558 value);

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      return null;
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      float f = 0.0625F;
      float f2 = 1.0F;
      float f3 = 1.0F;
      float f4 = 1.0F;
      float f5 = 0.0F;
      float f6 = 0.0F;
      float f7 = 0.0F;
      boolean flag = false;
      if ((Boolean)((WorldViewAdded)world).getBlockState2(n, n2, n3).m_55588988(C_67691656.f_80453995)) {
         f5 = Math.max(f5, 0.0625F);
         f2 = 0.0F;
         f3 = 0.0F;
         f6 = 1.0F;
         f4 = 0.0F;
         f7 = 1.0F;
         flag = true;
      }

      if ((Boolean)((WorldViewAdded)world).getBlockState2(n, n2, n3).m_55588988(C_67691656.f_65525451)) {
         f2 = Math.min(f2, 0.9375F);
         f5 = 1.0F;
         f3 = 0.0F;
         f6 = 1.0F;
         f4 = 0.0F;
         f7 = 1.0F;
         flag = true;
      }

      if ((Boolean)((WorldViewAdded)world).getBlockState2(n, n2, n3).m_55588988(C_67691656.f_43580489)) {
         f7 = Math.max(f7, 0.0625F);
         f4 = 0.0F;
         f2 = 0.0F;
         f5 = 1.0F;
         f3 = 0.0F;
         f6 = 1.0F;
         flag = true;
      }

      if ((Boolean)((WorldViewAdded)world).getBlockState2(n, n2, n3).m_55588988(C_67691656.f_66098201)) {
         f4 = Math.min(f4, 0.9375F);
         f7 = 1.0F;
         f2 = 0.0F;
         f5 = 1.0F;
         f3 = 0.0F;
         f6 = 1.0F;
         flag = true;
      }

      if (!flag && this.m_17806146(((WorldViewAdded)world).getBlockState2(n, n2 + 1, n3).m_41958956())) {
         f3 = Math.min(f3, 0.9375F);
         f6 = 1.0F;
         f2 = 0.0F;
         f5 = 1.0F;
         f4 = 0.0F;
         f7 = 1.0F;
      }

      this.m_86422250(f2, f3, f4, f5, f6, f7);
   }
}
