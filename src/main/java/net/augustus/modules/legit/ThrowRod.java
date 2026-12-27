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
import net.minecraft.entity.Entity;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.FoodItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SkullItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult.Type;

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
   private LivingEntity target = null;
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
      this.targetSelectionSettings.setCurrentTarget((Entity)null);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.targetSelectionSettings.setCurrentTarget((Entity)null);
      this.target = null;
   }

   @Override
   public void onClick(EventClick event) {
      if (!this.isHoldingRod()) {
         this.rodHeldCounter.reset();
      }

      if (mc.isNotInGui()) {
         if (event.getLeftClicks() > 0 || mc.options.attackKey.isPressed() || mc.options.attackKey.getPressTime() > 0) {
            this.ticksSinceLastClick.reset();
         }

         boolean hasActiveFishHook = this.hasActiveFishHook();
         if (this.isHoldingRod()) {
            if (!hasActiveFishHook
               && !this.rodCast
               && this.target != null
               && mc.crosshairTarget != null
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
      LivingEntity target2 = this.target;
      this.targetSelectionSettings.setCurrentTarget(target2);
      this.target = this.findTarget();
      if (this.target != null && this.automatedSlotSwitching.getValue()) {
         this.selectedHotbarSlot = this.findRodHotbarSlot();
      }

      if (this.rodCast && this.timeHelper.reached(150L) && this.trackingHook) {
         FishingBobberEntity entityFishHook = this.findOwnFishHook();
         if (entityFishHook != null) {
            BlockPos pos = new BlockPos(entityFishHook.x, entityFishHook.y + 0.5, entityFishHook.z);
            if (entityFishHook.onGround || entityFishHook.inGround || entityFishHook.removed || mc.world.getBlockState(pos.down()).getBlock().isOpaque()) {
               this.worldReactionCounter.reset();
               this.hitWorld = true;
               this.trackingHook = false;
            }

            if (this.target != null) {
               Vec3d positionEyes = mc.player.getEyePosition(1.0F);
               double distanceToEntityBox = mc.player.getDistanceToEntityBox(this.target);
               double hookDist = positionEyes.distanceTo(
                  new Vec3d(entityFishHook.lastKnownX / 32.0F, entityFishHook.lastKnownY / 32.0F, entityFishHook.lastKnownZ / 32.0F)
               );
               if (mc.player.getDistanceToEntityBox(entityFishHook) > distanceToEntityBox
                  || hookDist > this.distanceToTarget.getMaxValue()
                  || this.target.damagedTimer == 10) {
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
      return mc.crosshairTarget != null && mc.crosshairTarget.type == Type.ENTITY;
   }

   private int getFallbackHotbarSlot() {
      if (!this.needsFallbackSlotUpdate) {
         return this.fallbackHotbarSlot;
      }

      this.needsFallbackSlotUpdate = false;
      this.fallbackHotbarSlot = -1;
      int n = this.findRodHotbarSlot();
      if (SilentSlotManager.realHotbarSlot != n) {
         this.fallbackHotbarSlot = SilentSlotManager.realHotbarSlot;
      } else {
         ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.player.playerMenu);
         OptionalInt optionalInt = containerSlotQuery.fromSlot(36).emptyOnly().findFirstSlotIndex();
         if (optionalInt.isPresent()) {
            this.fallbackHotbarSlot = optionalInt.getAsInt() - 36;
         } else {
            containerSlotQuery = ContainerSlotQuery.of(mc.player.playerMenu);
            containerSlotQuery = containerSlotQuery.fromSlot(36);
            Predicate predicate = obj -> !(obj instanceof FoodItem) && !(obj instanceof SkullItem);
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

   public int findRodHotbarSlot() {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.player.playerMenu);
      containerSlotQuery = containerSlotQuery.fromSlot(36);
      OptionalInt optionalInt = containerSlotQuery.filterItem(obj -> obj instanceof FishingRodItem).findFirstSlotIndex();
      return optionalInt.isPresent() ? optionalInt.getAsInt() - 36 : -1;
   }

   private boolean isHoldingRod() {
      return mc.player.getItemInHand() != null && mc.player.getItemInHand().getItem() instanceof FishingRodItem;
   }

   private boolean hasActiveFishHook() {
      return this.findOwnFishHook() != null;
   }

   private FishingBobberEntity findOwnFishHook() {
      if (mc.player != null && mc.player.fishingBobber != null) {
         return mc.player.fishingBobber;
      }

      if (mc.world == null) {
         return null;
      }

      for (Entity entity : (Iterable<Entity>)(Iterable)mc.world.entities) {
         if (entity instanceof FishingBobberEntity) {
            FishingBobberEntity entityFishHook = (FishingBobberEntity)entity;
            if (entityFishHook.thrower.getName().equals(mc.session.getUsername())) {
               return entityFishHook;
            }
         }
      }

      return null;
   }

   private LivingEntity findTarget() {
      ItemStack heldItemStack = SilentSlotManager.heldItemStack;
      if (!this.weaponWhitelist.isItemAllowed(heldItemStack)) {
         return null;
      }

      if (this.lookDownDisableSettings.shouldDisable()) {
         return null;
      }

      if (BlockUtil.isScaffoldActiveAndValid() && this.disableWhileScaffold.getValue()) {
         return null;
      }

      if ((!ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null)
         && this.onlyWhileKillAuraHasTarget.getValue()) {
         return null;
      }

      if (this.isCrosshairOnEntity()) {
         return null;
      }

      if (this.ticksSinceLastClick.hasReached(3) && this.onlyAtClicking.getValue()) {
         return null;
      }

      EntityTargetSelector entityTargetSelector = EntityTargetSelector.of(mc.world.entities);
      entityTargetSelector = entityTargetSelector.withTargetFilter(this.targetSelectionSettings.getTargetFilter());
      entityTargetSelector = entityTargetSelector.throughWalls(false);
      entityTargetSelector = entityTargetSelector.maxDistance(this.distanceToTarget.getMaxValue());
      entityTargetSelector = entityTargetSelector.minDistance(this.distanceToTarget.getMinValue());
      entityTargetSelector = entityTargetSelector.withinFov(this.fovYaw.getValue(), this.fovPitch.getValue()).filterFocus();
      entityTargetSelector = entityTargetSelector.filter(obj -> this.isValidTargetState((Entity)obj));
      Predicate predicate2 = obj2 -> obj2 instanceof LivingEntity
         ? !(RotationUtil.getEntityLookAngleToPlayer((LivingEntity)obj2) > this.maxTargetLookFovDiff.getValue())
         : false;
      entityTargetSelector = entityTargetSelector.filter(predicate2);
      Optional optional = entityTargetSelector.sortBy(
            this.targetSelectionSettings.createTargetComparatorKey(ClientManagers.rotationController.getPreviousRotation(), -1.0)
         )
         .findBest();
      return optional.isPresent() && optional.get() instanceof LivingEntity ? (LivingEntity)optional.get() : null;
   }

   private boolean isValidTargetState(Entity entity) {
      return !entity.isUsingItem() || !this.ignoreEatingTargets.getValue();
   }
}
