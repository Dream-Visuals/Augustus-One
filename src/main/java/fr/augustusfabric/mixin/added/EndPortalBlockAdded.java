package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_31511251;
import net.minecraft.unmapped.C_46108969;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_31511251.class)
public abstract class EndPortalBlockAdded extends C_31511251 {
   protected EndPortalBlockAdded() {
      super((net.minecraft.unmapped.C_89604096)null);
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      float f = 0.0625F;
      this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, f, 1.0F);
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      return facing == C_28786548.f_49145803 && super.shouldSideBeRendered(world, n, n2, n3, facing);
   }
}
