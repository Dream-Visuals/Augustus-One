package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_21479319;
import net.minecraft.unmapped.C_49122968;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_21479319.class)
public abstract class MinecartEntityAdded extends C_21479319 {
   protected MinecartEntityAdded() {
      super((net.minecraft.unmapped.C_64041439)null);
   }

   @Shadow private java.lang.String f_68461504;

   public String getDisplayNameString() {
      return this.m_48744697() ? this.f_68461504 + C_49122968.f_97748739 : this.m_98997855() + C_49122968.f_97748739;
   }
}
