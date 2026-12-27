package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_03839261;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_03839261.C_29522474;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_03839261.class)
public abstract class LeverBlockAdded extends C_03839261 {
   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      return true;
   }

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      return null;
   }

   public boolean hasCollisionBox() {
      return false;
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      float f = 0.1875F;
      switch (((C_29522474)((WorldViewAdded)world).getBlockState2(n, n2, n3)
            .m_55588988(C_03839261.f_46282882))) {
         case f_66959972:
            this.m_86422250(0.0F, 0.2F, 0.5F - f, f * 2.0F, 0.8F, 0.5F + f);
            break;
         case f_86854527:
            this.m_86422250(1.0F - f * 2.0F, 0.2F, 0.5F - f, 1.0F, 0.8F, 0.5F + f);
            break;
         case f_26096818:
            this.m_86422250(0.5F - f, 0.2F, 0.0F, 0.5F + f, 0.8F, f * 2.0F);
            break;
         case f_07082751:
            this.m_86422250(0.5F - f, 0.2F, 1.0F - f * 2.0F, 0.5F + f, 0.8F, 1.0F);
            break;
         case f_04046281:
         case f_86399347:
            f = 0.25F;
            this.m_86422250(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, 0.6F, 0.5F + f);
            break;
         case f_80855709:
         case f_83266927:
            f = 0.25F;
            this.m_86422250(0.5F - f, 0.4F, 0.5F - f, 0.5F + f, 1.0F, 0.5F + f);
      }
   }
}
