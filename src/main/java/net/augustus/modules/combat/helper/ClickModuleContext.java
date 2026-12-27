package net.augustus.modules.combat.helper;

import net.minecraft.unmapped.C_74425583;

public interface ClickModuleContext {
   C_74425583 getTarget();

   int applyHitReduction(int n);

   void setHoldingAttack(boolean flag);

   boolean hasLandedCrit();

   boolean isCritFixEnabled();
}
