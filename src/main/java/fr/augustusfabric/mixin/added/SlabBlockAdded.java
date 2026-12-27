package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_60248056;
import net.minecraft.unmapped.C_60248056.C_85190492;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_60248056.class)
public abstract class SlabBlockAdded extends C_60248056 {
   protected SlabBlockAdded() {
      super((net.minecraft.unmapped.C_89604096)null);
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      if (this.m_07905513()) {
         this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      } else {
         C_15815210 blockState2 = ((WorldViewAdded)world).getBlockState2(n, n2, n3);
         if (blockState2.m_41958956() == this) {
            if (blockState2.m_55588988(C_60248056.f_86254594) == C_85190492.f_62950047) {
               this.m_86422250(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
            } else {
               this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
            }
         }
      }
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      if (this.m_07905513()) {
         return super.shouldSideBeRendered(world, n, n2, n3, facing);
      } else if (facing != C_28786548.f_59813843 && facing != C_28786548.f_49145803 && !super.shouldSideBeRendered(world, n, n2, n3, facing)) {
         return false;
      } else {
         C_28786548 opposite = facing.m_12506097();
         int n4 = n + opposite.m_48689500();
         int n5 = n2 + opposite.m_29389506();
         int n6 = n3 + opposite.m_22521050();
         C_15815210 blockState2 = ((WorldViewAdded)world).getBlockState2(n, n2, n3);
         C_15815210 blockState22 = ((WorldViewAdded)world).getBlockState2(n4, n5, n6);
         boolean flag = C_60248056.m_50228230(blockState2.m_41958956()) && blockState2.m_55588988(C_60248056.f_86254594) == C_85190492.f_62950047;
         return C_60248056.m_50228230(blockState22.m_41958956()) && blockState22.m_55588988(C_60248056.f_86254594) == C_85190492.f_62950047
            ? facing == C_28786548.f_49145803
               || facing == C_28786548.f_59813843 && super.shouldSideBeRendered(world, n, n2, n3, facing)
               || !C_60248056.m_50228230(blockState2.m_41958956())
               || !flag
            : facing == C_28786548.f_59813843
               || facing == C_28786548.f_49145803 && super.shouldSideBeRendered(world, n, n2, n3, facing)
               || !C_60248056.m_50228230(blockState2.m_41958956())
               || flag;
      }
   }
}
