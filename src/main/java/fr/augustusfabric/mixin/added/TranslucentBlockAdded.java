package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_94962583;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_94962583.class)
public abstract class TranslucentBlockAdded extends C_94962583 {
   protected TranslucentBlockAdded() {
      super((net.minecraft.unmapped.C_89604096)null, false);
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      return (this.f_09923353 || ((WorldViewAdded)world).getBlockState2(n, n2, n3).m_41958956() != this) && super.shouldSideBeRendered(world, n, n2, n3, facing);
   }
}
