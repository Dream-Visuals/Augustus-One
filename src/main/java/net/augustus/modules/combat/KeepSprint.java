package net.augustus.modules.combat;

import java.awt.Color;
import net.augustus.events.EventAttackSlowdown;
import net.augustus.events.listeners.AttackSlowdownListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.combat.CombatOptimizationUtil;
import net.augustus.utils.combat.CombatTargetUtil;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.world.HitResult;

public class KeepSprint extends Module implements AttackSlowdownListener {
   private final DoubleValue moveSlowdownOnGround = new DoubleValue(this, "MoveSlowdownOnGround", 1.0, 0.0, 1.0, 2);
   private final BooleanValue sprintOnGround = new BooleanValue(this, "SprintOnGround", true);
   private final DoubleValue moveSlowdownInAir = new DoubleValue(this, "MoveSlowdownInAir", 1.0, 0.0, 1.0, 2);
   private final BooleanValue sprintOnGroundInAir = new BooleanValue(this, "SprintOnGroundInAir", true);
   private final BooleanValue smart = new BooleanValue(this, "Smart", true);

   public KeepSprint() {
      super("KeepSprint", "BeibehaltenSprinten", new Color(66, 132, 245), Categorys.COMBAT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(2, 10);
   }

   @Override
   public void onAttackSlowdownFirst(EventAttackSlowdown event) {
      if (this.smart.getValue()) {
         if (event.isSimulated()) {
            return;
         }

         HitResult objectMouseOver = mc.crosshairTarget;
         if (objectMouseOver != null && objectMouseOver.entity != null) {
            LivingEntity activeTargetOrDefault = CombatTargetUtil.getActiveTargetOrDefault(
               objectMouseOver.entity instanceof LivingEntity ? (LivingEntity)objectMouseOver.entity : null
            );
            if (activeTargetOrDefault != null && !CombatOptimizationUtil.shouldReduceSprintKnockback(activeTargetOrDefault, mc.player.yaw)) {
               return;
            }
         }
      }

      if (mc.player.onGround) {
         event.setSlowDownFactor(this.moveSlowdownOnGround.getValue());
         event.setSprint(this.sprintOnGround.getValue());
      } else {
         event.setSlowDownFactor(this.moveSlowdownInAir.getValue());
         event.setSprint(this.sprintOnGroundInAir.getValue());
      }
   }
}
