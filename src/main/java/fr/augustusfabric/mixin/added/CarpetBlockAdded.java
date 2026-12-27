package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_82146372;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_82146372.class)
public abstract class CarpetBlockAdded extends C_82146372 {
   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      this.m_37431216(0);
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      return facing == C_28786548.f_59813843 ? true : super.shouldSideBeRendered(world, n, n2, n3, facing);
   }
}
