package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_98800562;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_98800562.class)
public abstract class CocoaBlockAdded extends C_98800562 {
   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      this.setBlockBoundsBasedOnState(world, n, n2, n3);
      return super.getCollisionBoundingBox(world, state, n, n2, n3);
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      C_15815210 blockState2 = ((WorldViewAdded)world).getBlockState2(n, n2, n3);
      C_28786548 value = (C_28786548)blockState2.m_55588988(C_98800562.f_68133861);
      int value2 = (Integer)blockState2.m_55588988(C_98800562.f_41819281);
      int n4 = 4 + value2 * 2;
      int n5 = 5 + value2 * 2;
      float f = n4 / 2.0F;
      switch (value) {
         case f_69435489:
            this.m_86422250((8.0F - f) / 16.0F, (12.0F - n5) / 16.0F, (15.0F - n4) / 16.0F, (8.0F + f) / 16.0F, 0.75F, 0.9375F);
            break;
         case f_85894169:
            this.m_86422250((8.0F - f) / 16.0F, (12.0F - n5) / 16.0F, 0.0625F, (8.0F + f) / 16.0F, 0.75F, (1.0F + n4) / 16.0F);
            break;
         case f_22873477:
            this.m_86422250(0.0625F, (12.0F - n5) / 16.0F, (8.0F - f) / 16.0F, (1.0F + n4) / 16.0F, 0.75F, (8.0F + f) / 16.0F);
            break;
         case f_13837784:
            this.m_86422250((15.0F - n4) / 16.0F, (12.0F - n5) / 16.0F, (8.0F - f) / 16.0F, 0.9375F, 0.75F, (8.0F + f) / 16.0F);
      }
   }
}
