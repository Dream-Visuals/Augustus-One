package net.augustus.utils.rotation;

import java.util.ArrayList;
import net.augustus.ClientManagers;
import net.augustus.events.EventMoveInput;
import net.augustus.events.MoveInputStage;
import net.augustus.utils.BoundedHistoryList;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.simulation.EntityMotionSnapshot;
import net.augustus.utils.simulation.EntityMovementPredictor;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public class PredictiveAimSolver implements MC {
   public int maxPlayerResponseTicks;
   public float maxAimSpeed;
   public float minAcceleration;
   private Rotation currentTargetRotation;
   public static final int HISTORY_BUFFER_SIZE = 23;
   public double minLeadDistanceScale;
   private Rotation previousTargetRotation;
   public int maxTargetResponseTicks;
   public int minTargetResponseTicks = 3;
   public int minPlayerResponseTicks;
   public float maxAcceleration;
   public double betterAccelerationFactor;
   public float minAimSpeed;
   private LivingEntity lastTarget;

   public Rotation computeRotation(LivingEntity entity, LocalClientPlayerEntity player, float f, float f2, double d, double d2, Vec3d vec, Vec3d vec2) {
      if (entity == null) {
         return new Rotation(f, f2);
      }

      Vec3d positionEyes = mc.player.getEyePosition(1.0F);
      Vec3d interpolatedPos = entity.getInterpolatedPos(1.0F);
      Vec3d vec3 = new Vec3d(0.0, 0.0, 0.0);

      for (int i = this.minPlayerResponseTicks; i <= this.maxPlayerResponseTicks; i++) {
         vec3 = vec3.add(this.predictEntityPosition(mc.player, i).scale(1.0 / (this.maxPlayerResponseTicks - this.minPlayerResponseTicks + 1)));
      }

      vec3 = vec3.add(0.0, mc.player.getEyeHeight(), 0.0);
      Vec3d vec4 = new Vec3d(0.0, 0.0, 0.0);

      for (int j = this.minTargetResponseTicks; j <= this.maxTargetResponseTicks; j++) {
         vec4 = vec4.add(this.predictEntityPosition(entity, j).scale(1.0 / (this.maxTargetResponseTicks - this.minTargetResponseTicks + 1)));
      }

      vec4 = this.enforceMinimumHorizontalLead(interpolatedPos, positionEyes, vec4, vec3, this.minLeadDistanceScale);
      Rotation rotation4 = this.applyAccelerationAndHoldCheck(
         entity,
         vec3,
         vec4,
         positionEyes,
         interpolatedPos,
         this.computePredictedTargetAngles(entity, vec3, vec4, positionEyes, interpolatedPos, new Rotation(f, f2)),
         new Rotation(f, f2)
      );
      this.lastTarget = entity;
      return this.applyAntiAxisLockJitter(entity, rotation4, new Rotation(MathHelper.wrapDegrees(f), f2));
   }

   public PredictiveAimSolver() {
      this.maxTargetResponseTicks = 5;
      this.minPlayerResponseTicks = 4;
      this.maxPlayerResponseTicks = 4;
      this.minAcceleration = 3.0F;
      this.maxAcceleration = 6.0F;
      this.minAimSpeed = 20.0F;
      this.maxAimSpeed = 30.0F;
      this.minLeadDistanceScale = 1.5;
      this.betterAccelerationFactor = 0.0;
      this.previousTargetRotation = new Rotation();
      this.currentTargetRotation = new Rotation();
      this.lastTarget = null;
   }

   private float computeOverlapPitch(LocalClientPlayerEntity player, LivingEntity entity, double d) {
      if (player.getDistanceToEntityBox(entity) > 4.0F) {
         return (float)d;
      }

      double posX = player.x;
      double posY = player.y;
      double posZ = player.z;
      EventMoveInput event = new EventMoveInput(
         player.input.movementSideways, player.input.movementForward, player.input.jumping, player.input.sneaking, MoveInputStage.PRE
      );
      ArrayList list = PlayerUtil.predictPlayerTrajectory(5, player, posX, posY, posZ, event);
      ArrayList list2 = EntityMovementPredictor.predictTrajectoryFromServerPos(entity, list.size());
      list.add(player.getInterpolatedPos(1.0F));
      list2.add(entity.getInterpolatedPos(1.0F));
      int n = Math.min(list.size(), list2.size());
      double[][] doublesArr = new double[n][];
      ArrayList list3 = new ArrayList();

      for (int i = 0; i < n; i++) {
         double d5 = MathHelper.clamp((player.getDistanceToEntityBox(entity) - 3.0F) / 3.0, 0.0, 1.0);
         Box box = EntityBoundsUtil.createPlayerBoundingBox((Vec3d)list2.get(i), false).grown(d5, d5, d5);
         double[] pitchRange = HitboxAngleUtil.getPitchRange(((Vec3d)list.get(i)).add(0.0, player.getEyeHeight(), 0.0), box);
         doublesArr[i] = pitchRange;
         list3.add(pitchRange[0]);
         list3.add(pitchRange[1]);
      }

      double d6 = d;
      double d7 = d;
      double d8 = 0.0;
      int n2 = -1;
      int n3 = 0;

      for (int j = 0; j < list3.size(); j++) {
         double d9 = (Double)list3.get(j);
         int n4 = 0;

         for (double[] doubles : doublesArr) {
            if (d9 >= doubles[0] && d9 <= doubles[1]) {
               n4++;
            }
         }

         if (n4 > n2 || n4 == n2 && Math.abs(d - d9) < d8) {
            d6 = d9;
            d8 = Math.abs(d - d9);
            n2 = n4;
            n3 = j;
         }
      }

      d8 = 0.0;
      n2 = -1;

      for (int k = 0; k < list3.size(); k++) {
         if (k != n3) {
            double d10 = (Double)list3.get(k);
            if (d10 != d6) {
               int n5 = 0;

               for (double[] doubles2 : doublesArr) {
                  if (d10 >= doubles2[0] && d10 <= doubles2[1]) {
                     n5++;
                  }
               }

               if (n5 > n2 || n5 == n2 && Math.abs(d6 - d10) < d8) {
                  d7 = d10;
                  d8 = Math.abs(d6 - d10);
                  n2 = n5;
                  n3 = k;
               }
            }
         }
      }

      double[] doubles3 = new double[]{Math.min(d6, d7), Math.max(d6, d7)};
      return (float)MathHelper.clamp(d, doubles3[0], doubles3[1]);
   }

   private Vec3d enforceMinimumHorizontalLead(Vec3d vec, Vec3d vec2, Vec3d vec3, Vec3d vec4, double d) {
      Vec3d vec5 = vec.subtract(vec2);
      Vec3d vec6 = vec3.subtract(vec4);
      vec5.y = 0.0;
      vec6.y = 0.0;
      Vec3d vec7 = null;
      if (vec6.length() < d) {
         for (double i = vec5.length(); i < 10.0; i += 0.1) {
            vec7 = vec5.scale(i / vec5.length()).add(vec2).add(vec3.subtract(vec));
            if (vec7.subtract(vec4).length() > d) {
               break;
            }
         }
      }

      if (vec7 == null) {
         vec7 = vec3;
      }

      vec7.y = vec3.y;
      return vec7;
   }

   private Rotation applyAntiAxisLockJitter(LivingEntity entity, Rotation rotation, Rotation rotation2) {
      double d = Math.abs(EntityBoundsUtil.getShortestSignedAngleDelta(rotation.yaw, rotation2.yaw));
      double d2 = Math.abs(rotation.pitch - rotation2.pitch);
      if ((d2 > 0.075 || d > 0.075) && (d < 0.075 || d2 < 0.075 || d / d2 < 0.1 || d2 / d < 0.1)) {
         double d3 = 0.6;
         double d4 = -0.6;
         float f = rotation.yaw = rotation.yaw + DefaultRandomGenerator.instance.nextFloat(d4, d3);
         double d5 = 0.6;
         double d6 = -0.6;
         return new Rotation(f, rotation.pitch = rotation.pitch + DefaultRandomGenerator.instance.nextFloat(d6, d5));
      } else {
         return rotation;
      }
   }

   private void updateTargetRotationHistory(LivingEntity entity, float f, float f2) {
      if (this.lastTarget != null && entity != null && entity.getNetworkId() == this.lastTarget.getNetworkId()) {
         this.previousTargetRotation = new Rotation(this.currentTargetRotation);
         this.currentTargetRotation = new Rotation(f, f2);
      } else {
         this.previousTargetRotation = new Rotation(f, f2);
         this.currentTargetRotation = new Rotation(f, f2);
      }
   }

   private Vec3d predictEntityPositionWithOffset(LivingEntity entity, int n, int n2) {
      if (entity != mc.player) {
         BoundedHistoryList motionSnapshotHistory = entity.motionSnapshotHistory;
         if (motionSnapshotHistory.getEntries().isEmpty()) {
            return entity.getInterpolatedPos(1.0F);
         }

         EntityMotionSnapshot entityMotionSnapshot;
         if (!motionSnapshotHistory.isFull()) {
            entityMotionSnapshot = (EntityMotionSnapshot)motionSnapshotHistory.getEntries().get(motionSnapshotHistory.getEntries().size() - 1);
         } else {
            entityMotionSnapshot = (EntityMotionSnapshot)motionSnapshotHistory.get(Math.max(0, 23 - n - 1 + n2));
         }

         return EntityMovementPredictor.predictPositionFromSnapshot(entity, entityMotionSnapshot, n);
      } else {
         int n4 = entity.tickSnapshotHistory.size() - n - 1;
         if (n4 < entity.tickSnapshotHistory.size() && n4 >= 0) {
            ArrayList list = new ArrayList();

            for (int i = n4; i < entity.tickSnapshotHistory.size(); i++) {
               list.add(entity.tickSnapshotHistory.get(i));
            }

            double[] doubles = PlayerUtil.simulatePlayerSnapshotsFinal((LocalClientPlayerEntity)entity, list, n, false);
            return new Vec3d(doubles[0], doubles[1], doubles[2]);
         } else {
            return entity.getInterpolatedPos(1.0F);
         }
      }
   }

   private Rotation applyAccelerationAndHoldCheck(LivingEntity entity, Vec3d vec, Vec3d vec2, Vec3d vec3, Vec3d vec4, Rotation rotation, Rotation rotation2) {
      float yaw = rotation2.yaw;
      Vec3d bestHitVec = RotationUtil.getBestHitVec(entity, 0, 100);
      float f = 180.0F;
      float f2 = 180.0F;
      Rotation rotation3 = new Rotation(yaw, RotationUtil.getRotationsBetweenPoints(bestHitVec, vec3, rotation2, f2, f).pitch);
      double d = entity.damagedTimer >= 5 && mc.player.damagedTimer <= 5 ? 0.2 : -0.3;
      double d2 = 7.0;
      HitResult hit = RayTraceUtil.rayTraceEntity(1.0F, rotation3, d2, d);
      if (hit != null && hit.type == Type.ENTITY) {
         Vec3d vec5 = EntityMovementPredictor.predictConstantHorizontalPosition(entity, 1);
         double zCoord = vec5.z;
         double yCoord = vec5.y;
         Box box = RotationUtil.createEntityBoxAt(entity, vec5.x, yCoord, zCoord).contract(0.3, 0.3, 0.3);
         double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.player);
         Vec3d vec6 = new Vec3d(doubles[0], doubles[1], doubles[2]).add(0.0, mc.player.getEyeHeight(), 0.0);
         LocalClientPlayerEntity thePlayer = mc.player;
         float yaw2 = rotation2.yaw;
         Vec3d vec7 = RotationUtil.getScaledNearestPointInBox(vec6, box, 0, 100);
         float f3 = 180.0F;
         float f4 = 180.0F;
         Vec3d lookCustom2 = thePlayer.getLookCustom2(1.0F, yaw2, RotationUtil.getRotationsBetweenPoints(vec7, vec6, rotation2, f4, f3).pitch);
         hit = box.clip(vec6, vec6.add(lookCustom2.x * 7.0, lookCustom2.y * 7.0, lookCustom2.z * 7.0));
         if (hit != null || entity.damagedTimer < 5 || mc.player.damagedTimer > 5) {
            rotation.yaw = MathHelper.wrapDegrees(rotation2.yaw);
         }
      }

      float pitch = rotation.pitch;
      this.updateTargetRotationHistory(entity, rotation.yaw, pitch);
      float yaw4 = rotation2.yaw;
      float yaw5 = rotation.yaw;
      float maxAimSpeed2 = this.maxAimSpeed;
      float minAimSpeed2 = this.minAimSpeed;
      float f5 = DefaultRandomGenerator.instance.nextFloat(minAimSpeed2, maxAimSpeed2);
      yaw = ClientManagers.rotationController.getPreviousRotation().yaw - ClientManagers.rotationController.getLastTickRotation().yaw;
      float maxAcceleration2 = this.maxAcceleration;
      float minAcceleration2 = this.minAcceleration;
      float f6 = DefaultRandomGenerator.instance.nextFloat(minAcceleration2, maxAcceleration2);
      float minAcceleration3 = this.minAcceleration;
      float maxAcceleration3 = this.maxAcceleration;
      boolean flag = this.betterAccelerationFactor != 0.0;
      float f7 = (float)Math.min(Math.abs(this.previousTargetRotation.yaw - this.currentTargetRotation.yaw) * this.betterAccelerationFactor, this.minAimSpeed);
      boolean flag2 = flag;
      float f8 = maxAcceleration3;
      float f9 = minAcceleration3;
      float f10 = f6;
      float f11 = RotationUtil.accelerateAngle(yaw4, yaw5, f5, yaw, f10, f9, f8, flag2, f7);
      yaw4 = rotation2.pitch;
      float pitch2 = rotation.pitch;
      float maxAimSpeed3 = this.maxAimSpeed;
      float minAimSpeed3 = this.minAimSpeed;
      f5 = DefaultRandomGenerator.instance.nextFloat(minAimSpeed3, maxAimSpeed3);
      yaw = ClientManagers.rotationController.getPreviousRotation().pitch - ClientManagers.rotationController.getLastTickRotation().pitch;
      float maxAcceleration4 = this.maxAcceleration;
      float minAcceleration4 = this.minAcceleration;
      float f12 = DefaultRandomGenerator.instance.nextFloat(minAcceleration4, maxAcceleration4);
      minAcceleration3 = this.minAcceleration;
      maxAcceleration3 = this.maxAcceleration;
      flag = this.betterAccelerationFactor != 0.0;
      float f13 = (float)Math.min(
         Math.abs(this.previousTargetRotation.pitch - this.currentTargetRotation.pitch) * this.betterAccelerationFactor, this.minAimSpeed
      );
      flag2 = flag;
      f8 = maxAcceleration3;
      f9 = minAcceleration3;
      f10 = f12;
      float f14 = RotationUtil.accelerateAngle(yaw4, pitch2, f5, yaw, f10, f9, f8, flag2, f13);
      return new Rotation(MathHelper.wrapDegrees(f11), f14);
   }

   private Rotation computePredictedTargetAngles(LivingEntity entity, Vec3d vec, Vec3d vec2, Vec3d vec3, Vec3d vec4, Rotation rotation) {
      double zCoord = vec2.z;
      double yCoord = vec2.y;
      Box box = RotationUtil.createEntityBoxAt(entity, vec2.x, yCoord, zCoord);
      Vec3d vec6 = RotationUtil.getScaledNearestPointInBox(vec, box, 100, 20).subtract(vec);
      double zCoord2 = vec4.z;
      double yCoord2 = vec4.y;
      box = RotationUtil.createEntityBoxAt(entity, vec4.x, yCoord2, zCoord2);
      Vec3d vec8 = RotationUtil.getScaledNearestPointInBox(vec, box, 100, 20).subtract(vec);
      float f = (float)(MathHelper.fastAtan2(vec6.z, vec6.x) * 180.0 / Math.PI - 90.0);
      float f2 = (float)(-(MathHelper.fastAtan2(vec8.y, MathHelper.sqrt(vec8.x * vec8.x + vec8.z * vec8.z)) * 180.0 / Math.PI));
      double pitch = rotation.pitch;
      LocalClientPlayerEntity thePlayer = mc.player;
      return new Rotation(f, this.computeOverlapPitch(thePlayer, entity, pitch));
   }

   public void reset() {
      this.lastTarget = null;
   }

   private Vec3d predictEntityPosition(LivingEntity entity, int n) {
      return this.predictEntityPositionWithOffset(entity, n, 0);
   }
}
