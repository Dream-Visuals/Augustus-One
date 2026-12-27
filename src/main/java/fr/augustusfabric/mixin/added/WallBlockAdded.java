package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_19120995;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_97987537;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_97987537.class)
public abstract class WallBlockAdded extends C_97987537 {
   protected WallBlockAdded() {
      super((net.minecraft.unmapped.C_81592558)null);
   }

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      this.setBlockBoundsBasedOnState(world, n, n2, n3);
      super.f_93913410 = 1.5;
      return super.getCollisionBoundingBox(world, state, n, n2, n3);
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      boolean flag = this.canConnectTo(world, n, n2, n3 - 1);
      boolean flag2 = this.canConnectTo(world, n, n2, n3 + 1);
      boolean flag3 = this.canConnectTo(world, n - 1, n2, n3);
      boolean flag4 = this.canConnectTo(world, n + 1, n2, n3);
      float f = 0.25F;
      float f2 = 0.75F;
      float f3 = 0.25F;
      float f4 = 0.75F;
      float f5 = 1.0F;
      if (flag) {
         f3 = 0.0F;
      }

      if (flag2) {
         f4 = 1.0F;
      }

      if (flag3) {
         f = 0.0F;
      }

      if (flag4) {
         f2 = 1.0F;
      }

      if (flag && flag2 && !flag3 && !flag4) {
         f5 = 0.8125F;
         f = 0.3125F;
         f2 = 0.6875F;
      } else if (!flag && !flag2 && flag3 && flag4) {
         f5 = 0.8125F;
         f3 = 0.3125F;
         f4 = 0.6875F;
      }

      this.m_86422250(f, 0.0F, f3, f2, f5, f4);
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      return facing != C_28786548.f_49145803 || super.shouldSideBeRendered(world, n, n2, n3, facing);
   }

   public boolean canConnectTo(C_46108969 world, int n, int n2, int n3) {
      C_81592558 block = ((WorldViewAdded)world).getBlockState2(n, n2, n3).m_41958956();
      return block == C_53524147.f_81688932
         ? false
         : (
            block != this && !(block instanceof C_19120995)
               ? (block.f_22724416.m_99227315() && block.m_76696200() ? block.f_22724416 != C_89604096.f_11404709 : false)
               : true
         );
   }
}
