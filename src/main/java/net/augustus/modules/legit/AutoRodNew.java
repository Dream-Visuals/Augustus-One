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
import net.minecraft.unmapped.C_15146037;
import net.minecraft.unmapped.C_16776552;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_71021207;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_87525310;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_90405103;
import net.minecraft.unmapped.C_92086655;
import net.minecraft.unmapped.C_94584382;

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
   private C_74425583 target;
   private C_94584382 predictedTargetPos;
   private int predictedFlightTicks;
   private boolean rodCast;
   private boolean pendingRightClickReel;
   private boolean needsFallbackSlotUpdate;
   private boolean hookHitTarget;
   private int fallbackHotbarSlot;
   private final RotationEngine rotationEngine;
   private C_82690114 predictedTargetBox;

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
      if (!mc.f_58088711.f_16700522.m_70603120()) {
         this.timeHelper.reset();
      }

      C_74425583 target2 = this.target;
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

            int n = mc.f_28396371.f_41909716 + this.predictedFlightTicks;
            int ticksExisted = mc.f_28396371.f_41909716;
            C_74425583 target4 = this.target;
            C_94584382 clampedPosition = TrajectoryPredictionUtil.getClampedPosition(
               TrajectoryPredictionUtil.predictTargetPositions(mc.f_28396371, target4, ticksExisted, n, true), 99999
            );
            if (this.combat.getValue() && this.onlyRodIfNotInReach.getValue() && !this.isTargetOutOfReachDuringFlight()) {
               return;
            }

            double d2 = this.target.f_89295741 / 2.0F + 0.1F;
            C_82690114 box = new C_82690114(
               clampedPosition.f_96140729 - d2,
               clampedPosition.f_95060918,
               clampedPosition.f_88390642 - d2,
               clampedPosition.f_96140729 + d2,
               clampedPosition.f_95060918 + this.target.f_80245663 / 2.0F,
               clampedPosition.f_88390642 + d2
            );
            this.predictedTargetPos = clampedPosition;
            int n4 = mc.f_28396371.f_41909716 + 1;
            int ticksExisted2 = mc.f_28396371.f_41909716;
            int ticksExisted3 = mc.f_28396371.f_41909716;
            C_94584382 vec = (C_94584382)TrajectoryPredictionUtil.predictPlayerPositions(mc.f_28396371, ticksExisted3, ticksExisted2, 0, n4).get(0);
            double d3 = clampedPosition.f_96140729 - vec.f_96140729;
            double d4 = clampedPosition.f_95060918 + this.target.f_80245663 / 1.7 - (vec.f_95060918 + mc.f_28396371.m_75246573());
            double d5 = clampedPosition.f_88390642 - vec.f_88390642;
            float f = (float)Math.toDegrees(Math.atan2(d5, d3)) - 90.0F;
            double d6 = C_45510667.m_14578936(d3 * d3 + d5 * d5);
            double distanceToEntity = mc.f_28396371.m_22973163(this.target);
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
         C_71021207 entityFishHook = this.findOwnFishHook();
         if (entityFishHook == null
            && !this.rodCast
            && this.target.f_51635995 < this.predictedFlightTicks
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
      int n = mc.f_28396371.f_41909716 + this.predictedFlightTicks;
      int ticksExisted = mc.f_28396371.f_41909716;
      int ticksExisted2 = mc.f_28396371.f_41909716;
      ArrayList list = TrajectoryPredictionUtil.predictPlayerPositions(mc.f_28396371, ticksExisted2, ticksExisted, 0, n);
      int n2 = mc.f_28396371.f_41909716 + this.predictedFlightTicks;
      int ticksExisted3 = mc.f_28396371.f_41909716;
      C_74425583 target2 = this.target;
      ArrayList list2 = TrajectoryPredictionUtil.predictTargetPositions(mc.f_28396371, target2, ticksExisted3, n2);
      int n3 = Math.max(list.size(), list2.size());
      double eyeHeight = mc.f_28396371.m_75246573();

      for (int i = 0; i < n3; i++) {
         C_94584382 vec = TrajectoryPredictionUtil.getClampedPosition(list, i).m_88858529(0.0, eyeHeight, 0.0);
         C_94584382 clampedPosition = TrajectoryPredictionUtil.getClampedPosition(list2, i);
         if (RotationUtil.clampPointToBox(vec, EntityBoundsUtil.getEntityBoundingBoxAt(this.target, clampedPosition, true)).m_74339345(vec) <= 3.0) {
            return false;
         }
      }

      return true;
   }

   private boolean willCurrentRotationHitTarget() {
      ProjectileSimulator projectileSimulator = new ProjectileSimulator();
      C_57778754 thePlayer = mc.f_28396371;
      C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(this.findRodHotbarSlot() + 36).m_96527510();
      float lastReportedPitch = mc.f_28396371.f_61765645;
      projectileSimulator.initFromShooterAngles(thePlayer, stack, mc.f_28396371.f_65100635, lastReportedPitch);
      C_82690114 predictedTargetBox2 = this.predictedTargetBox;
      return projectileSimulator.willFishingHookHitTarget(100, this.target, predictedTargetBox2);
   }

   @Override
   public void onPostSilentSlot() {
      this.selectedHotbarSlot = this.findRodHotbarSlot();
      if (this.target != null) {
         C_71021207 entityFishHook = this.findOwnFishHook();
         if (entityFishHook != null) {
            C_32594356 pos = new C_32594356(entityFishHook.f_78826675, entityFishHook.f_31030949 + 0.5, entityFishHook.f_97691941);
            C_94584382 positionEyes = mc.f_28396371.m_53162711(1.0F);
            double distanceToEntityBox = mc.f_28396371.getDistanceToEntityBox(this.target);
            double distanceToEntityBox2 = mc.f_28396371.getDistanceToEntityBox(entityFishHook);
            C_94584382 vec = new C_94584382(entityFishHook.f_16319839 / 32.0F, entityFishHook.f_59722398 / 32.0F, entityFishHook.f_79826809 / 32.0F);
            if (distanceToEntityBox2 > distanceToEntityBox
               || positionEyes.m_74339345(vec) > this.maxRodRange.getValue()
               || entityFishHook.f_47825615
               || entityFishHook.f_57125520
               || this.target.f_51635995 == 10
               || entityFishHook.f_42219270
               || mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956().m_80741346()) {
               if (this.target.f_51635995 == 10) {
                  this.hookHitTarget = true;
               }

               if (EntityBoundsUtil.getEntityBoundingBoxAt(entityFishHook, vec, true)
                  .m_39770760(
                     EntityBoundsUtil.getEntityBoundingBoxAt(
                        this.target, new C_94584382(this.target.f_16319839 / 32.0F, this.target.f_59722398 / 32.0F, this.target.f_79826809 / 32.0F), true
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
         if (mc.f_17639899.f_08673889 != this.findRodHotbarSlot()) {
            this.rodCast = false;
         }
      } else {
         this.rodCast = false;
      }

      if (mc.f_28396371.f_29439708.f_13682807 != this.findRodHotbarSlot() && !this.combat.getValue()) {
         if (this.hasActiveFishHook()) {
            this.selectedHotbarSlot = this.getFallbackHotbarSlot();
            this.rodCast = false;
         }
      } else if (this.combat.getValue() && this.selectedHotbarSlot != this.findRodHotbarSlot() && this.hasActiveFishHook()) {
         this.selectedHotbarSlot = this.getFallbackHotbarSlot();
         this.rodCast = false;
      }

      this.ticksSinceCast++;
      if (this.target != null && !mc.f_28396371.m_14571956()) {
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
         float f2 = (float)((float)this.predictedTargetPos.f_96140729 - mc.m_64046137().getRenderPosX());
         float f3 = (float)((float)this.predictedTargetPos.f_95060918 - mc.m_64046137().getRenderPosY());
         float f4 = (float)((float)this.predictedTargetPos.f_88390642 - mc.m_64046137().getRenderPosZ());
         float f5 = this.target.f_89295741 / 2.0F;
         BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
         BlurShadowManager.submitRenderTask(false, shaderRenderPass -> {
            RenderUtil.setGlColor(this.blurShadowSettings.resolvePassColor(shaderRenderPass, this.espColor.getColorInt(0)));
            RenderUtil.drawFilledBox(f2 - f5, f3, f4 - f5, f2 + f5, f3 + this.target.f_80245663, f4 + f5);
         });
      }

      RenderUtil.end3DRender();
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.target = null;
      this.targetSelectionSettings.setCurrentTarget((C_42232651)null);
   }

   private int estimateImpactTicks(C_74425583 entity, int n) {
      ArrayList list = new ArrayList();
      int n2 = 1;
      boolean flag = false;
      double d = entity.f_89295741 / 2.0F + 0.1F;
      C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(this.findRodHotbarSlot() + 36).m_96527510();
      int n3 = mc.f_28396371.f_41909716 + 1;
      int ticksExisted = mc.f_28396371.f_41909716;
      int ticksExisted2 = mc.f_28396371.f_41909716;
      C_94584382 clampedPosition = TrajectoryPredictionUtil.getClampedPosition(
         TrajectoryPredictionUtil.predictPlayerPositions(mc.f_28396371, ticksExisted2, ticksExisted, 0, n3), 999
      );

      for (int i = 0; i < n; i++) {
         ArrayList list3;
         if (n2 <= list.size() && n2 > 0) {
            list3 = list;
         } else {
            int n4 = mc.f_28396371.f_41909716 + n2;
            int ticksExisted3 = mc.f_28396371.f_41909716;
            list3 = list = TrajectoryPredictionUtil.predictTargetPositions(mc.f_28396371, entity, ticksExisted3, n4, true);
         }

         C_94584382 clampedPosition2 = TrajectoryPredictionUtil.getClampedPosition(list3, 9999);
         double xCoord = clampedPosition2.f_96140729;
         double yCoord = clampedPosition2.f_95060918;
         double zCoord = clampedPosition2.f_88390642;
         double d2 = xCoord - clampedPosition.f_96140729;
         double d3 = yCoord + this.target.m_75246573() - (clampedPosition.f_95060918 + mc.f_28396371.m_75246573());
         double d4 = zCoord - clampedPosition.f_88390642;
         float f = (float)Math.toDegrees(Math.atan2(d4, d2)) - 90.0F;
         float f2 = (float)(-(C_45510667.m_25598974(d3, C_45510667.m_14578936(d2 * d2 + d4 * d4)) * 180.0 / Math.PI));
         float f3 = RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().yaw, f, 180.0F);
         C_82690114 box = new C_82690114(xCoord - d, yCoord + 0.2, zCoord - d, xCoord + d, yCoord + entity.f_80245663, zCoord + d);

         for (float j = 0.0F; j < 20.0F; j += 0.2F) {
            boolean flag3 = false;

            for (int k = -1; k < 2; k += 2) {
               float f4 = f2 + j * k;
               ProjectileSimulator projectileSimulator = new ProjectileSimulator();
               projectileSimulator.initFromShooterAngles(mc.f_28396371, stack, f3, f4);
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
            mc.f_28396371.m_01577449() == null
               || !(mc.f_28396371.m_01577449().m_23235460() instanceof C_16776552)
                  && !(mc.f_28396371.m_01577449().m_23235460() instanceof C_64104387)
                  && !(mc.f_28396371.m_01577449().m_23235460() instanceof C_92086655)
                  && !(mc.f_28396371.m_01577449().m_23235460() instanceof C_15146037)
               || !mc.f_58088711.f_49149367.m_70603120()
         )
         && mc.isNotInGui()
         && (mc.f_28396371.m_01577449() != null && mc.f_28396371.m_01577449().m_23235460() instanceof C_90405103 || this.combat.getValue())
         && this.selectedHotbarSlot != -1
         && this.findRodHotbarSlot() != -1
         && !mc.f_58088711.f_49149367.m_70603120()
         && (this.timeHelper.reached(100L) || !this.click.getValue())
         && (
            !this.onlyWhileKillAuraHasTarget.getValue()
               || ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
         )) {
         C_88708284 heldItemStack = SilentSlotManager.heldItemStack;
         if (this.weaponWhitelist.isItemAllowed(heldItemStack) && !this.lookDownDisableSettings.shouldDisable()) {
            return true;
         }
      }

      return false;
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

   public int findRodHotbarSlot() {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
      containerSlotQuery = containerSlotQuery.fromSlot(36);
      OptionalInt optionalInt = containerSlotQuery.filterItem(obj -> obj instanceof C_90405103).findFirstSlotIndex();
      return optionalInt.isPresent() ? optionalInt.getAsInt() - 36 : -1;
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

   public C_74425583 getTarget() {
      return this.target;
   }

   private C_74425583 findTarget() {
      EntityTargetSelector entityTargetSelector = EntityTargetSelector.of(mc.f_26407825.f_97717459);
      entityTargetSelector = entityTargetSelector.withTargetFilter(this.targetSelectionSettings.getTargetFilter());
      entityTargetSelector = entityTargetSelector.throughWalls(false);
      entityTargetSelector = entityTargetSelector.maxDistance(this.maxRodRange.getValue());
      entityTargetSelector = entityTargetSelector.withinFov(this.fovYaw.getValue(), this.fovPitch.getValue()).filterFocus();
      entityTargetSelector = entityTargetSelector.filter(obj -> this.isValidTargetState((C_42232651)obj));
      Optional optional = entityTargetSelector.sortBy(
            this.targetSelectionSettings.createTargetComparatorKey(ClientManagers.rotationController.getPreviousRotation(), -1.0)
         )
         .findBest();
      C_74425583 entity = optional.isPresent() && optional.get() instanceof C_74425583 ? (C_74425583)optional.get() : null;
      if (this.combat.getValue() && entity != null && mc.f_28396371.getDistanceToEntityBox(entity) < 3.2) {
         entity = null;
      }

      return entity;
   }

   private boolean isValidTargetState(C_42232651 entity) {
      return !entity.m_96360515() || !this.ignoreEatingTargets.getValue();
   }
}
