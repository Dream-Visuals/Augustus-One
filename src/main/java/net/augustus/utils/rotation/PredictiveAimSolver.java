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
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;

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
   private C_74425583 lastTarget;

   public Rotation computeRotation(C_74425583 entity, C_57778754 player, float f, float f2, double d, double d2, C_94584382 vec, C_94584382 vec2) {
      if (entity == null) {
         return new Rotation(f, f2);
      } else {
         C_94584382 positionEyes = mc.f_28396371.m_53162711(1.0F);
         C_94584382 interpolatedPos = entity.getInterpolatedPos(1.0F);
         C_94584382 vec3 = new C_94584382(0.0, 0.0, 0.0);

         for (int i = this.minPlayerResponseTicks; i <= this.maxPlayerResponseTicks; i++) {
            vec3 = vec3.m_88217972(this.predictEntityPosition(mc.f_28396371, i).scale(1.0 / (this.maxPlayerResponseTicks - this.minPlayerResponseTicks + 1)));
         }

         vec3 = vec3.m_88858529(0.0, mc.f_28396371.m_75246573(), 0.0);
         C_94584382 vec4 = new C_94584382(0.0, 0.0, 0.0);

         for (int j = this.minTargetResponseTicks; j <= this.maxTargetResponseTicks; j++) {
            vec4 = vec4.m_88217972(this.predictEntityPosition(entity, j).scale(1.0 / (this.maxTargetResponseTicks - this.minTargetResponseTicks + 1)));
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
         return this.applyAntiAxisLockJitter(entity, rotation4, new Rotation(C_45510667.m_83449261(f), f2));
      }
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

   private float computeOverlapPitch(C_57778754 player, C_74425583 entity, double d) {
      if (player.getDistanceToEntityBox(entity) > 4.0F) {
         return (float)d;
      } else {
         double posX = player.f_78826675;
         double posY = player.f_31030949;
         double posZ = player.f_97691941;
         EventMoveInput event = new EventMoveInput(
            player.f_92990329.f_54482307, player.f_92990329.f_81168741, player.f_92990329.f_92317429, player.f_92990329.f_28813338, MoveInputStage.PRE
         );
         ArrayList list = PlayerUtil.predictPlayerTrajectory(5, player, posX, posY, posZ, event);
         ArrayList list2 = EntityMovementPredictor.predictTrajectoryFromServerPos(entity, list.size());
         list.add(player.getInterpolatedPos(1.0F));
         list2.add(entity.getInterpolatedPos(1.0F));
         int n = Math.min(list.size(), list2.size());
         double[][] doublesArr = new double[n][];
         ArrayList list3 = new ArrayList();

         for (int i = 0; i < n; i++) {
            double d5 = C_45510667.m_07556073((player.getDistanceToEntityBox(entity) - 3.0F) / 3.0, 0.0, 1.0);
            C_82690114 box = EntityBoundsUtil.createPlayerBoundingBox((C_94584382)list2.get(i), false).m_76425512(d5, d5, d5);
            double[] pitchRange = HitboxAngleUtil.getPitchRange(((C_94584382)list.get(i)).m_88858529(0.0, player.m_75246573(), 0.0), box);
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
         return (float)C_45510667.m_07556073(d, doubles3[0], doubles3[1]);
      }
   }

   private C_94584382 enforceMinimumHorizontalLead(C_94584382 vec, C_94584382 vec2, C_94584382 vec3, C_94584382 vec4, double d) {
      C_94584382 vec5 = vec.m_70240096(vec2);
      C_94584382 vec6 = vec3.m_70240096(vec4);
      vec5.f_95060918 = 0.0;
      vec6.f_95060918 = 0.0;
      C_94584382 vec7 = null;
      if (vec6.m_31856005() < d) {
         for (double i = vec5.m_31856005(); i < 10.0; i += 0.1) {
            vec7 = vec5.scale(i / vec5.m_31856005()).m_88217972(vec2).m_88217972(vec3.m_70240096(vec));
            if (vec7.m_70240096(vec4).m_31856005() > d) {
               break;
            }
         }
      }

      if (vec7 == null) {
         vec7 = vec3;
      }

      vec7.f_95060918 = vec3.f_95060918;
      return vec7;
   }

   private Rotation applyAntiAxisLockJitter(C_74425583 entity, Rotation rotation, Rotation rotation2) {
      double d = Math.abs(EntityBoundsUtil.getShortestSignedAngleDelta(rotation.yaw, rotation2.yaw));
      double d2 = Math.abs(rotation.pitch - rotation2.pitch);
      if (!(d2 > 0.075) && !(d > 0.075) || !(d < 0.075) && !(d2 < 0.075) && !(d / d2 < 0.1) && !(d2 / d < 0.1)) {
         return rotation;
      } else {
         double d3 = 0.6;
         double d4 = -0.6;
         float f = rotation.yaw = rotation.yaw + DefaultRandomGenerator.instance.nextFloat(d4, d3);
         double d5 = 0.6;
         double d6 = -0.6;
         return new Rotation(f, rotation.pitch = rotation.pitch + DefaultRandomGenerator.instance.nextFloat(d6, d5));
      }
   }

   private void updateTargetRotationHistory(C_74425583 entity, float f, float f2) {
      if (this.lastTarget != null && entity != null && entity.m_27036738() == this.lastTarget.m_27036738()) {
         this.previousTargetRotation = new Rotation(this.currentTargetRotation);
         this.currentTargetRotation = new Rotation(f, f2);
      } else {
         this.previousTargetRotation = new Rotation(f, f2);
         this.currentTargetRotation = new Rotation(f, f2);
      }
   }

   private C_94584382 predictEntityPositionWithOffset(C_74425583 entity, int n, int n2) {
      if (entity != mc.f_28396371) {
         BoundedHistoryList motionSnapshotHistory = entity.motionSnapshotHistory;
         if (motionSnapshotHistory.getEntries().isEmpty()) {
            return entity.getInterpolatedPos(1.0F);
         } else {
            EntityMotionSnapshot entityMotionSnapshot;
            if (!motionSnapshotHistory.isFull()) {
               entityMotionSnapshot = (EntityMotionSnapshot)motionSnapshotHistory.getEntries().get(motionSnapshotHistory.getEntries().size() - 1);
            } else {
               entityMotionSnapshot = (EntityMotionSnapshot)motionSnapshotHistory.get(Math.max(0, 23 - n - 1 + n2));
            }

            return EntityMovementPredictor.predictPositionFromSnapshot(entity, entityMotionSnapshot, n);
         }
      } else {
         int n4 = entity.tickSnapshotHistory.size() - n - 1;
         if (n4 < entity.tickSnapshotHistory.size() && n4 >= 0) {
            ArrayList list = new ArrayList();

            for (int i = n4; i < entity.tickSnapshotHistory.size(); i++) {
               list.add(entity.tickSnapshotHistory.get(i));
            }

            double[] doubles = PlayerUtil.simulatePlayerSnapshotsFinal((C_57778754)entity, list, n, false);
            return new C_94584382(doubles[0], doubles[1], doubles[2]);
         } else {
            return entity.getInterpolatedPos(1.0F);
         }
      }
   }

   private Rotation applyAccelerationAndHoldCheck(
      C_74425583 entity, C_94584382 vec, C_94584382 vec2, C_94584382 vec3, C_94584382 vec4, Rotation rotation, Rotation rotation2
   ) {
      float yaw = rotation2.yaw;
      C_94584382 bestHitVec = RotationUtil.getBestHitVec(entity, 0, 100);
      float f = 180.0F;
      float f2 = 180.0F;
      Rotation rotation3 = new Rotation(yaw, RotationUtil.getRotationsBetweenPoints(bestHitVec, vec3, rotation2, f2, f).pitch);
      double d = entity.f_51635995 >= 5 && mc.f_28396371.f_51635995 <= 5 ? 0.2 : -0.3;
      double d2 = 7.0;
      C_24654288 hit = RayTraceUtil.rayTraceEntity(1.0F, rotation3, d2, d);
      if (hit != null && hit.f_92820457 == C_25850426.f_19478796) {
         C_94584382 vec5 = EntityMovementPredictor.predictConstantHorizontalPosition(entity, 1);
         double zCoord = vec5.f_88390642;
         double yCoord = vec5.f_95060918;
         C_82690114 box = RotationUtil.createEntityBoxAt(entity, vec5.f_96140729, yCoord, zCoord).m_06884845(0.3, 0.3, 0.3);
         double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.f_28396371);
         C_94584382 vec6 = new C_94584382(doubles[0], doubles[1], doubles[2]).m_88858529(0.0, mc.f_28396371.m_75246573(), 0.0);
         C_57778754 thePlayer = mc.f_28396371;
         float yaw2 = rotation2.yaw;
         C_94584382 vec7 = RotationUtil.getScaledNearestPointInBox(vec6, box, 0, 100);
         float f3 = 180.0F;
         float f4 = 180.0F;
         C_94584382 lookCustom2 = thePlayer.getLookCustom2(1.0F, yaw2, RotationUtil.getRotationsBetweenPoints(vec7, vec6, rotation2, f4, f3).pitch);
         hit = box.m_06512568(vec6, vec6.m_88858529(lookCustom2.f_96140729 * 7.0, lookCustom2.f_95060918 * 7.0, lookCustom2.f_88390642 * 7.0));
         if (hit != null || entity.f_51635995 < 5 || mc.f_28396371.f_51635995 > 5) {
            rotation.yaw = C_45510667.m_83449261(rotation2.yaw);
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
      float f7 = (float)Math.min(
         Math.abs(this.previousTargetRotation.yaw - this.currentTargetRotation.yaw) * this.betterAccelerationFactor, (double)this.minAimSpeed
      );
      float f11 = RotationUtil.accelerateAngle(yaw4, yaw5, f5, yaw, f6, minAcceleration3, maxAcceleration3, flag, f7);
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
         Math.abs(this.previousTargetRotation.pitch - this.currentTargetRotation.pitch) * this.betterAccelerationFactor, (double)this.minAimSpeed
      );
      float f14 = RotationUtil.accelerateAngle(yaw4, pitch2, f5, yaw, f12, minAcceleration3, maxAcceleration3, flag, f13);
      return new Rotation(C_45510667.m_83449261(f11), f14);
   }

   private Rotation computePredictedTargetAngles(C_74425583 entity, C_94584382 vec, C_94584382 vec2, C_94584382 vec3, C_94584382 vec4, Rotation rotation) {
      double zCoord = vec2.f_88390642;
      double yCoord = vec2.f_95060918;
      C_82690114 box = RotationUtil.createEntityBoxAt(entity, vec2.f_96140729, yCoord, zCoord);
      C_94584382 vec6 = RotationUtil.getScaledNearestPointInBox(vec, box, 100, 20).m_70240096(vec);
      double zCoord2 = vec4.f_88390642;
      double yCoord2 = vec4.f_95060918;
      box = RotationUtil.createEntityBoxAt(entity, vec4.f_96140729, yCoord2, zCoord2);
      C_94584382 vec8 = RotationUtil.getScaledNearestPointInBox(vec, box, 100, 20).m_70240096(vec);
      float f = (float)(C_45510667.m_25598974(vec6.f_88390642, vec6.f_96140729) * 180.0 / Math.PI - 90.0);
      float f2 = (float)(
         -(
            C_45510667.m_25598974(vec8.f_95060918, C_45510667.m_14578936(vec8.f_96140729 * vec8.f_96140729 + vec8.f_88390642 * vec8.f_88390642))
               * 180.0
               / Math.PI
         )
      );
      double pitch = rotation.pitch;
      C_57778754 thePlayer = mc.f_28396371;
      return new Rotation(f, this.computeOverlapPitch(thePlayer, entity, pitch));
   }

   public void reset() {
      this.lastTarget = null;
   }

   private C_94584382 predictEntityPosition(C_74425583 entity, int n) {
      return this.predictEntityPositionWithOffset(entity, n, 0);
   }
}
