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
import net.minecraft.unmapped.C_63638640;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_24654288.C_25850426;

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
         && mc.f_81460813 != null
         && mc.f_81460813.f_92820457 == C_25850426.f_19478796
         && mc.f_81460813.f_38514196 instanceof C_74425583
         && ((C_74425583)mc.f_81460813.f_38514196).f_51635995 <= 1;
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.f_28396371 != null && !mc.f_28396371.m_14571956() && (mc.f_58088711.f_16700522.getPressTime() > 0 || event.getLeftClicks() > 0)) {
         this.timeHelper.reset();
      }

      if (this.canPerfectHit()
         && (
            event.getLeftClicks() <= 0 && (mc.f_58088711.f_16700522.getPressTime() <= 0 || event.isIgnoreVanillaClicks())
               || this.forcePerfectHitClicks.getValue()
         )) {
         if (this.forcePerfectHitClicks.getValue()) {
            event.clearLeftClicks();

            while (mc.f_58088711.f_16700522.m_37810647()) {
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
      if (this.reduceCPSIfYouCanNotHitATarget.getValue() && mc.f_81460813 != null && mc.f_81460813.f_38514196 instanceof C_63638640) {
         C_74425583 entityHit = (C_74425583)mc.f_81460813.f_38514196;
         return entityHit.f_51635995 == 0
            && System.currentTimeMillis() - entityHit.lastDamageAttackTime > 75L
            && System.currentTimeMillis() - entityHit.lastDamageAttackTime < 225L;
      } else {
         return false;
      }
   }

   private int adjustClickCount(int n) {
      if (!this.shouldReduceCpsForTarget()) {
         return n;
      } else {
         if (ClientManagers.moduleManager.debug.devToggleF != null
            && ClientManagers.moduleManager.debug.devToggleF.getValue()
            && ClientManagers.moduleManager.debug.isToggled()) {
            String str = "Reduce hits";
            ClientManagers.moduleManager.debug.sendChatMessage(str);
         }

         return 0;
      }
   }
}
