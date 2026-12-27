package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.LeadItemStatics;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_19120995;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_89914243;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_89914243.class)
public abstract class FenceBlockAdded extends C_89914243 {
   protected FenceBlockAdded() {
      super((net.minecraft.unmapped.C_89604096)null);
   }

   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      return world.f_50876584 ? true : LeadItemStatics.hasLeashedEntity(player, world, pos);
   }

   public boolean isPassable(C_46108969 world, int n, int n2, int n3) {
      return false;
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      boolean flag = this.canConnectTo(world, n, n2, n3 - 1);
      boolean flag2 = this.canConnectTo(world, n, n2, n3 + 1);
      boolean flag3 = this.canConnectTo(world, n - 1, n2, n3);
      boolean flag4 = this.canConnectTo(world, n + 1, n2, n3);
      float f = 0.375F;
      float f2 = 0.625F;
      float f3 = 0.375F;
      float f4 = 0.625F;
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

      this.m_86422250(f, 0.0F, f3, f2, 1.0F, f4);
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      return true;
   }

   public boolean canConnectTo(C_46108969 world, int n, int n2, int n3) {
      C_81592558 block = ((WorldViewAdded)world).getBlockState2(n, n2, n3).m_41958956();
      return block == C_53524147.f_81688932
         ? false
         : (
            (!(block instanceof C_89914243) || block.f_22724416 != super.f_22724416) && !(block instanceof C_19120995)
               ? (block.f_22724416.m_99227315() && block.m_76696200() ? block.f_22724416 != C_89604096.f_11404709 : false)
               : true
         );
   }
}
