package net.augustus.modules.combat;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.LookDownDisableSettings;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.utils.combat.EntityTargetSelector;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.ContainerSlotQuery;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.MoveFixMode;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationEngine;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.simulation.EntityMovementPredictor;
import net.augustus.utils.simulation.ProjectileSimulator;
import net.augustus.utils.simulation.TrajectoryPredictionUtil;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_54839583;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_87686542;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_98888256;

public class ProjectileAimBot extends Module implements TickListener, ClickListener, SilentSlotListener, MoveInputListener {
   private final SettingGroup rotations = new SettingGroup(this, "Rotations", true);
   private final DoubleValue maxTargetLookFovDiff = new DoubleValue(this, "MaxTargetLookFovDiff", 180.0, 20.0, 180.0, 0);
   private final BooleanValue combat = new BooleanValue(this, "Combat", true);
   private final BooleanValue predict = new BooleanValue(this, "Predict", true);
   private final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private final BooleanValue onlyAtKillAura;
   private final BooleanValue onlyKillAuraTarget;
   private final DoubleValue aimRange;
   private final BooleanValue assistAtRightClick;
   private final TargetSelectionSettings targetSelection;
   private final LookDownDisableSettings lookDownDisable;
   private C_74425583 target;
   private int predictedFlightTicks;
   private int ticksSinceThrow;
   private final RotationEngine rotationEngine;
   private C_82690114 predictedTargetBox;
   private int lastPredictionTick;

