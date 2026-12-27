package net.augustus.modules.legit;

import java.awt.Color;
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
import net.augustus.utils.render.ShaderRenderPass;
import net.augustus.utils.rotation.EntityBoundsUtil;
import net.augustus.utils.rotation.MoveFixMode;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationController;
import net.augustus.utils.rotation.RotationEngine;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.simulation.EntityMovementPredictor;
import net.augustus.utils.simulation.ProjectileSimulator;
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

public class AutoRod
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
   private int fallbackHotbarSlot;
   private boolean hookHitTarget;
   private final RotationEngine rotationEngine;

   public AutoRod() {
      super("AutoRod", "AutomatischeAngel", new Color(203, 232, 162), Categorys.LEGIT);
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
      this.fallbackHotbarSlot = -1;
      this.hookHitTarget = false;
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
      if (this.canUseRod() && (!ClientManagers.moduleManager.scaffold.isToggled() || !this.disableWhileScaffold.getValue())) {
         this.target = this.findTarget();
         if (this.target != null) {
            if (RotationUtil.getEntityLookAngleToPlayer(this.target) > this.maxTargetLookFovDiff.getValue()) {
               this.target = null;
               return;
            }

            double[] doubles = new double[]{this.target.x, this.target.y, this.target.z};
            this.predictedFlightTicks = this.estimateImpactTicks(this.target, 4) + 2;
            if (this.predictedFlightTicks >= 0) {
               int predictedFlightTicks2 = this.predictedFlightTicks;
               doubles = EntityMovementPredictor.predictFullState(this.target, predictedFlightTicks2);
            }

            this.predictedTargetPos = new Vec3d(doubles[0], doubles[1], doubles[2]);
            double d2 = doubles[0] - mc.player.x;
            double d3 = doubles[1] + this.target.height / 1.7 - (mc.player.y + mc.player.getEyeHeight());
            double d4 = doubles[2] - mc.player.z;
            float f = (float)Math.toDegrees(Math.atan2(d4, d2)) - 90.0F;
            double d5 = MathHelper.sqrt(d2 * d2 + d4 * d4);
            double distanceToEntity = mc.player.distanceTo(this.target);
            float f2 = (float)((float)(-(Math.atan2(d3, d5) * 180.0 / Math.PI)) - 0.55F * Math.max(0.0, distanceToEntity - 3.0));
            Rotation rotation = this.rotationEngine.rotateTowards(f, f2, ClientManagers.rotationController.getPreviousRotation());
            if (distanceToEntity > 4.0) {
               for (int i = -20; i < 20; i++) {
                  ProjectileSimulator projectileSimulator = new ProjectileSimulator();
                  LocalClientPlayerEntity thePlayer = mc.player;
                  ItemStack stack = mc.player.playerMenu.getSlot(this.findRodHotbarSlot() + 36).getItem();
                  float f3 = rotation.pitch + i;
                  projectileSimulator.initFromShooterAngles(thePlayer, stack, rotation.yaw, f3);
                  double d6 = this.target.width / 2.0F + 0.1F;
                  if (projectileSimulator.willFishingHookHitTarget(
                     100,
                     this.target,
                     new Box(doubles[0] - d6, doubles[1], doubles[2] - d6, doubles[0] + d6, doubles[1] + this.target.height / 2.0F, doubles[2] + d6)
                  )) {
                     RotationController rotationController = ClientManagers.rotationController;
                     Rotation rotation2 = RotationUtil.applyGcdFix(
                        rotation.yaw,
                        rotation.pitch + i,
                        ClientManagers.rotationController.getPreviousRotation().yaw,
                        ClientManagers.rotationController.getPreviousRotation().pitch
                     );
                     rotationController.requestRotation(rotation2, 0, this);
                     return;
                  }
               }
            }

            ClientManagers.rotationController.requestRotation(rotation, 0, this);
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (this.target != null) {
         FishingBobberEntity entityFishHook = this.findOwnFishHook();
         if (entityFishHook == null && !this.rodCast && this.target.damagedTimer < this.predictedFlightTicks) {
            event.addRightClicks(1);
            this.ticksSinceCast = 0;
            this.rodCast = true;
            this.needsFallbackSlotUpdate = true;
         }

         if (entityFishHook != null && this.rightClickIfRodOnTarget.getValue() && !this.rodCast && this.ticksSinceCast > 3 && this.pendingRightClickReel) {
            event.addRightClicks(1);
            this.pendingRightClickReel = false;
         }
      }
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

      if (this.selectedHotbarSlot != this.findRodHotbarSlot() || mc.interactionManager.selectedHotbarSlot != this.findRodHotbarSlot()) {
         this.rodCast = false;
      }

      if ((
            mc.player.inventory.selectedSlot != this.findRodHotbarSlot() && !this.combat.getValue()
               || this.combat.getValue() && this.selectedHotbarSlot != this.findRodHotbarSlot()
         )
         && this.hasActiveFishHook()) {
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
      if (this.target != null && !this.moveFix.getValue()) {
         event.setYaw(Augustus.getInstance().getYawPitchHelper().realYaw);
      }
   }

   @Override
   public void onJumpMove(EventMove event) {
      if (this.target != null && !this.moveFix.getValue()) {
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
         BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderPredictedTargetBox(f2, f5, f3, f4, shaderRenderPass));
      }

      RenderUtil.end3DRender();
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.target = null;
      this.targetSelectionSettings.setCurrentTarget((Entity)null);
   }

   private int estimateImpactTicks(LivingEntity entity, int n) {
      int n2 = -1;

      for (int i = 0; i < n; i++) {
         double d = entity.x - mc.player.x;
         double d2 = entity.y + this.target.height / 1.7 - (mc.player.y + mc.player.getEyeHeight());
         double d3 = entity.z - mc.player.z;
         double[] doubles = EntityMovementPredictor.predictFullState(this.target, n2);
         if (n2 != -1) {
            d = doubles[0] - mc.player.x;
            d2 = doubles[1] + this.target.height / 1.7 - (mc.player.y + mc.player.getEyeHeight());
            d3 = doubles[2] - mc.player.z;
         }

         float f = (float)Math.toDegrees(Math.atan2(d3, d)) - 90.0F;
         double d4 = MathHelper.sqrt(d * d + d3 * d3);
         double distanceToEntity = mc.player.distanceTo(this.target);
         float f2 = (float)((float)(-(Math.atan2(d2, d4) * 180.0 / Math.PI)) - 0.55F * Math.max(0.0, distanceToEntity - 3.0));
         float f3 = RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().yaw, f, 180.0F);
         float f4 = RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().pitch, f2, 180.0F);
         ProjectileSimulator projectileSimulator = new ProjectileSimulator();
         projectileSimulator.initFromShooterAngles(mc.player, mc.player.playerMenu.getSlot(this.findRodHotbarSlot() + 36).getItem(), f3, f4);
         double d5 = entity.width / 2.0F + 0.1F;
         n2 = projectileSimulator.simulateFishingHookHitTick(
            100, entity, new Box(doubles[0] - d5, doubles[1] - 0.1F, doubles[2] - d5, doubles[0] + d5, doubles[1] + entity.height + 0.1F, doubles[2] + d5)
         );
         if (n2 == Integer.MAX_VALUE) {
            return 0;
         }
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

   private void renderPredictedTargetBox(float f, float f2, float f3, float f4, ShaderRenderPass shaderRenderPass) {
      RenderUtil.setGlColor(this.blurShadowSettings.resolvePassColor(shaderRenderPass, this.espColor.getColorInt(0)));
      RenderUtil.drawFilledBox(f - f2, f3, f4 - f2, f + f2, f3 + this.target.height, f4 + f2);
   }
}
