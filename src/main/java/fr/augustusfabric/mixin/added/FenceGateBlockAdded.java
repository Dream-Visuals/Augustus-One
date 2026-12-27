package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_19120995;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_28786548.C_08529626;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_19120995.class)
public abstract class FenceGateBlockAdded extends C_19120995 {
   protected FenceGateBlockAdded() {
      super((net.minecraft.unmapped.C_72517745.C_16406913)null);
   }

   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      return true;
   }

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      if ((Boolean)state.m_55588988(C_19120995.f_55541995)) {
         return null;
      } else {
         return ((C_28786548)state.m_55588988(C_19120995.f_68133861)).m_25426570() == C_08529626.f_96017453
            ? new C_82690114(n, n2, n3 + 0.375F, n + 1, n2 + 1.5F, n3 + 0.625F)
            : new C_82690114(n + 0.375F, n2, n3, n + 0.625F, n2 + 1.5F, n3 + 1);
      }
   }

   public boolean isPassable(C_46108969 world, int n, int n2, int n3) {
      return (Boolean)((WorldViewAdded)world).getBlockState2(n, n2, n3).m_55588988(C_19120995.f_55541995);
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      if (((C_28786548)((WorldViewAdded)world).getBlockState2(n, n2, n3).m_55588988(C_19120995.f_68133861)).m_25426570() == C_08529626.f_96017453) {
         this.m_86422250(0.0F, 0.0F, 0.375F, 1.0F, 1.0F, 0.625F);
      } else {
         this.m_86422250(0.375F, 0.0F, 0.0F, 0.625F, 1.0F, 1.0F);
      }
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      return true;
   }
}
