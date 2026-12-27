package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_21729986;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_21729986.class)
public abstract class PistonBaseBlockAdded extends C_21729986 {
   protected PistonBaseBlockAdded() {
      super(false);
   }

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      this.setBlockBoundsBasedOnState(world, n, n2, n3);
      return super.getCollisionBoundingBox(world, state, n, n2, n3);
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      C_15815210 blockState2 = ((WorldViewAdded)world).getBlockState2(n, n2, n3);
      if (blockState2.m_41958956() == this && (Boolean)blockState2.m_55588988(C_21729986.f_27284415)) {
         float f = 0.25F;
         C_28786548 value = (C_28786548)blockState2.m_55588988(C_21729986.f_92906211);
         if (value != null) {
            switch (value) {
               case f_49145803:
                  this.m_86422250(0.0F, 0.25F, 0.0F, 1.0F, 1.0F, 1.0F);
                  break;
               case f_59813843:
                  this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
                  break;
               case f_85894169:
                  this.m_86422250(0.0F, 0.0F, 0.25F, 1.0F, 1.0F, 1.0F);
                  break;
               case f_69435489:
                  this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.75F);
                  break;
               case f_22873477:
                  this.m_86422250(0.25F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                  break;
               case f_13837784:
                  this.m_86422250(0.0F, 0.0F, 0.0F, 0.75F, 1.0F, 1.0F);
            }
         }
      } else {
         this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }
}
