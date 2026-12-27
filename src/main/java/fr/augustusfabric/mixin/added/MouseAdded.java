package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_49760106;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_49760106.class)
public abstract class MouseAdded extends C_49760106 {
   public void resetMouseDelta() {
      this.m_33715851();
      this.f_95796491 = 0;
      this.f_78011092 = 0;
   }
}
