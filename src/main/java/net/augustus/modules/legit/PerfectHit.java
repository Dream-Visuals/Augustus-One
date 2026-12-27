package net.augustus.modules.legit;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.ClickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.ActionRateAccumulator;
import net.augustus.utils.TickCounter;
import net.augustus.utils.TimeHelper;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.world.HitResult.Type;

public class PerfectHit extends Module implements ClickListener {
   private final DoubleValue maxDelaySinceLastHit = new DoubleValue(this, "MaxDelaySinceLastHit", 300.0, 100.0, 1000.0, 0);
   private final RandomizedRangeSettings cps = new RandomizedRangeSettings(this, "CPS", 20.0, 20.0, 0.0, 20.0, 0);
   private final RandomizedRangeSettings cpsRecalculateDelay = new RandomizedRangeSettings(this, "CPSRecalculateDelay", 3.0, 8.0, 0.0, 60.0, 0)
      .withoutNotInARow();
   private final RandomizedRangeSettings dcps = new RandomizedRangeSettings(this, "DCPS", 0.0, 0.0, 0.0, 20.0, 0);
   private final RandomizedRangeSettings dcpsRecalculateDelay = new RandomizedRangeSettings(this, "DCPSRecalculateDelay", 3.0, 8.0, 0.0, 60.0, 0)
      .withoutNotInARow();
   private final BooleanValue reduceCPSIfYouCanNotHitATarget = new BooleanValue(this, "ReduceCPSIfYouCanNotHitATarget", true);
   private final BooleanValue forcePerfectHitClicks = new BooleanValue(this, "ForcePerfectHitClicks", false);
   private final TimeHelper timeHelper = new TimeHelper();
   private final ActionRateAccumulator cpsAccumulator = new ActionRateAccumulator(20, 0.0);
   private final ActionRateAccumulator dcpsAccumulator = new ActionRateAccumulator(20, 0.0);
   private final TickCounter cpsRecalculateCounter = new TickCounter();
   private final TickCounter dcpsRecalculateCounter = new TickCounter();

   public PerfectHit() {
      super("PerfectHit", "PerfekterSchlag", new Color(240, 115, 186), Categorys.LEGIT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7, 99999);
   }

   public boolean canPerfectHit() {
      return ClientManagers.moduleManager.perfectHit.isToggled()
         && mc.isNotInGui()
         && !this.timeHelper.reached(this.maxDelaySinceLastHit.getValue())
         && mc.crosshairTarget != null
         && mc.crosshairTarget.type == Type.ENTITY
         && mc.crosshairTarget.entity instanceof LivingEntity
         && ((LivingEntity)mc.crosshairTarget.entity).damagedTimer <= 1;
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.player != null && !mc.player.hasItemInUse() && (mc.options.attackKey.getPressTime() > 0 || event.getLeftClicks() > 0)) {
         this.timeHelper.reset();
      }

      if (this.canPerfectHit()
         && (event.getLeftClicks() <= 0 && (mc.options.attackKey.getPressTime() <= 0 || event.isIgnoreVanillaClicks()) || this.forcePerfectHitClicks.getValue())
         )
       {
         if (this.forcePerfectHitClicks.getValue()) {
            event.clearLeftClicks();

            while (mc.options.attackKey.consumeClick()) {
            }
         }

         TickCounter cpsRecalculateCounter2 = this.cpsRecalculateCounter;
         if (cpsRecalculateCounter2.hasReached(this.cpsRecalculateDelay.getLastIntValue())) {
            this.cpsRecalculateCounter.reset();
            this.cpsRecalculateDelay.nextSecureValue();
            this.cps.nextSecureValue();
         }

         cpsRecalculateCounter2 = this.dcpsRecalculateCounter;
         if (cpsRecalculateCounter2.hasReached(this.dcpsRecalculateDelay.getLastIntValue())) {
            this.dcpsRecalculateCounter.reset();
            this.dcpsRecalculateDelay.nextSecureValue();
            this.dcps.nextSecureValue();
         }

         int n2 = this.cpsAccumulator.accumulate(this.adjustClickCount(this.cps.getLastIntValue()));
         if (n2 > 0) {
            ActionRateAccumulator dcpsAccumulator2 = this.dcpsAccumulator;
            int n3 = this.adjustClickCount(this.dcps.getLastIntValue());
            n2 += dcpsAccumulator2.accumulate(n3);
         }

         event.addLeftClicks(n2);
      }

      this.cpsRecalculateCounter.increment();
      this.dcpsRecalculateCounter.increment();
   }

   private boolean shouldReduceCpsForTarget() {
      if (this.reduceCPSIfYouCanNotHitATarget.getValue() && mc.crosshairTarget != null && mc.crosshairTarget.entity instanceof BlazeEntity) {
         LivingEntity entityHit = (LivingEntity)mc.crosshairTarget.entity;
         return entityHit.damagedTimer == 0
            && System.currentTimeMillis() - entityHit.lastDamageAttackTime > 75L
            && System.currentTimeMillis() - entityHit.lastDamageAttackTime < 225L;
      } else {
         return false;
      }
   }

   private int adjustClickCount(int n) {
      if (!this.shouldReduceCpsForTarget()) {
         return n;
      }

      if (ClientManagers.moduleManager.debug.devToggleF != null
         && ClientManagers.moduleManager.debug.devToggleF.getValue()
         && ClientManagers.moduleManager.debug.isToggled()) {
         String str = "Reduce hits";
         ClientManagers.moduleManager.debug.sendChatMessage(str);
      }

      return 0;
   }
}
