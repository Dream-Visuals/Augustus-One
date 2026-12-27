package net.augustus.modules.legit;

import java.awt.Color;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.LookDownDisableSettings;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.settings.WeaponFilterSettings;
import net.augustus.utils.TickCounter;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.EntityTargetSelector;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.ContainerSlotQuery;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.unmapped.C_16776552;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_71021207;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_87525310;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_90405103;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class ThrowRod extends Module implements SilentSlotListener, ClickListener, LoadWorldListener {
   public final RangeSetting distanceToTarget = new RangeSetting(this, "DistanceToTarget", 3.2, 15.0, 0.0, 20.0, 2);
   private final DoubleValue maxTargetLookFovDiff = new DoubleValue(this, "MaxTargetLookFovDiff", 180.0, 20.0, 180.0, 0);
   public final DoubleValue fovYaw = new DoubleValue(this, "FovYaw", 90.0, 0.0, 180.0, 0);
   public final DoubleValue fovPitch = new DoubleValue(this, "FovPitch", 90.0, 0.0, 180.0, 0);
   private final RandomizedRangeSettings reactionTickTimeWorld = new RandomizedRangeSettings(this, "ReactionTickTimeWorld", 0.0, 0.0, 0.0, 5.0, 0);
   private final RandomizedRangeSettings reactionTickTimeEntity = new RandomizedRangeSettings(this, "ReactionTickTimeEntity", 0.0, 0.0, 0.0, 5.0, 0);
   private final RandomizedRangeSettings rodExtendReactionTime = new RandomizedRangeSettings(this, "RodExtendReactionTime", 0.0, 0.0, 0.0, 5.0, 0);
   private final TargetSelectionSettings targetSelectionSettings = new TargetSelectionSettings(this, TargetFilterPresets.createCombatFilter()).withSorting();
   public final BooleanValue ignoreEatingTargets = new BooleanValue(this, "IgnoreEatingTargets", true);
   public final BooleanValue disableWhileScaffold = new BooleanValue(this, "DisableWhileScaffold", true);
   public final BooleanValue onlyWhileKillAuraHasTarget = new BooleanValue(this, "OnlyWhileKillAuraHasTarget", false);
   public final WeaponFilterSettings weaponWhitelist = new WeaponFilterSettings(this, "WeaponWhitelist");
   public final LookDownDisableSettings lookDownDisableSettings = new LookDownDisableSettings(this);
   private final BooleanValue onlyAtClicking = new BooleanValue(this, "OnlyAtClicking", true);
   private final BooleanValue automatedSlotSwitching = new BooleanValue(this, "AutomatedSlotSwitching", true);
   public final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private final TimeHelper timeHelper = new TimeHelper();
   private final TickCounter worldReactionCounter = new TickCounter();
   private final TickCounter entityReactionCounter = new TickCounter();
   private final TickCounter ticksSinceLastClick = new TickCounter();
   private final TickCounter rodHeldCounter = new TickCounter();
   private boolean trackingHook = true;
   private boolean rodCast = false;
   private boolean hitWorld = false;
   private boolean needsFallbackSlotUpdate = false;
   private int fallbackHotbarSlot = -1;
   private C_74425583 target = null;
   private int selectedHotbarSlot = -1;

   public ThrowRod() {
      super("ThrowRod", "SchmeißeAngel", new Color(202, 242, 109), Categorys.LEGIT);
   }

   @Override
   public void onEnable() {
      this.needsFallbackSlotUpdate = true;
   }

   @Override
   public void onDisable() {
      this.target = null;
      this.targetSelectionSettings.setCurrentTarget((C_42232651)null);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.targetSelectionSettings.setCurrentTarget((C_42232651)null);
      this.target = null;
   }

   @Override
   public void onClick(EventClick event) {
      if (!this.isHoldingRod()) {
         this.rodHeldCounter.reset();
      }

      if (mc.isNotInGui()) {
         if (event.getLeftClicks() > 0 || mc.f_58088711.f_16700522.m_70603120() || mc.f_58088711.f_16700522.getPressTime() > 0) {
            this.ticksSinceLastClick.reset();
         }

         boolean hasActiveFishHook = this.hasActiveFishHook();
         if (this.isHoldingRod()) {
            if (!hasActiveFishHook
               && !this.rodCast
               && this.target != null
               && mc.f_81460813 != null
               && !this.isCrosshairOnEntity()
               && this.rodHeldCounter.hasReached(this.rodExtendReactionTime.getLastIntValue())) {
               event.addRightClicks(1);
               this.rodCast = true;
               this.trackingHook = true;
               this.needsFallbackSlotUpdate = true;
               this.timeHelper.reset();
               this.rodExtendReactionTime.nextValue();
            }
         } else {
            this.rodCast = false;
         }
      }
   }

   @Override
   public void onPostSilentSlot() {
      this.selectedHotbarSlot = -1;
      this.ticksSinceLastClick.increment();
      this.worldReactionCounter.increment();
      this.entityReactionCounter.increment();
      this.rodHeldCounter.increment();
      C_74425583 target2 = this.target;
      this.targetSelectionSettings.setCurrentTarget(target2);
      this.target = this.findTarget();
      if (this.target != null && this.automatedSlotSwitching.getValue()) {
         this.selectedHotbarSlot = this.findRodHotbarSlot();
      }

      if (this.rodCast && this.timeHelper.reached(150L) && this.trackingHook) {
         C_71021207 entityFishHook = this.findOwnFishHook();
         if (entityFishHook != null) {
            C_32594356 pos = new C_32594356(entityFishHook.f_78826675, entityFishHook.f_31030949 + 0.5, entityFishHook.f_97691941);
            if (entityFishHook.f_47825615
               || entityFishHook.f_57125520
               || entityFishHook.f_42219270
               || mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956().m_80741346()) {
               this.worldReactionCounter.reset();
               this.hitWorld = true;
               this.trackingHook = false;
            }

            if (this.target != null) {
               C_94584382 positionEyes = mc.f_28396371.m_53162711(1.0F);
               double distanceToEntityBox = mc.f_28396371.getDistanceToEntityBox(this.target);
               double hookDist = positionEyes.m_74339345(
                  new C_94584382(entityFishHook.f_16319839 / 32.0F, entityFishHook.f_59722398 / 32.0F, entityFishHook.f_79826809 / 32.0F)
               );
               if (mc.f_28396371.getDistanceToEntityBox(entityFishHook) > distanceToEntityBox
                  || hookDist > this.distanceToTarget.getMaxValue()
                  || this.target.f_51635995 == 10) {
                  this.entityReactionCounter.reset();
                  this.hitWorld = false;
                  this.trackingHook = false;
               }
            }
         }
      }

      if (this.rodCast && !this.trackingHook) {
         boolean entityReady = this.entityReactionCounter.hasReached(this.reactionTickTimeEntity.getLastIntValue()) && !this.hitWorld;
         boolean worldReady = this.worldReactionCounter.hasReached(this.reactionTickTimeWorld.getLastIntValue()) && this.hitWorld;
         if (entityReady || worldReady) {
            this.selectedHotbarSlot = this.getFallbackHotbarSlot();
            this.rodCast = false;
            this.reactionTickTimeEntity.nextInt();
            this.reactionTickTimeWorld.nextInt();
         }
      }

      if (this.selectedHotbarSlot != -1) {
         SilentSlotManager.requestSlot(this, 9, this.selectedHotbarSlot, this.silentSlotSwitching.getValue());
      }
   }

   private boolean isCrosshairOnEntity() {
      return mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_19478796;
   }

   private int getFallbackHotbarSlot() {
      if (!this.needsFallbackSlotUpdate) {
         return this.fallbackHotbarSlot;
      } else {
         this.needsFallbackSlotUpdate = false;
         this.fallbackHotbarSlot = -1;
         int n = this.findRodHotbarSlot();
         if (SilentSlotManager.realHotbarSlot != n) {
            this.fallbackHotbarSlot = SilentSlotManager.realHotbarSlot;
         } else {
            ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
            OptionalInt optionalInt = containerSlotQuery.fromSlot(36).emptyOnly().findFirstSlotIndex();
            if (optionalInt.isPresent()) {
               this.fallbackHotbarSlot = optionalInt.getAsInt() - 36;
            } else {
               containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
               containerSlotQuery = containerSlotQuery.fromSlot(36);
               Predicate predicate = obj -> !(obj instanceof C_16776552) && !(obj instanceof C_87525310);
               OptionalInt optionalInt2 = containerSlotQuery.filterItem(predicate).findFirstSlotIndex();
               if (optionalInt2.isPresent()) {
                  this.fallbackHotbarSlot = optionalInt2.getAsInt() - 36;
               } else {
                  int n2 = 0;

                  do {
                     this.fallbackHotbarSlot = DefaultRandomGenerator.instance.nextInt(0, 8);
                  } while (this.fallbackHotbarSlot == n && ++n2 < 10);
               }
            }
         }

         return this.fallbackHotbarSlot;
      }
   }

   public int findRodHotbarSlot() {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
      containerSlotQuery = containerSlotQuery.fromSlot(36);
      OptionalInt optionalInt = containerSlotQuery.filterItem(obj -> obj instanceof C_90405103).findFirstSlotIndex();
      return optionalInt.isPresent() ? optionalInt.getAsInt() - 36 : -1;
   }

   private boolean isHoldingRod() {
      return mc.f_28396371.m_01577449() != null && mc.f_28396371.m_01577449().m_23235460() instanceof C_90405103;
   }

   private boolean hasActiveFishHook() {
      return this.findOwnFishHook() != null;
   }

   private C_71021207 findOwnFishHook() {
      if (mc.f_28396371 != null && mc.f_28396371.f_99754174 != null) {
         return mc.f_28396371.f_99754174;
      } else if (mc.f_26407825 == null) {
         return null;
      } else {
         for (C_42232651 entity : mc.f_26407825.f_97717459) {
            if (entity instanceof C_71021207) {
               C_71021207 entityFishHook = (C_71021207)entity;
               if (entityFishHook.f_79785162.m_98997855().equals(mc.f_69329575.m_46001946())) {
                  return entityFishHook;
               }
            }
         }

         return null;
      }
   }

   private C_74425583 findTarget() {
      C_88708284 heldItemStack = SilentSlotManager.heldItemStack;
      if (!this.weaponWhitelist.isItemAllowed(heldItemStack)) {
         return null;
      } else if (this.lookDownDisableSettings.shouldDisable()) {
         return null;
      } else if (BlockUtil.isScaffoldActiveAndValid() && this.disableWhileScaffold.getValue()) {
         return null;
      } else if ((!ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null)
         && this.onlyWhileKillAuraHasTarget.getValue()) {
         return null;
      } else if (this.isCrosshairOnEntity()) {
         return null;
      } else if (this.ticksSinceLastClick.hasReached(3) && this.onlyAtClicking.getValue()) {
         return null;
      } else {
         EntityTargetSelector entityTargetSelector = EntityTargetSelector.of(mc.f_26407825.f_97717459);
         entityTargetSelector = entityTargetSelector.withTargetFilter(this.targetSelectionSettings.getTargetFilter());
         entityTargetSelector = entityTargetSelector.throughWalls(false);
         entityTargetSelector = entityTargetSelector.maxDistance(this.distanceToTarget.getMaxValue());
         entityTargetSelector = entityTargetSelector.minDistance(this.distanceToTarget.getMinValue());
         entityTargetSelector = entityTargetSelector.withinFov(this.fovYaw.getValue(), this.fovPitch.getValue()).filterFocus();
         entityTargetSelector = entityTargetSelector.filter(obj -> this.isValidTargetState((C_42232651)obj));
         Predicate predicate2 = obj2 -> obj2 instanceof C_74425583
            ? !(RotationUtil.getEntityLookAngleToPlayer((C_74425583)obj2) > this.maxTargetLookFovDiff.getValue())
            : false;
         entityTargetSelector = entityTargetSelector.filter(predicate2);
         Optional optional = entityTargetSelector.sortBy(
               this.targetSelectionSettings.createTargetComparatorKey(ClientManagers.rotationController.getPreviousRotation(), -1.0)
            )
            .findBest();
         return optional.isPresent() && optional.get() instanceof C_74425583 ? (C_74425583)optional.get() : null;
      }
   }

   private boolean isValidTargetState(C_42232651 entity) {
      return !entity.m_96360515() || !this.ignoreEatingTargets.getValue();
   }
}
