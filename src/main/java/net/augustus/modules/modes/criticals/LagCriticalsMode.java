package net.augustus.modules.modes.criticals;

import java.util.function.BiFunction;
import net.augustus.events.EventClick;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.RayCastListener;
import net.augustus.modules.combat.Criticals;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatTargetUtil;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class LagCriticalsMode extends CriticalsMode implements PacketDelayListener, RayCastListener, LoadWorldListener, ClickListener {
   private final DoubleValue lagDuration = new DoubleValue(this.parentModule, "LagDuration", 200.0, 0.0, 400.0, 0, this.modeSetting)
      .visibleWhen(() -> this.isSelected());
   private final BooleanValue forceHit = (BooleanValue)new BooleanValue(this.parentModule, "ForceHit", true, this.modeSetting)
      .withVisibility(() -> this.isSelected());
   private static boolean delayingPackets = true;
   private final TimeHelper lagDurationTimer = new TimeHelper();
   private final TimeHelper targetTimeoutTimer = new TimeHelper();
   private C_74425583 currentTarget = null;
   private int queuedClickCount = 0;
   private boolean forceLagActive = false;

   public LagCriticalsMode(Criticals criticals, SettingGroup doubleValue) {
      super(criticals, doubleValue, "Lag");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new LagCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(29);
      this.toggleEventSubscription(7, 10000);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.currentTarget = null;
      this.stopLagging();
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      event.setDelayed(delayingPackets);
   }

   @Override
   public void onRayCast() {
      if (mc.f_81460813 == null) {
         this.stopLagging();
      } else {
         C_74425583 activeTargetOrDefault = CombatTargetUtil.getActiveTargetOrDefault(
            mc.f_81460813.f_38514196 instanceof C_74425583 ? (C_74425583)mc.f_81460813.f_38514196 : null
         );
         if (activeTargetOrDefault != null) {
            this.currentTarget = activeTargetOrDefault;
            this.targetTimeoutTimer.reset();
         }

         if (this.targetTimeoutTimer.reached(500L)) {
            this.currentTarget = null;
         }

         if (this.currentTarget == null) {
            this.stopLagging();
         } else {
            if ((this.currentTarget.f_51635995 > 2 || this.forceLagActive)
               && mc.f_81460813.f_92820457 == C_25850426.f_19478796
               && mc.f_81460813.f_38514196 != null
               && mc.f_81460813.f_38514196.m_27036738() == this.currentTarget.m_27036738()
               && this.shouldCrit()) {
               if (!delayingPackets) {
                  this.lagDurationTimer.reset();
               }

               delayingPackets = true;
            }

            if ((this.currentTarget.f_51635995 == 0 || this.currentTarget.f_51635995 == 10) && !this.forceLagActive) {
               this.stopLagging();
            }

            if (this.lagDurationTimer.reached(this.lagDuration.getValue())) {
               this.stopLagging();
            }
         }
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.currentTarget = null;
   }

   public static boolean isDelayingPackets() {
      return delayingPackets;
   }

   @Override
   public void onClick(EventClick event) {
      if (this.currentTarget != null) {
         int n = event.getLeftClicks() + (event.isIgnoreVanillaClicks() ? 0 : mc.f_58088711.f_16700522.getPressTime());
         if (n > 0 && this.currentTarget.f_51635995 < 2 && !delayingPackets) {
         }

         if (delayingPackets) {
            if (n <= 0 && this.queuedClickCount == 0) {
               event.addLeftClicks(1);
               n++;
            }

            this.queuedClickCount += n;
         }
      }
   }

   private void stopLagging() {
      delayingPackets = false;
      this.queuedClickCount = 0;
      this.forceLagActive = false;
   }
}
