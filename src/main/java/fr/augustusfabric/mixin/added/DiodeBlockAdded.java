package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_91643418;
import net.minecraft.unmapped.C_28786548.C_08529626;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_91643418.class)
public abstract class DiodeBlockAdded extends C_91643418 {
   protected DiodeBlockAdded() {
      super(false);
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      return facing.m_25426570() != C_08529626.f_23042298;
   }
}
