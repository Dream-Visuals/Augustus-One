package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_71940803;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_28786548.C_08529626;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_71940803.class)
public abstract class PortalBlockAdded extends C_71940803 {
   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      return null;
   }

   public boolean hasCollisionBox() {
      return false;
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      C_08529626 value = (C_08529626)((WorldViewAdded)world).getBlockState2(n, n2, n3).m_55588988(C_71940803.f_88341778);
      float f = 0.125F;
      float f2 = 0.125F;
      if (value == C_08529626.f_01109032) {
         f = 0.5F;
      }

      if (value == C_08529626.f_96017453) {
         f2 = 0.5F;
      }

      this.m_86422250(0.5F - f, 0.0F, 0.5F - f2, 0.5F + f, 1.0F, 0.5F + f2);
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      C_08529626 axis = null;
      C_15815210 blockState2 = ((WorldViewAdded)world).getBlockState2(n, n2, n3);
      if (((WorldViewAdded)world).getBlockState2(n, n2, n3).m_41958956() == this) {
         axis = (C_08529626)blockState2.m_55588988(C_71940803.f_88341778);
         if (axis == null) {
            return false;
         }

         if (axis == C_08529626.f_96017453 && facing != C_28786548.f_13837784 && facing != C_28786548.f_22873477) {
            return false;
         }

         if (axis == C_08529626.f_01109032 && facing != C_28786548.f_69435489 && facing != C_28786548.f_85894169) {
            return false;
         }
      }

      boolean flag = ((WorldViewAdded)world).getBlockState2(n - 1, n2, n3).m_41958956() == this && ((WorldViewAdded)world).getBlockState2(n - 2, n2, n3).m_41958956() != this;
      boolean flag2 = ((WorldViewAdded)world).getBlockState2(n + 1, n2, n3).m_41958956() == this && ((WorldViewAdded)world).getBlockState2(n + 2, n2, n3).m_41958956() != this;
      boolean flag3 = ((WorldViewAdded)world).getBlockState2(n, n2, n3 - 1).m_41958956() == this && ((WorldViewAdded)world).getBlockState2(n, n2, n3 - 2).m_41958956() != this;
      boolean flag4 = ((WorldViewAdded)world).getBlockState2(n, n2, n3 + 1).m_41958956() == this && ((WorldViewAdded)world).getBlockState2(n, n2, n3 + 2).m_41958956() != this;
      boolean flag5 = flag || flag2 || axis == C_08529626.f_01109032;
      boolean flag6 = flag3 || flag4 || axis == C_08529626.f_96017453;
      return flag5 && facing == C_28786548.f_22873477
         ? true
         : (flag5 && facing == C_28786548.f_13837784 ? true : (flag6 && facing == C_28786548.f_85894169 ? true : flag6 && facing == C_28786548.f_69435489));
   }
}
