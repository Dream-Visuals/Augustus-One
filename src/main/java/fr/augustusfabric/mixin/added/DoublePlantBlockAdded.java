package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_65583979;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_65583979.class)
public abstract class DoublePlantBlockAdded extends C_65583979 {
   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }
}
