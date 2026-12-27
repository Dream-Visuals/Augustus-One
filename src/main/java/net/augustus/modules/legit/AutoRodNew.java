package net.augustus.modules.legit;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventMove;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.MoveListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.LookDownDisableSettings;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.settings.WeaponFilterSettings;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.EntityTargetSelector;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.ContainerSlotQuery;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.rotation.EntityBoundsUtil;
import net.augustus.utils.rotation.MoveFixMode;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationEngine;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.simulation.ProjectileSimulator;
import net.augustus.utils.simulation.TrajectoryPredictionUtil;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.FoodItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MilkBucketItem;
import net.minecraft.item.PotionItem;
import net.minecraft.item.SkullItem;
import net.minecraft.item.SwordItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AutoRodNew
   extends Module
   implements LoadWorldListener,
   MoveListener,
   ClickListener,
   TickListener,
   MoveInputListener,
   RenderListener,
   SilentSlotListener {
   private final SettingGroup rotations = new SettingGroup(this, "Rotations", true);
   private final DoubleValue maxTargetLookFovDiff = new DoubleValue(this, "MaxTargetLookFovDiff", 180.0, 20.0, 180.0, 0);
   public final DoubleValue fovYaw = (DoubleValue)new DoubleValue(this, "FovYaw", 90.0, 0.0, 180.0, 0).markVisualOnly();
   public final DoubleValue fovPitch = (DoubleValue)new DoubleValue(this, "FovPitch", 90.0, 0.0, 180.0, 0).markVisualOnly();
   public final DoubleValue maxRodRange = new DoubleValue(this, "MaxRodRange", 10.0, 0.0, 20.0, 2);
   public final BooleanValue moveFix = new BooleanValue(this, "MoveFix", true);
   private final TargetSelectionSettings targetSelectionSettings = new TargetSelectionSettings(this, TargetFilterPresets.createCombatFilter()).withSorting();
   public final BooleanValue ignoreEatingTargets = new BooleanValue(this, "IgnoreEatingTargets", true);
   public final BooleanValue combat = new BooleanValue(this, "Combat", true);
   public final BooleanValue onlyRodIfNotInReach = new BooleanValue(this, "OnlyRodIfNotInReach", false);
   public final BooleanValue luckyThrow = new BooleanValue(this, "LuckyThrow", false);
   public final BooleanValue click = new BooleanValue(this, "Click", true);
   public final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   public final BooleanValue disableWhileScaffold = new BooleanValue(this, "DisableWhileScaffold", true);
   public final BooleanValue onlyWhileKillAuraHasTarget = new BooleanValue(this, "OnlyWhileKillAuraHasTarget", false);
   public final BooleanValue rightClickIfRodOnTarget = new BooleanValue(this, "RightClickIfRodOnTarget", false);
   public final WeaponFilterSettings weaponWhitelist = new WeaponFilterSettings(this, "WeaponWhitelist");
   public final LookDownDisableSettings lookDownDisableSettings = new LookDownDisableSettings(this);
   public final BooleanValue esp = new BooleanValue(this, "ESP", true);
   public final ColorSetting espColor;
   public final BlurShadowSettings blurShadowSettings;
   private final TimeHelper timeHelper;
   private int ticksSinceCast;
   private int selectedHotbarSlot;
   private LivingEntity target;
   private Vec3d predictedTargetPos;
   private int predictedFlightTicks;
   private boolean rodCast;
   private boolean pendingRightClickReel;
   private boolean needsFallbackSlotUpdate;
   private boolean hookHitTarget;
   private int fallbackHotbarSlot;
   private final RotationEngine rotationEngine;
   private Box predictedTargetBox;

   public AutoRodNew() {
      super("AutoRodNew", "AutomatischeAngel", new Color(203, 232, 162), Categorys.LEGIT);
      ColorSetting colorSetting = new ColorSetting(this, "ESPColor", Color.GREEN);
      BooleanValue esp2 = this.esp;
      this.espColor = (ColorSetting)colorSetting.withVisibility(() -> esp2.getValue());
      this.blurShadowSettings = new BlurShadowSettings(this).disableBlurByDefault().withCustomShadowColor(Color.black);
      this.timeHelper = new TimeHelper();
      this.ticksSinceCast = 0;
      this.selectedHotbarSlot = -1;
      this.target = null;
      this.predictedTargetPos = null;
      this.predictedFlightTicks = 0;
      this.rodCast = false;
      this.pendingRightClickReel = false;
      this.needsFallbackSlotUpdate = false;
      this.hookHitTarget = false;
      this.fallbackHotbarSlot = -1;
      this.rotationEngine = new RotationEngine(this, this.rotations);
   }

   @Override
   public void onEnable() {
      this.predictedFlightTicks = 0;
      this.rodCast = false;
      this.needsFallbackSlotUpdate = true;
   }

   @Override
   public void onDisable() {
      this.target = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(28);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onEarlyTick() {
      if (!mc.options.attackKey.isPressed()) {
         this.timeHelper.reset();
      }

      LivingEntity target2 = this.target;
      this.targetSelectionSettings.setCurrentTarget(target2);
      this.target = null;
      this.predictedTargetBox = null;
      if (this.canUseRod() && (!ClientManagers.moduleManager.scaffold.isToggled() || !this.disableWhileScaffold.getValue())) {
         this.target = this.findTarget();
         if (this.target != null) {
            if (RotationUtil.getEntityLookAngleToPlayer(this.target) > this.maxTargetLookFovDiff.getValue()) {
               this.target = null;
               return;
            }

            this.predictedFlightTicks = this.estimateImpactTicks(this.target, 8);
            if (this.predictedFlightTicks < 0 || this.predictedFlightTicks >= 10) {
               return;
            }

            int n = mc.player.ticks + this.predictedFlightTicks;
            int ticksExisted = mc.player.ticks;
            LivingEntity target4 = this.target;
            Vec3d clampedPosition = TrajectoryPredictionUtil.getClampedPosition(
               TrajectoryPredictionUtil.predictTargetPositions(mc.player, target4, ticksExisted, n, true), 99999
            );
            if (this.combat.getValue() && this.onlyRodIfNotInReach.getValue() && !this.isTargetOutOfReachDuringFlight()) {
               return;
            }

            double d2 = this.target.width / 2.0F + 0.1F;
            Box box = new Box(
               clampedPosition.x - d2,
               clampedPosition.y,
               clampedPosition.z - d2,
               clampedPosition.x + d2,
               clampedPosition.y + this.target.height / 2.0F,
               clampedPosition.z + d2
            );
            this.predictedTargetPos = clampedPosition;
            int n4 = mc.player.ticks + 1;
            int ticksExisted2 = mc.player.ticks;
            int ticksExisted3 = mc.player.ticks;
            Vec3d vec = (Vec3d)TrajectoryPredictionUtil.predictPlayerPositions(mc.player, ticksExisted3, ticksExisted2, 0, n4).get(0);
            double d3 = clampedPosition.x - vec.x;
            double d4 = clampedPosition.y + this.target.height / 1.7 - (vec.y + mc.player.getEyeHeight());
            double d5 = clampedPosition.z - vec.z;
            float f = (float)Math.toDegrees(Math.atan2(d5, d3)) - 90.0F;
            double d6 = MathHelper.sqrt(d3 * d3 + d5 * d5);
            double distanceToEntity = mc.player.distanceTo(this.target);
            float f2 = (float)((float)(-(Math.atan2(d4, d6) * 180.0 / Math.PI)) - 0.55F * Math.max(0.0, distanceToEntity - 3.0));
            Rotation rotation = this.rotationEngine.rotateTowards(f, f2, ClientManagers.rotationController.getPreviousRotation());
            ClientManagers.rotationController.requestRotation(rotation, 0, this);
            this.predictedTargetBox = box;
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      this.selectedHotbarSlot = this.findRodHotbarSlot();
      if (this.target != null) {
         FishingBobberEntity entityFishHook = this.findOwnFishHook();
         if (entityFishHook == null
            && !this.rodCast
            && this.target.damagedTimer < this.predictedFlightTicks
            && this.predictedTargetBox != null
            && (!this.combat.getValue() || !this.onlyRodIfNotInReach.getValue() || this.isTargetOutOfReachDuringFlight())
            && (this.luckyThrow.getValue() || this.willCurrentRotationHitTarget())) {
            event.addRightClicks(1);
            this.ticksSinceCast = 0;
            this.rodCast = true;
            this.needsFallbackSlotUpdate = true;
            this.hookHitTarget = false;
         }

         if (entityFishHook != null && this.rightClickIfRodOnTarget.getValue() && !this.rodCast && this.ticksSinceCast > 3 && this.pendingRightClickReel) {
            event.addRightClicks(1);
            this.pendingRightClickReel = false;
         }
      }
   }

   private boolean isTargetOutOfReachDuringFlight() {
      int n = mc.player.ticks + this.predictedFlightTicks;
      int ticksExisted = mc.player.ticks;
      int ticksExisted2 = mc.player.ticks;
      ArrayList list = TrajectoryPredictionUtil.predictPlayerPositions(mc.player, ticksExisted2, ticksExisted, 0, n);
      int n2 = mc.player.ticks + this.predictedFlightTicks;
      int ticksExisted3 = mc.player.ticks;
      LivingEntity target2 = this.target;
      ArrayList list2 = TrajectoryPredictionUtil.predictTargetPositions(mc.player, target2, ticksExisted3, n2);
      int n3 = Math.max(list.size(), list2.size());
      double eyeHeight = mc.player.getEyeHeight();

      for (int i = 0; i < n3; i++) {
         Vec3d vec = TrajectoryPredictionUtil.getClampedPosition(list, i).add(0.0, eyeHeight, 0.0);
         Vec3d clampedPosition = TrajectoryPredictionUtil.getClampedPosition(list2, i);
         if (RotationUtil.clampPointToBox(vec, EntityBoundsUtil.getEntityBoundingBoxAt(this.target, clampedPosition, true)).distanceTo(vec) <= 3.0) {
            return false;
         }
      }

      return true;
   }

   private boolean willCurrentRotationHitTarget() {
      ProjectileSimulator projectileSimulator = new ProjectileSimulator();
      LocalClientPlayerEntity thePlayer = mc.player;
      ItemStack stack = mc.player.playerMenu.getSlot(this.findRodHotbarSlot() + 36).getItem();
      float lastReportedPitch = mc.player.sentPitch;
      projectileSimulator.initFromShooterAngles(thePlayer, stack, mc.player.sentYaw, lastReportedPitch);
      Box predictedTargetBox2 = this.predictedTargetBox;
      return projectileSimulator.willFishingHookHitTarget(100, this.target, predictedTargetBox2);
   }

   @Override
   public void onPostSilentSlot() {
      this.selectedHotbarSlot = this.findRodHotbarSlot();
      if (this.target != null) {
         FishingBobberEntity entityFishHook = this.findOwnFishHook();
         if (entityFishHook != null) {
            BlockPos pos = new BlockPos(entityFishHook.x, entityFishHook.y + 0.5, entityFishHook.z);
            Vec3d positionEyes = mc.player.getEyePosition(1.0F);
            double distanceToEntityBox = mc.player.getDistanceToEntityBox(this.target);
            double distanceToEntityBox2 = mc.player.getDistanceToEntityBox(entityFishHook);
            Vec3d vec = new Vec3d(entityFishHook.lastKnownX / 32.0F, entityFishHook.lastKnownY / 32.0F, entityFishHook.lastKnownZ / 32.0F);
            if (distanceToEntityBox2 > distanceToEntityBox
               || positionEyes.distanceTo(vec) > this.maxRodRange.getValue()
               || entityFishHook.onGround
               || entityFishHook.inGround
               || this.target.damagedTimer == 10
               || entityFishHook.removed
               || mc.world.getBlockState(pos.down()).getBlock().isOpaque()) {
               if (this.target.damagedTimer == 10) {
                  this.hookHitTarget = true;
               }

               if (EntityBoundsUtil.getEntityBoundingBoxAt(entityFishHook, vec, true)
                  .intersects(
                     EntityBoundsUtil.getEntityBoundingBoxAt(
                        this.target, new Vec3d(this.target.lastKnownX / 32.0F, this.target.lastKnownY / 32.0F, this.target.lastKnownZ / 32.0F), true
                     )
                  )) {
                  this.hookHitTarget = true;
               }

               if (this.ticksSinceCast > 3) {
                  if (!this.hookHitTarget || !this.rightClickIfRodOnTarget.getValue()) {
                     this.selectedHotbarSlot = this.getFallbackHotbarSlot();
                  } else if (this.rodCast) {
                     this.pendingRightClickReel = true;
                  }

                  this.rodCast = false;
               }
            }
         }
      } else if (this.hasActiveFishHook() && this.ticksSinceCast > 3) {
         this.selectedHotbarSlot = this.getFallbackHotbarSlot();
         this.rodCast = false;
      }

      if (this.selectedHotbarSlot == this.findRodHotbarSlot()) {
         if (mc.interactionManager.selectedHotbarSlot != this.findRodHotbarSlot()) {
            this.rodCast = false;
         }
      } else {
         this.rodCast = false;
      }

      if (mc.player.inventory.selectedSlot != this.findRodHotbarSlot() && !this.combat.getValue()) {
         if (this.hasActiveFishHook()) {
            this.selectedHotbarSlot = this.getFallbackHotbarSlot();
            this.rodCast = false;
         }
      } else if (this.combat.getValue() && this.selectedHotbarSlot != this.findRodHotbarSlot() && this.hasActiveFishHook()) {
         this.selectedHotbarSlot = this.getFallbackHotbarSlot();
         this.rodCast = false;
      }

      this.ticksSinceCast++;
      if (this.target != null && !mc.player.hasItemInUse()) {
         SilentSlotManager.requestSlot(this, 2, this.selectedHotbarSlot, this.silentSlotSwitching.getValue());
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.target != null && this.moveFix.getValue() && ClientManagers.rotationController.isOwnedBy(this)) {
         event.setMoveFixMode(MoveFixMode.DEFAULT);
      }
   }

   @Override
   public void onMoveFlying(EventMove event) {
      if (this.target != null && !this.moveFix.getValue() && ClientManagers.rotationController.isOwnedBy(this)) {
         event.setYaw(Augustus.getInstance().getYawPitchHelper().realYaw);
      }
   }

   @Override
   public void onJumpMove(EventMove event) {
      if (this.target != null && !this.moveFix.getValue() && ClientManagers.rotationController.isOwnedBy(this)) {
         event.setYaw(Augustus.getInstance().getYawPitchHelper().realYaw);
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      RenderUtil.begin3DRender();
      if (this.esp.getValue() && this.target != null && this.predictedTargetPos != null) {
         float f2 = (float)((float)this.predictedTargetPos.x - mc.getEntityRenderDispatcher().getRenderPosX());
         float f3 = (float)((float)this.predictedTargetPos.y - mc.getEntityRenderDispatcher().getRenderPosY());
         float f4 = (float)((float)this.predictedTargetPos.z - mc.getEntityRenderDispatcher().getRenderPosZ());
         float f5 = this.target.width / 2.0F;
         BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
         BlurShadowManager.submitRenderTask(false, shaderRenderPass -> {
            RenderUtil.setGlColor(this.blurShadowSettings.resolvePassColor(shaderRenderPass, this.espColor.getColorInt(0)));
            RenderUtil.drawFilledBox(f2 - f5, f3, f4 - f5, f2 + f5, f3 + this.target.height, f4 + f5);
         });
      }

      RenderUtil.end3DRender();
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.target = null;
      this.targetSelectionSettings.setCurrentTarget((Entity)null);
   }

   private int estimateImpactTicks(LivingEntity entity, int n) {
      ArrayList list = new ArrayList();
      int n2 = 1;
      boolean flag = false;
      double d = entity.width / 2.0F + 0.1F;
      ItemStack stack = mc.player.playerMenu.getSlot(this.findRodHotbarSlot() + 36).getItem();
      int n3 = mc.player.ticks + 1;
      int ticksExisted = mc.player.ticks;
      int ticksExisted2 = mc.player.ticks;
      Vec3d clampedPosition = TrajectoryPredictionUtil.getClampedPosition(
         TrajectoryPredictionUtil.predictPlayerPositions(mc.player, ticksExisted2, ticksExisted, 0, n3), 999
      );

      for (int i = 0; i < n; i++) {
         ArrayList list3;
         if (n2 <= list.size() && n2 > 0) {
            list3 = list;
         } else {
            int n4 = mc.player.ticks + n2;
            int ticksExisted3 = mc.player.ticks;
            list3 = list = TrajectoryPredictionUtil.predictTargetPositions(mc.player, entity, ticksExisted3, n4, true);
         }

         Vec3d clampedPosition2 = TrajectoryPredictionUtil.getClampedPosition(list3, 9999);
         double xCoord = clampedPosition2.x;
         double yCoord = clampedPosition2.y;
         double zCoord = clampedPosition2.z;
         double d2 = xCoord - clampedPosition.x;
         double d3 = yCoord + this.target.getEyeHeight() - (clampedPosition.y + mc.player.getEyeHeight());
         double d4 = zCoord - clampedPosition.z;
         float f = (float)Math.toDegrees(Math.atan2(d4, d2)) - 90.0F;
         float f2 = (float)(-(MathHelper.fastAtan2(d3, MathHelper.sqrt(d2 * d2 + d4 * d4)) * 180.0 / Math.PI));
         float f3 = RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().yaw, f, 180.0F);
         Box box = new Box(xCoord - d, yCoord + 0.2, zCoord - d, xCoord + d, yCoord + entity.height, zCoord + d);

         for (float j = 0.0F; j < 20.0F; j += 0.2F) {
            boolean flag3 = false;

            for (int k = -1; k < 2; k += 2) {
               float f4 = f2 + j * k;
               ProjectileSimulator projectileSimulator = new ProjectileSimulator();
               projectileSimulator.initFromShooterAngles(mc.player, stack, f3, f4);
               int n6 = projectileSimulator.simulateFishingHookHitTick(100, entity, box);
               if (n6 != Integer.MAX_VALUE) {
                  if (!flag && i == n - 1 && n6 <= n2 - 1) {
                     flag = true;
                  }

                  n2 = n6 + 1;
                  flag3 = true;
                  break;
               }
            }

            if (flag3) {
               break;
            }
         }
      }

      if (!flag) {
         n2 = -1000;
      }

      return n2;
   }

   public boolean canUseRod() {
      if ((
            mc.player.getItemInHand() == null
               || !(mc.player.getItemInHand().getItem() instanceof FoodItem)
                  && !(mc.player.getItemInHand().getItem() instanceof SwordItem)
                  && !(mc.player.getItemInHand().getItem() instanceof PotionItem)
                  && !(mc.player.getItemInHand().getItem() instanceof MilkBucketItem)
               || !mc.options.useKey.isPressed()
         )
         && mc.isNotInGui()
         && (mc.player.getItemInHand() != null && mc.player.getItemInHand().getItem() instanceof FishingRodItem || this.combat.getValue())
         && this.selectedHotbarSlot != -1
         && this.findRodHotbarSlot() != -1
         && !mc.options.useKey.isPressed()
         && (this.timeHelper.reached(100L) || !this.click.getValue())
         && (
            !this.onlyWhileKillAuraHasTarget.getValue()
               || ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
         )) {
         ItemStack heldItemStack = SilentSlotManager.heldItemStack;
         if (this.weaponWhitelist.isItemAllowed(heldItemStack) && !this.lookDownDisableSettings.shouldDisable()) {
            return true;
         }
      }

      return false;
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

   public int findRodHotbarSlot() {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.player.playerMenu);
      containerSlotQuery = containerSlotQuery.fromSlot(36);
      OptionalInt optionalInt = containerSlotQuery.filterItem(obj -> obj instanceof FishingRodItem).findFirstSlotIndex();
      return optionalInt.isPresent() ? optionalInt.getAsInt() - 36 : -1;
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

   public LivingEntity getTarget() {
      return this.target;
   }

   private LivingEntity findTarget() {
      EntityTargetSelector entityTargetSelector = EntityTargetSelector.of(mc.world.entities);
      entityTargetSelector = entityTargetSelector.withTargetFilter(this.targetSelectionSettings.getTargetFilter());
      entityTargetSelector = entityTargetSelector.throughWalls(false);
      entityTargetSelector = entityTargetSelector.maxDistance(this.maxRodRange.getValue());
      entityTargetSelector = entityTargetSelector.withinFov(this.fovYaw.getValue(), this.fovPitch.getValue()).filterFocus();
      entityTargetSelector = entityTargetSelector.filter(obj -> this.isValidTargetState((Entity)obj));
      Optional optional = entityTargetSelector.sortBy(
            this.targetSelectionSettings.createTargetComparatorKey(ClientManagers.rotationController.getPreviousRotation(), -1.0)
         )
         .findBest();
      LivingEntity entity = optional.isPresent() && optional.get() instanceof LivingEntity ? (LivingEntity)optional.get() : null;
      if (this.combat.getValue() && entity != null && mc.player.getDistanceToEntityBox(entity) < 3.2) {
         entity = null;
      }

      return entity;
   }

   private boolean isValidTargetState(Entity entity) {
      return !entity.isUsingItem() || !this.ignoreEatingTargets.getValue();
   }
}