   public ProjectileAimBot() {
      super("ProjectileAimBot", "ProjektilZielhilfe", new Color(250, 233, 85), Categorys.COMBAT);
      BooleanValue booleanValue = new BooleanValue(this, "OnlyAtKillAura", true);
      BooleanValue combat2 = this.combat;
      this.onlyAtKillAura = (BooleanValue)booleanValue.withVisibility(() -> combat2.getValue());
      this.onlyKillAuraTarget = (BooleanValue)new BooleanValue(this, "OnlyKillAuraTarget", true).withVisibility(() -> this.isOnlyKillAuraTargetVisible());
      this.aimRange = new DoubleValue(this, "AimRange", 10.0, 3.0, 15.0, 1).visibleWhen(() -> this.isAimRangeVisible());
      this.assistAtRightClick = new BooleanValue(this, "AssistAtRightClick", false);
      this.targetSelection = new TargetSelectionSettings(this, TargetFilterPresets.createCombatFilter()).withSorting();
      this.lookDownDisable = new LookDownDisableSettings(this);
      this.target = null;
      this.predictedFlightTicks = 0;
      this.ticksSinceThrow = 0;
      this.rotationEngine = new RotationEngine(this, this.rotations);
      this.predictedTargetBox = null;
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.target = null;
      this.targetSelection.setCurrentTarget((C_42232651)null);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.isNotInGui()) {
         this.ticksSinceThrow++;
         if (this.isHoldingProjectileForAssist() && event.isRightMouseDown()) {
            event.setAllowRightClick(false);
         }

         if (this.target != null && ClientManagers.rotationController.isOwnedBy(this)) {
            if ((mc.f_28396371.f_41909716 - 1 == this.lastPredictionTick || this.predict.getValue()) && !this.willProjectileHitTarget(this.target)) {
               return;
            }

            if (this.ticksSinceThrow > 10) {
               this.ticksSinceThrow = 0;
               event.addRightClicks(1);
               event.setAllowRightClick(true);
            }
         }
      }
   }

   private boolean willProjectileHitTarget(C_74425583 entity) {
      ProjectileSimulator projectileSimulator = new ProjectileSimulator();
      C_57778754 thePlayer = mc.f_28396371;
      C_88708284 currentEquippedItem = mc.f_28396371.m_01577449();
      float lastReportedPitch = mc.f_28396371.f_61765645;
      projectileSimulator.initFromShooterAngles(thePlayer, currentEquippedItem, mc.f_28396371.f_65100635, lastReportedPitch);
      return projectileSimulator.simulateThrowableHitTick(200, entity, this.predictedTargetBox) != Integer.MAX_VALUE;
   }

   @Override
   public void onPostSilentSlot() {
      if (mc.isNotInGui() && this.target != null && this.combat.getValue() && ClientManagers.rotationController.isOwnedBy(this)) {
         int n = this.findProjectileHotbarSlot();
         if (n >= 0) {
            SilentSlotManager.requestSlot(this, -1, n, this.silentSlotSwitching.getValue());
         }
      }
   }

   @Override
   public void onEarlyTick() {
      C_74425583 target2 = this.target;
      this.targetSelection.setCurrentTarget(target2);
      this.target = null;
      if (mc.isNotInGui() && this.findProjectileHotbarSlot() >= 0) {
         this.target = this.findTarget();
         if (this.target != null && RotationUtil.getEntityLookAngleToPlayer(this.target) > this.maxTargetLookFovDiff.getValue()) {
            this.target = null;
         }

         if (this.target != null && !EntityMovementPredictor.hasInvalidPositionHistory(this.target)) {
            if (!mc.f_58088711.f_49149367.m_70603120() && !this.combat.getValue()) {
               this.target = null;
               return;
            }

            if (mc.f_58088711.f_49149367.m_70603120() && !this.isHoldingProjectileForAssist()) {
               this.target = null;
               return;
            }

            Rotation rotation = this.calculateProjectileRotation(this.target, 3);
            if (rotation.yaw == 0.0F && rotation.pitch == 0.0F) {
               this.target = null;
               return;
            }

            if (!this.predict.getValue()
               && !this.isHoldingProjectileForAssist()
               && ClientManagers.moduleManager.killAura.isToggled()
               && ClientManagers.moduleManager.killAura.target != null
               && this.combat.getValue()) {
               return;
            }

            Rotation rotation2 = this.rotationEngine.rotateTowards(rotation, ClientManagers.rotationController.getPreviousRotation());
            ClientManagers.rotationController.requestRotation(rotation2, 0, this);
            return;
         }
      }
   }

   private boolean isHoldingProjectileForAssist() {
      if (this.assistAtRightClick.getValue() && mc.f_28396371.m_01577449() != null) {
         C_98888256 item = mc.f_28396371.m_01577449().m_23235460();
         return item instanceof C_87686542 || item instanceof C_54839583;
      } else {
         return false;
      }
   }

   private int findProjectileHotbarSlot() {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
      containerSlotQuery = containerSlotQuery.fromSlot(36);
      Predicate predicate = obj -> obj instanceof C_87686542 || obj instanceof C_54839583;
      OptionalInt optionalInt = containerSlotQuery.filterItem(predicate).findFirstSlotIndex();
      return optionalInt.isPresent() ? optionalInt.getAsInt() - 36 : -1;
   }

   private Rotation calculateProjectileRotation(C_74425583 entity, int n) {
      C_88708284 stack = this.isHoldingProjectileForAssist()
         ? mc.f_28396371.m_01577449()
         : (this.findProjectileHotbarSlot() < 0 ? null : mc.f_28396371.f_67740326.m_89372629(this.findProjectileHotbarSlot() + 36).m_96527510());
      if (stack == null) {
         return new Rotation(0.0F, 0.0F);
      } else {
         this.predictedFlightTicks = 1;
         double d = entity.f_89295741 / 2.0F;
         float f = 0.0F;
         float f2 = 0.0F;
         ArrayList list = new ArrayList();
         int n2 = mc.f_28396371.f_41909716 + 1;
         int ticksExisted = mc.f_28396371.f_41909716;
         int ticksExisted2 = mc.f_28396371.f_41909716;
         ArrayList list2 = TrajectoryPredictionUtil.predictPlayerPositions(mc.f_28396371, ticksExisted2, ticksExisted, 0, n2);
         C_94584382 clampedPosition = TrajectoryPredictionUtil.getClampedPosition(list2, 0);

         for (int i = 0; i < n; i++) {
            ArrayList list3;
            if (this.predictedFlightTicks <= list.size() && this.predictedFlightTicks > 0) {
               list3 = list;
            } else {
               int n3 = mc.f_28396371.f_41909716 + this.predictedFlightTicks;
               int ticksExisted3 = mc.f_28396371.f_41909716;
               list3 = list = TrajectoryPredictionUtil.predictTargetPositions(mc.f_28396371, entity, ticksExisted3, n3, true);
            }

            C_94584382 clampedPosition2 = TrajectoryPredictionUtil.getClampedPosition(list3, this.predictedFlightTicks);
            double xCoord = clampedPosition2.f_96140729;
            double yCoord = clampedPosition2.f_95060918;
            double zCoord = clampedPosition2.f_88390642;
            double d2 = xCoord - clampedPosition.f_96140729;
            double d3 = yCoord + this.target.m_75246573() - (clampedPosition.f_95060918 + mc.f_28396371.m_75246573());
            double d4 = zCoord - clampedPosition.f_88390642;
            float f3 = (float)Math.toDegrees(Math.atan2(d4, d2)) - 90.0F;
            float f4 = (float)(-(C_45510667.m_25598974(d3, C_45510667.m_14578936(d2 * d2 + d4 * d4)) * 180.0 / Math.PI));
            float f5 = RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().yaw, f3, 180.0F);
            if (!this.predict.getValue() && !this.isHoldingProjectileForAssist() && this.combat.getValue()) {
               float f6 = 2.0F;
               float f7 = -2.0F;
               float f8 = f5 + DefaultRandomGenerator.instance.nextFloat(f7, f6);
               float f9 = 2.0F;
               float f10 = -2.0F;
               return new Rotation(
                  f8,
                  RotationUtil.updateAngle(
                     ClientManagers.rotationController.getPreviousRotation().pitch, f4 + DefaultRandomGenerator.instance.nextFloat(f10, f9), 180.0F
                  )
               );
            }

            for (float j = 0.0F; j < 60.0F; j += 0.2F) {
               boolean flag2 = false;

               for (int k = -1; k < 2; k += 2) {
                  float f11 = f4 + j * k;
                  ProjectileSimulator projectileSimulator = new ProjectileSimulator();
                  double zCoord2 = clampedPosition.f_88390642;
                  double yCoord2 = clampedPosition.f_95060918;
                  double xCoord2 = clampedPosition.f_96140729;
                  projectileSimulator.initWithAngles(mc.f_28396371, stack, xCoord2, yCoord2, zCoord2, f5, f11);
                  int n5 = projectileSimulator.simulateThrowableHitTick(
                     100, entity, new C_82690114(xCoord - d, yCoord + 0.2, zCoord - d, xCoord + d, yCoord + entity.f_80245663, zCoord + d)
                  );
                  if (n5 != Integer.MAX_VALUE) {
                     this.predictedFlightTicks = n5;
                     flag2 = true;
                     f = f5;
                     f2 = f11;
                     this.predictedTargetBox = new C_82690114(xCoord - d, yCoord, zCoord - d, xCoord + d, yCoord + entity.f_80245663, zCoord + d);
                     this.lastPredictionTick = mc.f_28396371.f_41909716;
                     break;
                  }
               }

               if (flag2) {
                  break;
               }
            }
         }

         return new Rotation(f, f2);
      }
   }

   private C_74425583 findTarget() {
      if (this.lookDownDisable.shouldDisable()) {
         return null;
      } else if (this.combat.getValue() && ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null) {
         return mc.f_28396371.getDistanceToEntityBox(ClientManagers.moduleManager.killAura.target) < 3.3 ? null : ClientManagers.moduleManager.killAura.target;
      } else {
         if (mc.f_58088711.f_49149367.m_70603120()) {
            EntityTargetSelector entityTargetSelector = EntityTargetSelector.of(mc.f_26407825.f_97717459);
            entityTargetSelector = entityTargetSelector.withTargetFilter(this.targetSelection.getTargetFilter()).filterFocus();
            Optional optional = entityTargetSelector.sortBy(
                  this.targetSelection.createTargetComparatorKey(ClientManagers.rotationController.getPreviousRotation(), -1.0)
               )
               .findBest();
            if (optional.isPresent()) {
               return (C_74425583)optional.get();
            }
         }

         if (this.combat.getValue()
            && (ClientManagers.moduleManager.killAura.isToggled() && !this.onlyKillAuraTarget.getValue() || !this.onlyAtKillAura.getValue())) {
            EntityTargetSelector entityTargetSelector2 = EntityTargetSelector.of(mc.f_26407825.f_97717459);
            entityTargetSelector2 = entityTargetSelector2.withTargetFilter(this.targetSelection.getTargetFilter()).filterFocus();
            entityTargetSelector2 = entityTargetSelector2.maxDistance(this.aimRange.getValue());
            Optional optional2 = entityTargetSelector2.sortBy(
                  this.targetSelection.createTargetComparatorKey(ClientManagers.rotationController.getPreviousRotation(), -1.0)
               )
               .findBest();
            C_74425583 entity = optional2.isPresent() && optional2.get() instanceof C_74425583 ? (C_74425583)optional2.get() : null;
            if (entity != null && mc.f_28396371.getDistanceToEntityBox(entity) < 3.2) {
               entity = null;
            }

            return entity;
         } else {
            return null;
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (ClientManagers.rotationController.isOwnedBy(this)) {
         event.setMoveFixMode(MoveFixMode.DEFAULT);
      }
   }

   private boolean isAimRangeVisible() {
      return this.combat.getValue() && !this.onlyKillAuraTarget.getValue();
   }

   private boolean isOnlyKillAuraTargetVisible() {
      return this.combat.getValue() && this.onlyAtKillAura.getValue();
   }
}
