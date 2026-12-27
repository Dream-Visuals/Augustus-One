package net.augustus.utils.rotation;

import java.util.ArrayList;
import java.util.Collections;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.math.SimplexNoise;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.simulation.EntityMotionSnapshot;
import net.augustus.utils.simulation.EntityMovementPredictor;
import net.augustus.utils.simulation.PlayerTickSnapshot;
import net.augustus.utils.simulation.PositionHistoryProvider;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;

public class TargetTrajectoryPredictor implements MC {
   public float inaccuracyNoiseStep;
   public float inaccuracyNoisePhase = 0.0F;
   public PositionHistoryProvider positionHistoryProvider;

   public AnglePredictionSample clampAndScalePrediction(AnglePredictionSample[] anglePredictionSamples, double d, double d2) {
      double[] doubles = HitboxAngleUtil.normalizeYawInterval(anglePredictionSamples[0].predictedAngle, anglePredictionSamples[1].predictedAngle);
      double d3 = C_45510667.m_07556073(HitboxAngleUtil.getNormalizedYawPosition(doubles[0], doubles[1], d), 0.0, 1.0);
      if (Double.isNaN(d3)) {
         d3 = 0.0;
      }

      double d4 = C_45510667.m_26112402(HitboxAngleUtil.lerpRange(doubles, d3));
      AnglePredictionSample anglePredictionSample = anglePredictionSamples[d3 < 0.5 ? 0 : 1];
      double d5 = (EntityBoundsUtil.getShortestSignedAngleDelta(anglePredictionSample.baseAngle, d4) - anglePredictionSample.angularIntercept)
         / anglePredictionSample.predictionTicks;
      d5 *= d2;
      d4 = C_45510667.m_26112402(anglePredictionSample.baseAngle + d5 * anglePredictionSample.predictionTicks + anglePredictionSample.angularIntercept);
      return new AnglePredictionSample(d5, anglePredictionSample.angularIntercept, d4, anglePredictionSample.baseAngle, anglePredictionSample.predictionTicks);
   }

   public AnglePredictionSample[] predictYawBounds(C_57778754 player, C_74425583 entity, int n, int n2, int n3, double d, double d2, double d3) {
      AnglePredictionSample[] anglePredictionSamples = AngleTrendRegressor.predictAngleBounds(this, player, entity, n, n2, n3, d3, 0);
      AnglePredictionSample[] anglePredictionSamples2 = AngleTrendRegressor.predictAngleBounds(this, player, entity, n, n2, n3, d3, 1);
      if (anglePredictionSamples != null && anglePredictionSamples2 != null) {
         double[] expandedYawRange = HitboxAngleUtil.getExpandedYawRange(
            this.predictPlayerPosition(player, n, n2),
            EntityBoundsUtil.getEntityBoundingBoxAt(entity, this.predictTargetPosition(entity, n, n2), true),
            d3,
            Double.NaN
         );
         expandedYawRange[0] = C_45510667.m_26112402(expandedYawRange[0]);
         expandedYawRange[1] = C_45510667.m_26112402(expandedYawRange[1]);
         this.inaccuracyNoisePhase = this.inaccuracyNoisePhase + this.inaccuracyNoiseStep;
         if (this.inaccuracyNoisePhase > 1000.0F) {
            this.inaccuracyNoisePhase -= 1000.0F;
         }

         double d5 = 1.0 + MathStatisticsUtil.lerp(d, d2, (double)Math.abs(SimplexNoise.noise(this.inaccuracyNoisePhase, 0.0F)));
         AnglePredictionSample anglePredictionSample = this.clampAndScalePrediction(anglePredictionSamples, expandedYawRange[0], d5);
         AnglePredictionSample anglePredictionSample2 = this.clampAndScalePrediction(anglePredictionSamples2, expandedYawRange[1], d5);
         return new AnglePredictionSample[]{anglePredictionSample, anglePredictionSample2};
      } else {
         return null;
      }
   }

   public C_94584382 predictTargetPosition(C_74425583 entity, int n, int n2) {
      if (this.positionHistoryProvider != null) {
         return this.positionHistoryProvider.getTargetPositionAtTick(n, n2);
      } else if (entity.positionHistory.size() != 0 && entity.motionSnapshotHistory.size() != 0) {
         if (mc.f_28396371.f_41909716 - n2 > entity.positionHistory.size() - 1) {
            return (C_94584382)entity.positionHistory.get(0);
         } else if (n < n2 && n >= 0) {
            int n3 = mc.f_28396371.f_41909716 - n;
            int n4 = n2 - n;
            return n3 > entity.motionSnapshotHistory.getEntries().size() - 1
               ? EntityMovementPredictor.predictPositionFromSnapshot(entity, (EntityMotionSnapshot)entity.motionSnapshotHistory.get(0), n4)
               : EntityMovementPredictor.predictPositionFromSnapshot(entity, (EntityMotionSnapshot)entity.motionSnapshotHistory.getFromEnd(n3), n4);
         } else {
            int n5 = mc.f_28396371.f_41909716 - n2;
            return (C_94584382)entity.positionHistory.getFromEnd(n5);
         }
      } else {
         return entity.getInterpolatedPos(1.0F);
      }
   }

   public C_94584382 predictPlayerPosition(C_57778754 player, int n, int n2) {
      return this.predictPlayerPositionAtTick(player, n, player.f_41909716, n2);
   }

   public C_94584382 predictPlayerPositionAtTick(C_57778754 player, int n, int n2, int n3) {
      if (this.positionHistoryProvider != null) {
         return this.positionHistoryProvider.getPlayerPositionAtTick(n, n2, n3);
      } else if (player.tickSnapshotHistory.size() == 0) {
         return player.getInterpolatedPos(1.0F);
      } else if (player.f_41909716 - n3 > player.tickSnapshotHistory.getEntries().size() - 1) {
         return ((PlayerTickSnapshot)player.tickSnapshotHistory.get(0)).position;
      } else if (n >= n3) {
         int n4 = player.f_41909716 - n3;
         return ((PlayerTickSnapshot)player.tickSnapshotHistory.getFromEnd(n4)).position;
      } else {
         int n5 = player.f_41909716 - n;
         int n6 = n3 - n;
         if (player.tickSnapshotHistory.size() <= n5) {
            return player.getInterpolatedPos(1.0F);
         } else {
            ArrayList list = new ArrayList();

            for (int i = 0; i <= n2 - n; i++) {
               list.add(player.tickSnapshotHistory.getFromEnd(i));
            }

            Collections.reverse(list);
            double[] doubles = PlayerUtil.simulatePlayerSnapshotsFinal(player, list, n6 - 1, false);
            return new C_94584382(doubles[0], doubles[1], doubles[2]);
         }
      }
   }

   public TargetTrajectoryPredictor() {
      this.inaccuracyNoiseStep = 0.0F;
   }

   public C_94584382 getPredictedEntityPosition(C_74425583 entity, int n, int n2) {
      return entity == mc.f_28396371 ? this.predictPlayerPosition(mc.f_28396371, n, n2) : this.predictTargetPosition(entity, n, n2);
   }
}
