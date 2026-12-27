package fr.augustusfabric.mixin.added;

import net.augustus.events.EventLiquidJump;
import net.minecraft.unmapped.C_00308750;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_00308750.class)
public abstract class MagmaCubeEntityAdded extends C_00308750 {
   protected MagmaCubeEntityAdded() {
      super((net.minecraft.unmapped.C_64041439)null);
   }

   public void handleJumpLava(EventLiquidJump event) {
      super.f_35148123 = 0.22F + this.m_85237760() * 0.05F;
      super.f_91403686 = true;
   }
}
