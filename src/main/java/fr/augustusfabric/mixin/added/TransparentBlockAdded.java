package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_51015902;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_81592558;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_51015902.class)
public abstract class TransparentBlockAdded extends C_51015902 {
   protected TransparentBlockAdded() {
      super((net.minecraft.unmapped.C_89604096)null, false);
   }

   @Shadow private boolean f_72375495;

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      C_15815210 blockState2 = ((WorldViewAdded)world).getBlockState2(n, n2, n3);
      C_81592558 block = blockState2.m_41958956();
      if (((Object)this) == C_53524147.f_75048302 || ((Object)this) == C_53524147.f_21511884) {
         C_28786548 opposite = facing.m_12506097();
         if (((WorldViewAdded)world).getBlockState2(n + opposite.m_48689500(), n2 + opposite.m_29389506(), n3 + opposite.m_22521050()) != blockState2) {
            return true;
         }

         if (block == this) {
            return false;
         }
      }

      return (this.f_72375495 || block != this) && super.shouldSideBeRendered(world, n, n2, n3, facing);
   }
}
