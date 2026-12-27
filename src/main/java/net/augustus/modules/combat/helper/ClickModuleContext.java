package net.augustus.modules.combat.helper;

import net.minecraft.entity.living.LivingEntity;

public interface ClickModuleContext {
   LivingEntity getTarget();

   int applyHitReduction(int var1);

   void setHoldingAttack(boolean var1);

   boolean hasLandedCrit();

   boolean isCritFixEnabled();
}
