package net.augustus.modules.world;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventSafeWalk;
import net.augustus.events.MoveInputStage;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.SafeWalkListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.world.scaffold.BlockPlacementData;
import net.augustus.modules.world.scaffold.ScaffoldRaycastResult;
import net.augustus.modules.world.scaffold.ScaffoldSimStep;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.utils.ActionRateAccumulator;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.rotation.RayCastUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public class FailedScaffold extends Module implements TickListener, MoveInputListener, ClickListener, SafeWalkListener {
   public final SettingGroup rotations = new SettingGroup(this, "Rotations");
   public final RangeSetting yawSpeed = new RangeSetting(this, "YawSpeed", 30.0, 50.0, 0.0, 180.0, 0, this.rotations);
   public final RangeSetting pitchSpeed = new RangeSetting(this, "PitchSpeed", 30.0, 50.0, 0.0, 180.0, 0, this.rotations);
   public final BooleanValue strafe = new BooleanValue(this, "Strafe", false, this.rotations);
   public final DoubleValue predictTicks = new DoubleValue(this, "PredictTicks", 0.0, 0.0, 2.0, 0, this.rotations);
   public final SettingGroup movement = new SettingGroup(this, "Movement");
   public final SettingGroup sneaking = new SettingGroup(this, "Sneaking", this.movement);
   public final BooleanValue sneak = new BooleanValue(this, "Sneak", false, this.sneaking);
   public final BooleanValue removeSneakStop;
   public final BooleanValue oneStackForward;
   public final RangeSetting minOffGroundSneakTickForward;
   public final RangeSetting maxOffGroundSneakTickForward;
   public final BooleanValue oneStackDiagonal;
   public final RangeSetting minOffGroundSneakTickDiagonal;
   public final RangeSetting maxOffGroundSneakTickDiagonal;
   public final RangeSetting sneakTicks;
   public final RangeSetting startSneakDistToBlock;
   public final RangeSetting sneakBlocksForward;
   public final RangeSetting sneakBlocksDiagonal;
   public final DoubleValue sneakSlowDown;
   public final BooleanValue sameY;
   public final BooleanValue autoJump;
   public final BooleanValue tellyBridge;
   private final RotationUtil rotationUtil;
   private final TimeHelper timeHelper;
   private int predictTicksCount;
   private BlockPos targetBlockPos;
   private EventMoveInput lastMoveInput;
   private ArrayList plannedSimSteps;
   private float strafeYawOffset;
   private int offGroundTicks;
   private int sneakTickCounter;
   private int remainingPlannedTicks;
   private boolean executingPlan;
   private float lastForwardInput;
   private final ActionRateAccumulator cpsAccumulator;
   private final ActionRateAccumulator dcpsAccumulator;

   public FailedScaffold() {
      super("FailedScaffold", "NeuGerüst", new Color(182, 194, 207), Categorys.WORLD);
      BooleanValue booleanValue = new BooleanValue(this, "RemoveSneakStop", false, this.sneaking);
      BooleanValue sneak2 = this.sneak;
      BooleanValue booleanValue2 = sneak2;
      this.removeSneakStop = (BooleanValue)booleanValue.withVisibility(() -> booleanValue2.getValue());
      BooleanValue booleanValue3 = new BooleanValue(this, "OneStackForward", false, this.sneaking);
      sneak2 = this.sneak;
      BooleanValue booleanValue4 = sneak2;
      this.oneStackForward = (BooleanValue)booleanValue3.withVisibility(() -> booleanValue4.getValue());
      this.minOffGroundSneakTickForward = new RangeSetting(this, "MinOffGroundSneakTickForward", 1.0, 2.0, 0.0, 12.0, 0, this.sneaking)
         .visibleWhen(() -> this.isMinOffGroundSneakForwardVisible());
      this.maxOffGroundSneakTickForward = new RangeSetting(this, "MaxOffGroundSneakTickForward", 10.0, 11.0, 0.0, 12.0, 0, this.sneaking)
         .visibleWhen(() -> this.isMaxOffGroundSneakForwardVisible());
      BooleanValue booleanValue5 = new BooleanValue(this, "OneStackDiagonal", false, this.sneaking);
      sneak2 = this.sneak;
      BooleanValue booleanValue6 = sneak2;
      this.oneStackDiagonal = (BooleanValue)booleanValue5.withVisibility(() -> booleanValue6.getValue());
      RangeSetting rangeSetting3 = new RangeSetting(this, "MinOffGroundSneakTickDiagonal", 1.0, 2.0, 0.0, 12.0, 0, this.sneaking);
      SettingVisibilityCondition condition6 = () -> this.sneak.getValue() && this.oneStackDiagonal.getValue();
      this.minOffGroundSneakTickDiagonal = rangeSetting3.visibleWhen(condition6);
      RangeSetting rangeSetting4 = new RangeSetting(this, "MaxOffGroundSneakTickDiagonal", 10.0, 11.0, 0.0, 12.0, 0, this.sneaking);
      SettingVisibilityCondition condition7 = () -> this.sneak.getValue() && this.oneStackDiagonal.getValue();
      this.maxOffGroundSneakTickDiagonal = rangeSetting4.visibleWhen(condition7);
      RangeSetting rangeSetting5 = new RangeSetting(this, "SneakTicks", 1.0, 2.0, 0.0, 10.0, 0, this.sneaking);
      sneak2 = this.sneak;
      BooleanValue booleanValue7 = sneak2;
      this.sneakTicks = rangeSetting5.visibleWhen(() -> booleanValue7.getValue());
      RangeSetting rangeSetting6 = new RangeSetting(this, "StartSneakDistToBlock", 0.05, 0.2, -0.2, 0.5, 2, this.sneaking);
      sneak2 = this.sneak;
      BooleanValue booleanValue8 = sneak2;
      this.startSneakDistToBlock = rangeSetting6.visibleWhen(() -> booleanValue8.getValue());
      RangeSetting rangeSetting7 = new RangeSetting(this, "SneakBlocksForward", 1.0, 2.0, 0.0, 15.0, 0, this.sneaking);
      sneak2 = this.sneak;
      BooleanValue booleanValue9 = sneak2;
      this.sneakBlocksForward = rangeSetting7.visibleWhen(() -> booleanValue9.getValue());
      RangeSetting rangeSetting8 = new RangeSetting(this, "SneakBlocksDiagonal", 1.0, 2.0, 0.0, 15.0, 0, this.sneaking);
      sneak2 = this.sneak;
      BooleanValue booleanValue10 = sneak2;
      this.sneakBlocksDiagonal = rangeSetting8.visibleWhen(() -> booleanValue10.getValue());
      DoubleValue sneakSlowDownSetting = new DoubleValue(this, "SneakSlowDown", 0.3, 0.3, 1.0, 2, this.sneaking);
      sneak2 = this.sneak;
      BooleanValue booleanValue11 = sneak2;
      this.sneakSlowDown = sneakSlowDownSetting.visibleWhen(() -> booleanValue11.getValue());
      this.sameY = new BooleanValue(this, "SameY", false);
      BooleanValue booleanValue12 = new BooleanValue(this, "AutoJump", false);
      sneak2 = this.sameY;
      BooleanValue booleanValue13 = sneak2;
      this.autoJump = (BooleanValue)booleanValue12.withVisibility(() -> booleanValue13.getValue());
      BooleanValue booleanValue14 = new BooleanValue(this, "TellyBridge", false);
      sneak2 = this.sameY;
      BooleanValue booleanValue15 = sneak2;
      this.tellyBridge = (BooleanValue)booleanValue14.withVisibility(() -> booleanValue15.getValue());
      this.rotationUtil = new RotationUtil();
      this.timeHelper = new TimeHelper();
      this.predictTicksCount = 1;
      this.targetBlockPos = null;
      this.lastMoveInput = null;
      this.plannedSimSteps = new ArrayList();
      this.strafeYawOffset = 45.0F;
      this.offGroundTicks = 0;
      this.sneakTickCounter = 0;
      this.remainingPlannedTicks = 0;
      this.executingPlan = false;
      this.lastForwardInput = 0.0F;
      this.cpsAccumulator = new ActionRateAccumulator(20, 0.0);
      this.dcpsAccumulator = new ActionRateAccumulator(20, 0.0);
   }

   @Override
   public void onEnable() {
      this.timeHelper.reset();
      this.plannedSimSteps.clear();
      this.predictTicksCount = 0;
   }

   @Override
   public void onDisable() {
      this.lastMoveInput = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(33);
   }

   @Override
   public void onEarlyTick() {
      if (!this.plannedSimSteps.isEmpty()) {
         this.plannedSimSteps.remove(0);
      }

      this.offGroundTicks = mc.player.onGround ? 0 : this.offGroundTicks + 1;
      if (this.lastMoveInput != null) {
         BlockPlacementData blockPlacementData = this.findTargetBlockData();
         this.targetBlockPos = blockPlacementData == null ? null : blockPlacementData.getBlockPos();
         float f = this.computeDefaultPitch();
         boolean flag = !this.executingPlan;
         System.out.println(mc.player.x + " " + mc.player.z);
         if (flag) {
            this.predictTicksCount = (int)this.predictTicks.getValue();
            double[] doubles = PlayerUtil.capturePlayerState();
            ArrayList list = new ArrayList();
            ScaffoldSimStep scaffoldSimStep2 = this.advanceSimStep(this.createInitialSimStep());
            list.add(scaffoldSimStep2);
            double[] doubles2 = new double[]{mc.player.x, mc.player.y, mc.player.z};

            for (int i = 0; i < this.predictTicksCount; i++) {
               LocalClientPlayerEntity thePlayer = mc.player;
               double posX = mc.player.x;
               double posY = mc.player.y;
               double posZ = mc.player.z;
               EventMoveInput moveInput = scaffoldSimStep2.getMoveInput();
               doubles2 = PlayerUtil.predictPlayerPosition(0, thePlayer, posX, posY, posZ, scaffoldSimStep2.getYaw(), moveInput);
               System.out
                  .println("Last: " + doubles2[0] + " " + doubles2[2] + "  " + scaffoldSimStep2.getYaw() + " " + scaffoldSimStep2.getMoveInput().isSneak());
               PlayerUtil.restorePlayerState(doubles2);
               if (i < this.predictTicksCount - 1) {
                  scaffoldSimStep2 = this.advanceSimStep((ScaffoldSimStep)list.get(list.size() - 1));
                  list.add(scaffoldSimStep2);
               }
            }

            PlayerUtil.restorePlayerState(doubles);
            float yaw2 = scaffoldSimStep2.getYaw();
            Vec3d vec = new Vec3d(doubles2[0], doubles2[1], doubles2[2]);
            System.out.println(vec.x + "           " + vec.z);
            ArrayList list2 = new ArrayList();
            float f2 = 0.0F;

            for (float j = 15.0F; j < 85.0F; j += 0.05F) {
               float f3 = RotationUtil.applyPitchGcd(j, ClientManagers.rotationController.getPreviousRotation().pitch);
               if (f3 != f2) {
                  HitResult hit = RayCastUtil.rayCastFromPosition(1.0F, vec, yaw2, f3);
                  if (hit.type == Type.BLOCK
                     && BlockUtil.isSolidBlock(hit.getPos())
                     && hit.face != Direction.DOWN
                     && hit.face != Direction.UP
                     && hit.getPos().getY() < mc.player.y) {
                     list2.add(new ScaffoldRaycastResult(hit, f3));
                  }
               }

               f2 = f3;
            }

            if (!list2.isEmpty()) {
               ScaffoldSimStep scaffoldSimStep4 = (ScaffoldSimStep)list.get(0);
               ScaffoldRaycastResult scaffoldRaycastResult = this.selectBestRaycastResult(list2, scaffoldSimStep4.getYaw(), vec);
               ClientManagers.rotationController.requestRotation(new float[]{scaffoldSimStep4.getYaw(), scaffoldRaycastResult.pitch}, -1, this);
               this.plannedSimSteps = list;
               this.remainingPlannedTicks = this.predictTicksCount;
               this.executingPlan = true;
               this.applySimStepState(scaffoldSimStep2);
               return;
            }
         }

         this.executingPlan = this.remainingPlannedTicks > 0;
         this.remainingPlannedTicks--;
         if (this.plannedSimSteps.isEmpty()) {
            ScaffoldSimStep scaffoldSimStep6 = this.advanceSimStep(this.createInitialSimStep());
            this.plannedSimSteps.add(scaffoldSimStep6);
            this.applySimStepState(scaffoldSimStep6);
            ClientManagers.rotationController.requestRotation(new Rotation(scaffoldSimStep6.getYaw(), f), -1, this);
         } else {
            ClientManagers.rotationController.requestRotation(new Rotation(((ScaffoldSimStep)this.plannedSimSteps.get(0)).getYaw(), f), -1, this);
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (!this.plannedSimSteps.isEmpty()) {
         event.copyFrom(((ScaffoldSimStep)this.plannedSimSteps.get(0)).getMoveInput());
      }

      this.lastMoveInput = new EventMoveInput(event);
   }

   @Override
   public void onClick(EventClick event) {
      int n2 = this.cpsAccumulator.accumulate(DefaultRandomGenerator.instance.nextInt(11, 15));
      if (n2 > 0) {
         ActionRateAccumulator dcpsAccumulator2 = this.dcpsAccumulator;
         int n3 = DefaultRandomGenerator.instance.nextInt(4, 8);
         n2 += dcpsAccumulator2.accumulate(n3);
      }

      if (n2 < 1 && mc.crosshairTarget != null) {
         ItemStack currentEquippedItem = mc.player.getItemInHand();
         BlockPos blockPos = mc.crosshairTarget.getPos();
         Vec3d hitVec = mc.crosshairTarget.facePos;
         if (PlayerUtil.canPlaceBlockAt(currentEquippedItem, blockPos, mc.crosshairTarget.face, hitVec)) {
            n2 = 1;
         }
      }

      event.addRightClicks(n2);
      event.setIgnoreVanillaClicks(true);
      event.setLeftMouseDown(false);
   }

   @Override
   public void onPreSafeWalk(EventSafeWalk event) {
      if (this.sneak.getValue() && this.removeSneakStop.getValue()) {
         event.setDisableSneakSafeWalk(true);
      }
   }

   private ScaffoldSimStep createInitialSimStep() {
      float f = 0.0F;
      float f2 = 0.0F;
      if (mc.options.forwardKey.isPressed()) {
         f++;
      }

      if (mc.options.backKey.isPressed()) {
         f--;
      }

      if (mc.options.leftKey.isPressed()) {
         f2++;
      }

      if (mc.options.rightKey.isPressed()) {
         f2--;
      }

      boolean isKeyDown = mc.options.sneakKey.isPressed();
      boolean isKeyDown2 = mc.options.jumpKey.isPressed();
      float f3 = MathHelper.wrapDegrees(Augustus.getInstance().getYawPitchHelper().realYaw - ClientManagers.rotationController.getPreviousRotation().yaw);
      float f4 = 0.0F;
      float f5 = 0.0F;
      if (f3 >= 22.5 && f3 < 67.5) {
         f5 += f2;
         f4 += f;
         f5 -= f;
         f4 += f2;
      } else if (f3 >= 67.5 && f3 < 112.5) {
         f5 -= f;
         f4 += f2;
      } else if (f3 >= 112.5 && f3 < 157.5) {
         f5 -= f2;
         f4 -= f;
         f5 -= f;
         f4 += f2;
      } else if (f3 >= 157.5 || f3 <= -157.5) {
         f5 -= f2;
         f4 -= f;
      } else if (f3 > -157.5 && f3 <= -112.5) {
         f5 -= f2;
         f4 -= f;
         f5 += f;
         f4 -= f2;
      } else if (f3 > -112.5 && f3 <= -67.5) {
         f5 += f;
         f4 -= f2;
      } else if (f3 > -67.5 && f3 <= -22.5) {
         f5 += f2;
         f4 += f;
         f5 += f;
         f4 -= f2;
      } else {
         f5 += f2;
         f4 += f;
      }

      if (isKeyDown) {
         f = (float)MathHelper.clamp(f4, -0.3, 0.3);
         f2 = (float)MathHelper.clamp(f5, -0.3, 0.3);
      } else {
         f = (float)MathHelper.clamp(f4, -1.0, 1.0);
         f2 = (float)MathHelper.clamp(f5, -1.0, 1.0);
      }

      this.lastForwardInput = f;
      return new ScaffoldSimStep(
         !this.executingPlan ? new EventMoveInput(f2, f, isKeyDown2, isKeyDown, MoveInputStage.PRE) : new EventMoveInput(this.lastMoveInput),
         ClientManagers.rotationController.getPreviousRotation().yaw,
         this.strafeYawOffset,
         this.targetBlockPos,
         this.offGroundTicks
      );
   }

   private void applySimStepState(ScaffoldSimStep scaffoldSimStep) {
      this.strafeYawOffset = scaffoldSimStep.getStrafeYawOffset();
   }

   private ScaffoldSimStep advanceSimStep(ScaffoldSimStep scaffoldSimStep) {
      BlockPlacementData blockPlacementData = this.findTargetBlockData();
      BlockPos pos = blockPlacementData == null ? null : blockPlacementData.getBlockPos();
      float backwardYaw = this.getBackwardYaw();
      boolean shouldStrafeYaw = this.shouldStrafeYaw(backwardYaw, pos);
      float strafeYawOffset2 = scaffoldSimStep.getStrafeYawOffset();
      if (shouldStrafeYaw) {
         strafeYawOffset2 = this.computeStrafeYawOffset(backwardYaw, strafeYawOffset2, pos);
         backwardYaw += strafeYawOffset2;
      }

      float f3 = this.rotationUtil
         .stepYawWithGcd(
            DefaultRandomGenerator.instance.nextFloat(this.yawSpeed.getMinValue(), this.yawSpeed.getMaxValue()), scaffoldSimStep.getYaw(), backwardYaw
         );
      scaffoldSimStep = this.updateSimStepMovement(scaffoldSimStep);
      return new ScaffoldSimStep(scaffoldSimStep.getMoveInput(), f3, strafeYawOffset2, pos, scaffoldSimStep.getOffGroundTicks());
   }

   private ScaffoldSimStep updateSimStepMovement(ScaffoldSimStep scaffoldSimStep) {
      EventMoveInput moveInput = scaffoldSimStep.getMoveInput();
      if (this.sneak.getValue()) {
         moveInput.setSneakForwardMultiplier(this.sneakSlowDown.getValue());
         moveInput.setSneakStrafeMultiplier(this.sneakSlowDown.getValue());
      }

      scaffoldSimStep.setOffGroundTicks(mc.player.onGround ? 0 : scaffoldSimStep.getOffGroundTicks() + 1);
      scaffoldSimStep.setMoveInput(moveInput);
      return scaffoldSimStep;
   }

   private float computeDefaultPitch() {
      float pitch = ClientManagers.rotationController.getPreviousRotation().pitch;
      if (!this.timeHelper.reached(200L)) {
         RotationUtil rotationUtil2 = this.rotationUtil;
         float f = 24.0F;
         float f2 = 18.0F;
         float f3 = DefaultRandomGenerator.instance.nextFloat(f2, f);
         float f4 = 80.34F;
         pitch = rotationUtil2.updatePitchWithIntaveSin(f3, ClientManagers.rotationController.getPreviousRotation().pitch, f4);
      }

      return RotationUtil.applyPitchGcd(pitch, ClientManagers.rotationController.getPreviousRotation().pitch);
   }

   private ScaffoldRaycastResult selectBestRaycastResult(List list, float f, Vec3d vec) {
      list.sort(Comparator.comparingDouble(obj -> this.scoreRaycastCandidate(f, vec, (ScaffoldRaycastResult)obj)));
      return (ScaffoldRaycastResult)list.get(0);
   }

   private double getPitchDeltaScore(ScaffoldRaycastResult scaffoldRaycastResult) {
      return Math.abs(scaffoldRaycastResult.pitch - ClientManagers.rotationController.getPreviousRotation().pitch);
   }

   private double getHitCenterOffset(ScaffoldRaycastResult scaffoldRaycastResult, float f, Vec3d vec) {
      HitResult hit = RayCastUtil.rayCastFromPosition(1.0F, vec, f, scaffoldRaycastResult.pitch);
      if (hit != null && hit.getPos() != null && hit.facePos != null) {
         double d = hit.facePos.y % 1.0;
         return Math.abs(0.5 - d);
      } else {
         return 100.0;
      }
   }

   private float getBackwardYaw() {
      return Augustus.getInstance().getYawPitchHelper().realYaw - 180.0F;
   }

   private float getTellyYawOffset() {
      return this.autoJump.getValue()
            && this.sameY.getValue()
            && this.tellyBridge.getValue()
            && (!(mc.player.velocityY < 0.0) || mc.player.onGround || !MoveUtil.hasHorizontalMotion())
         ? -180.0F
         : 0.0F;
   }

   private BlockPlacementData findTargetBlockData() {
      if (Math.abs(mc.player.velocityZ) < 1.0E-6 && Math.abs(mc.player.velocityX) < 1.0E-6) {
         for (int i = 1; i < 4; i++) {
            BlockPos pos = new BlockPos(mc.player.x, mc.player.y - i, mc.player.z);
            if (BlockUtil.isSolidBlock(pos)) {
               return new BlockPlacementData(pos, Direction.UP, new Vec3d(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5));
            }
         }
      }

      float tellyYawOffset = this.getTellyYawOffset();
      Vec3d vectorForRotation = mc.player
         .getRotationVector(Augustus.getInstance().getYawPitchHelper().realPitch, Augustus.getInstance().getYawPitchHelper().realYaw - 180.0F + tellyYawOffset);
      double d = (mc.player.lastX - mc.player.x == 0.0 ? vectorForRotation.x : mc.player.lastX - mc.player.x) * 2.0;
      double d2 = (mc.player.lastZ - mc.player.z == 0.0 ? vectorForRotation.z : mc.player.lastZ - mc.player.z) * 2.0;
      ArrayList list = new ArrayList();
      ArrayList list2 = new ArrayList();
      float f = this.sameY.getValue() ? (float)(mc.player.y - mc.player.lastGroundY) : 0.0F;
      float f2 = this.sameY.getValue() ? 4.5F : 1.0F;

      for (float j = 0.5F + f; j < 3.0F + f; j++) {
         double d3 = mc.player.x + d;
         double d4 = mc.player.y - j;
         double d5 = mc.player.z + d2;
         double d6 = d3 - mc.player.x;
         double d7 = d5 - mc.player.z;
         float f3 = (float)(MathHelper.fastAtan2(d7, d6) * 180.0 / Math.PI - 90.0);
         float f4 = (float)(-(MathHelper.fastAtan2(0.0, MathHelper.sqrt(d6 * d6 + d7 * d7)) * 180.0 / Math.PI));
         float f5 = RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().yaw, f3, 180.0F);
         float f6 = RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().pitch, f4, 180.0F);
         Vec3d vectorForRotation2 = mc.player.getRotationVector(f6, f5);
         HitResult hit = mc.world
            .rayTraceBlocks(d3, d4, d5, d3 + vectorForRotation2.x * f2, d4 + vectorForRotation2.y * f2, d5 + vectorForRotation2.z * f2, false, false, true);
         if (hit != null
            && hit.type == Type.BLOCK
            && hit.getPos() != null
            && BlockUtil.isSolidBlock(hit.getPos())
            && !list2.contains(hit.getPos())
            && !BlockUtil.isWalkableBlock(hit.getPos().up())) {
            list.add(new BlockPlacementData(hit.getPos(), hit.face, hit.facePos));
            list2.add(hit.getPos());
         }
      }

      list.sort(
         Comparator.comparingDouble(
            obj -> mc.player
               .distanceTo(
                  ((BlockPlacementData)obj).getBlockPos().getX() + 0.5,
                  ((BlockPlacementData)obj).getBlockPos().getY() + 0.5,
                  ((BlockPlacementData)obj).getBlockPos().getZ() + 0.5
               )
         )
      );
      if (!list.isEmpty()) {
         return (BlockPlacementData)list.get(0);
      }

      for (float k = 0.5F + f; k < 4.0F + f; k++) {
         double d8 = mc.player.x + d;
         double d9 = mc.player.y - k;
         double d10 = mc.player.z + d2;
         double d11 = d8 - mc.player.x;
         double d12 = d10 - mc.player.z;
         float f7 = (float)(MathHelper.fastAtan2(d12, d11) * 180.0 / Math.PI - 90.0);
         float f8 = (float)(-(MathHelper.fastAtan2(0.0, MathHelper.sqrt(d11 * d11 + d12 * d12)) * 180.0 / Math.PI));
         float f9 = RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().yaw, f7, 180.0F);
         float f10 = RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().pitch, f8, 180.0F);

         for (float m = 0.0F; m <= 360.0F; m++) {
            Vec3d vectorForRotation3 = mc.player.getRotationVector(f10, f9 + m);
            HitResult hit2 = mc.world
               .rayTraceBlocks(
                  d8, d9, d10, d8 + vectorForRotation3.x * 4.5, d9 + vectorForRotation3.y * 4.5, d10 + vectorForRotation3.z * 4.5, false, false, true
               );
            if (hit2 != null
               && hit2.type == Type.BLOCK
               && hit2.getPos() != null
               && BlockUtil.isSolidBlock(hit2.getPos())
               && !list2.contains(hit2.getPos())
               && !BlockUtil.isWalkableBlock(hit2.getPos().up())) {
               list.add(new BlockPlacementData(hit2.getPos(), hit2.face, hit2.facePos));
               list2.add(hit2.getPos());
            }
         }
      }

      list.sort(
         Comparator.comparingDouble(
            obj2 -> mc.player
               .distanceTo(
                  ((BlockPlacementData)obj2).getBlockPos().getX() + 0.5,
                  ((BlockPlacementData)obj2).getBlockPos().getY() + 0.5,
                  ((BlockPlacementData)obj2).getBlockPos().getZ() + 0.5
               )
         )
      );
      if (!list.isEmpty()) {
         return (BlockPlacementData)list.get(0);
      }

      for (int idx = 1; idx < 4; idx++) {
         BlockPos pos2 = new BlockPos(mc.player.x, mc.player.y - idx, mc.player.z);
         if (BlockUtil.isSolidBlock(pos2)) {
            return new BlockPlacementData(pos2, Direction.UP, new Vec3d(pos2.getX() + 0.5, pos2.getY() + 1, pos2.getZ() + 0.5));
         }
      }

      System.out.println("Null");
      return null;
   }

   private boolean shouldStrafeYaw(float f, BlockPos pos) {
      return this.strafe.getValue() && RotationUtil.isNearCardinalYaw(f) && pos != null;
   }

   private float computeStrafeYawOffset(float f, float f2, BlockPos pos) {
      switch (mc.player.getHorizontalFacing(f)) {
         case NORTH:
            if (mc.player.x > pos.getX() + 0.63) {
               f2 = -45.0F;
            } else if (mc.player.x < pos.getX() + 0.38) {
               f2 = 45.0F;
            }
            break;
         case SOUTH:
            if (mc.player.x > pos.getX() + 0.63) {
               f2 = 45.0F;
            } else if (mc.player.x < pos.getX() + 0.38) {
               f2 = -45.0F;
            }
            break;
         case EAST:
            if (mc.player.z > pos.getZ() + 0.63) {
               f2 = -45.0F;
            } else if (mc.player.z < pos.getZ() + 0.38) {
               f2 = 45.0F;
            }
            break;
         case WEST:
            if (mc.player.z > pos.getZ() + 0.63) {
               f2 = 45.0F;
            } else if (mc.player.z < pos.getZ() + 0.38) {
               f2 = -45.0F;
            }
      }

      return f2;
   }

   private double scoreRaycastCandidate(float f, Vec3d vec, ScaffoldRaycastResult scaffoldRaycastResult) {
      return this.getHitCenterOffset(scaffoldRaycastResult, f, vec);
   }

   private boolean isMaxOffGroundSneakForwardVisible() {
      return this.sneak.getValue() && this.oneStackForward.getValue();
   }

   private boolean isMinOffGroundSneakForwardVisible() {
      return this.sneak.getValue() && this.oneStackForward.getValue();
   }
}
