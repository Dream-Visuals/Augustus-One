package net.augustus.modules.legit;

import java.awt.Color;
import java.util.concurrent.atomic.AtomicBoolean;
import net.augustus.ClientManagers;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.EventClick;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.StringValue;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.network.ServerPingUtil;
import net.augustus.utils.rotation.RayCastUtil;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.Rotation;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class AutoBlock extends Module implements ClickListener, PacketDelayListener, AttackEntityListener {
   private final StringValue mode = new StringValue(this, "Mode", "Default", new String[]{"Default", "Lag"});
   private final DoubleValue startBlockingAdditionalRange = new DoubleValue(this, "StartBlockingAdditionalRange", 0.5, 0.0, 2.0, 2);
   private final DoubleValue maximumPlayerHurtTime = new DoubleValue(this, "MaximumPlayerHurtTime", 4.0, 3.0, 10.0, 0);
   private final DoubleValue maximumHurtTime = new DoubleValue(this, "MaximumHurtTime", 1.0, 4.0, 0.0, 0);
   private final DoubleValue ticksToTryHitAfterUnblock = new DoubleValue(this, "TicksToTryHitAfterUnblock", 2.0, 0.0, 4.0, 0);
   private final RandomizedRangeSettings maximumLagDuration = (RandomizedRangeSettings)new RandomizedRangeSettings(
         this, "MaximumLagDuration", 250.0, 350.0, 0.0, 1000.0, 0
      )
      .withoutNotInARow()
      .withVisibility(() -> this.isLagMode());
   private final BooleanValue subtractOwnPingFromLagDuration = new BooleanValue(this, "SubtractOwnPingFromLagDuration", false);
   private final BooleanValue onlyOnRightClick = (BooleanValue)new BooleanValue(this, "OnlyOnRightClick", true).markVisualOnly();
   private final BooleanValue forceHit = new BooleanValue(this, "ForceHit", true);
   private final BooleanValue interactAutoBlock = new BooleanValue(this, "InteractAutoBlock", true);
   private final TargetSelectionSettings targetSelectionSettings = new TargetSelectionSettings(this, TargetFilterPresets.createCombatFilter());
   private final AtomicBoolean active = new AtomicBoolean(false);
   private C_74425583 target;
   private final TimeHelper targetResetTimer = new TimeHelper();
   private final TimeHelper lagTimer = new TimeHelper();
   private int blockCooldownTicks = 0;
   private int unblockHitTicks = 0;
   private final AtomicBoolean lagBlocking = new AtomicBoolean(false);
   private boolean delayingPackets = false;

   public AutoBlock() {
      super("AutoBlock", "AutomatisiertesBlockieren", Color.green, Categorys.LEGIT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7, 90000);
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(1);
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      if (this.active.get() && this.lagBlocking.get() && this.isLagMode()) {
         C_03562565 packet = event.getPacket();
         if (this.lagTimer.reached((long)this.getEffectiveLagDuration()) && this.delayingPackets) {
            this.delayingPackets = false;
            this.lagBlocking.set(false);
         }

         if (this.delayingPackets) {
            event.setDelayed(true);
         }

         if (packet instanceof C_20099658 && !this.delayingPackets) {
            this.delayingPackets = true;
            this.lagTimer.reset();
            this.maximumLagDuration.nextValue();
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      this.updateTarget();
      this.active.set(this.canAutoBlock());
      if (this.active.get()) {
         String str = this.mode.getSelectedValue();
         switch (str) {
            case "Default":
               if (!this.isPlayerHurtTimeWithinLimit()) {
                  event.setRightMouseDown(false);
               } else if (!this.shouldUnblockToAttack()) {
                  if (!mc.f_28396371.m_14571956()) {
                     this.triggerBlock(event);
                  } else {
                     event.setRightMouseDown(true);
                  }
               } else {
                  this.unblockHitTicks = (int)this.ticksToTryHitAfterUnblock.getValue();
                  event.setRightMouseDown(false);
                  if (this.forceHit.getValue()
                     && this.isAimingAtLivingEntity()
                     && event.getLeftClicks() <= 0
                     && mc.f_58088711.f_16700522.getPressTime() <= 0
                     && !mc.f_28396371.m_14571956()) {
                     event.addLeftClicks(1);
                     event.setBreakingBlock(true);
                  }

                  if ((event.getLeftClicks() > 0 || mc.f_58088711.f_16700522.getPressTime() > 0)
                     && this.isAimingAtLivingEntity()
                     && !mc.f_28396371.m_14571956()) {
                     this.triggerBlock(event);
                     this.blockCooldownTicks = 6;
                  }
               }
               break;
            case "Lag":
               if (!this.isPlayerHurtTimeWithinLimit()) {
                  event.setRightMouseDown(false);
                  this.lagBlocking.set(false);
                  this.delayingPackets = false;
               } else if (!this.shouldUnblockToAttack()) {
                  if (!this.lagBlocking.get()) {
                     this.triggerBlock(event);
                     this.lagBlocking.set(true);
                     this.delayingPackets = false;
                  } else {
                     event.setRightMouseDown(false);
                  }
               } else {
                  this.unblockHitTicks = (int)this.ticksToTryHitAfterUnblock.getValue();
                  event.setRightMouseDown(false);
                  if (this.forceHit.getValue()
                     && this.isAimingAtLivingEntity()
                     && event.getLeftClicks() <= 0
                     && mc.f_58088711.f_16700522.getPressTime() <= 0
                     && !mc.f_28396371.m_14571956()) {
                     event.addLeftClicks(1);
                     event.setBreakingBlock(true);
                  }

                  if ((event.getLeftClicks() > 0 || mc.f_58088711.f_16700522.getPressTime() > 0)
                     && this.isAimingAtLivingEntity()
                     && !mc.f_28396371.m_14571956()) {
                     this.triggerBlock(event);
                     this.lagBlocking.set(true);
                     this.delayingPackets = false;
                     this.blockCooldownTicks = 6;
                  }
               }
         }
      }

      this.blockCooldownTicks--;
      this.unblockHitTicks--;
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (event.getTarget() instanceof C_74425583) {
         this.target = (C_74425583)event.getTarget();
         this.targetResetTimer.reset();
      }
   }

   private void triggerBlock(EventClick event) {
      event.addRightClicks(1);
      if (!this.interactAutoBlock.getValue()) {
         event.setRightClickAction(() -> sendUseHeldItem());
      }
   }

   private boolean shouldUnblockToAttack() {
      if (this.target.clientHurtTime <= this.maximumHurtTime.getValue() && this.blockCooldownTicks <= 0) {
         if (this.isAimingAtLivingEntity()) {
            return true;
         }

         if (this.canRayCastTargetInTicks(1) || this.unblockHitTicks > 0) {
            return true;
         }
      }

      return false;
   }

   private boolean canAutoBlock() {
      return this.isRightClickSatisfied() && this.isHoldingSword() && this.target != null && this.isKillAuraNotBlocking();
   }

   private boolean isKillAuraNotBlocking() {
      return !ClientManagers.moduleManager.killAura.isToggled()
         || ClientManagers.moduleManager.killAura.target == null
         || ClientManagers.moduleManager.killAura.blockMode.getSelectedValue().equals("None");
   }

   private boolean isPlayerHurtTimeWithinLimit() {
      return mc.f_28396371.f_51635995 <= this.maximumPlayerHurtTime.getValue();
   }

   private boolean isRightClickSatisfied() {
      return !this.onlyOnRightClick.getValue() || mc.f_58088711.f_49149367.m_37810647() || mc.f_58088711.f_49149367.m_70603120();
   }

   private boolean isHoldingSword() {
      return mc.f_28396371.m_68650840() != null && mc.f_28396371.m_68650840().m_23235460() instanceof C_64104387;
   }

   private boolean canRayCastTargetInTicks(int n) {
      C_24654288 hit = RayCastUtil.rayCastPredicted(n, ClientManagers.rotationController.getCurrentRotation(), this.getReachDistance());
      return hit != null && hit.f_92820457 == C_25850426.f_19478796 && hit.f_38514196 instanceof C_74425583;
   }

   private boolean isAimingAtLivingEntity() {
      return mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_19478796 && mc.f_81460813.f_38514196 instanceof C_74425583;
   }

   private boolean isLagMode() {
      return this.mode.getSelectedValue().equals("Lag");
   }

   private void updateTarget() {
      if (this.targetResetTimer.reached(600L)) {
         this.target = null;
      }

      if (this.target == null) {
         Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
         double d = 1.0;
         double d2 = 6.0;
         C_24654288 hit = RayTraceUtil.rayTraceEntity(1.0F, previousRotation, d2, d);
         if (hit != null && hit.f_92820457 == C_25850426.f_19478796 && hit.f_38514196 instanceof C_74425583) {
            this.target = (C_74425583)hit.f_38514196;
         }
      }

      if (!this.targetSelectionSettings.getTargetFilter().matches(this.target)) {
         this.target = null;
      }

      if (this.target != null && mc.f_28396371.getDistanceToEntityBox(this.target) > this.getReachDistance() + this.startBlockingAdditionalRange.getValue()) {
         this.target = null;
      }
   }

   private double getReachDistance() {
      return ClientManagers.moduleManager.range.isToggled() ? ClientManagers.moduleManager.range.getCurrentRange() : (mc.f_17639899.m_87073809() ? 4.5 : 3.0);
   }

   private int getEffectiveLagDuration() {
      return this.subtractOwnPingFromLagDuration.getValue()
         ? Math.max(0, this.maximumLagDuration.getLastIntValue() - ServerPingUtil.getPing())
         : this.maximumLagDuration.getLastIntValue();
   }

   private static void sendUseHeldItem() {
      if (!mc.f_17639899.isHittingBlock() || ClientManagers.moduleManager.fixes.isPlaceWhileBreakEnabled()) {
         mc.f_98934656 = 4;
         C_88708284 currentItem = mc.f_28396371.f_29439708.m_27760697();
         if (currentItem != null && mc.f_17639899.m_85917970(mc.f_28396371, mc.f_26407825, currentItem)) {
            mc.f_19113424.f_75697535.m_65790524();
         }
      }
   }
}
