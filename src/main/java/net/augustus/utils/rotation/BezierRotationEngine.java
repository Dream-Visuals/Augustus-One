package net.augustus.utils.rotation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import net.augustus.ClientManagers;
import net.augustus.events.EventMoveInput;
import net.augustus.events.MoveInputStage;
import net.augustus.modules.modes.clicking.RecordedClickPatternMode;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.math.CachedSimplexNoise2D;
import net.augustus.utils.math.DoubleSampleWindow;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.math.SimplexNoise;
import net.augustus.utils.math.Vec2d;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.simulation.EntityMovementPredictor;
import net.augustus.utils.simulation.PositionHistoryProvider;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

public class BezierRotationEngine implements MC {
   public boolean applyRecordedMouseJitter;
   private double lastYawFactor;
   private TargetTrajectoryPredictor trajectoryPredictor;
   private RotationKinematicState kinematicState;
   private double[] overlapPitchRange;
   public float predictionInaccuracySmoothness;
   public double maxOrthogonalScale;
   public boolean skipYawOutOfReach;
   private DoubleSampleWindow angularVelocityWindow;
   public int minLookaheadTicks;
   private int reactionTick;
   public double maxPitchOffset;
   private double yawNoiseFactor;
   private int lastReactionResetTick;
   public int superCorrectionDelay;
   private double pitchNoiseFactor;
   private int lastVelocitySign;
   public DynamicAimController fallbackAimController;
   private double outOfReachYawTolerance;
   public boolean duplicateEndControlPoint;
   public double maxAimpointAngleDiff;
   public boolean adaptCurveIfNeeded;
   public double superCorrectionProbability;
   public double bestVecPitchInterpolation;
   public float pitchOffsetPhase;
   private CachedSimplexNoise2D simplexNoise = new CachedSimplexNoise2D();
   public boolean skipPitchOutOfReach;
   public Random random;
   private AnglePredictionSample[] lastPredictionSamples;
   public double preDecelerationFactor;
   public double minRotationOnTarget;
   public double maxRotationOnTarget;
   public double aimSpeed;
   public double minPitchOffset;
   private double forcedTargetPitch;
   private double lastPitchFactor;
   private float aimRadiusNoisePhase;
   private double storedVelocityDirection;
   private BezierRotationStepper curveStepper;
   private BezierCurve2D activeCurve;
   public int attentionWindow;
   public int maxReactionTime;
   private double clampedOverlapPitch;
   public int minReactionTime;
   private C_74425583 lastTarget;
   public int maxLookaheadTicks;
   public double minYawOffset;
   public double additionalInaccuracy;
   public double minOrthogonalScale;
   public float yawOffsetPhase;
   public double minPredictionInaccuracy;
   public double maxPredictionInaccuracy;
   public double maxOrthogonalMovement;
   public double postDecelerationFactor;
   public double pitchOffsetSpeed;
   public double maxLookaheadSlopeThreshold;
   public boolean additionalAccuracy;
   private int ticksSinceDirectionChange;
   private Vec2d smoothedAimOffset;
   public double maxYawOffset;
   public double yawOffsetSpeed;

   public void setPositionHistoryProvider(PositionHistoryProvider positionHistoryProvider) {
      this.trajectoryPredictor.positionHistoryProvider = positionHistoryProvider;
   }

   public Rotation computeRotation(C_74425583 entity, C_57778754 player, float f, float f2, double d, double d2, C_94584382 vec, C_94584382 vec2) {
      this.curveStepper.adaptCurveIfNeeded = this.adaptCurveIfNeeded;
      this.curveStepper.debugEnabled = true;
      this.curveStepper.aimSpeed = this.aimSpeed;
      this.curveStepper.preDecelerationFactor = this.preDecelerationFactor;
      this.curveStepper.postDecelerationFactor = this.postDecelerationFactor;
      if (this.kinematicState == null || this.kinematicState.getCreatedTick() + 1 != player.f_41909716) {
         this.kinematicState = new RotationKinematicState(
            new Vec2d(
               EntityBoundsUtil.getShortestSignedAngleDelta(
                     C_45510667.m_26112402(mc.f_28396371.prevReportedYaw), C_45510667.m_26112402(mc.f_28396371.f_65100635)
                  )
                  / 0.15
                  / 3.0,
               (mc.f_28396371.f_61765645 - mc.f_28396371.prevReportedPitch) / 0.15 / 3.0
            ),
            f,
            f2
         );
         this.activeCurve = null;
         this.reactionTick = player.f_41909716;
         this.lastReactionResetTick = player.f_41909716;
         this.smoothedAimOffset = null;
         this.aimRadiusNoisePhase = (float)ThreadLocalRandom.current().nextDouble(-100.0, 100.0);
      }

      if (this.lastTarget != entity) {
         this.activeCurve = null;
         double d3 = f;
         double d4 = f2;
         this.kinematicState.setAngles(d3, d4);
         this.smoothedAimOffset = null;
         this.aimRadiusNoisePhase = (float)ThreadLocalRandom.current().nextDouble(-100.0, 100.0);
      }

      this.lastTarget = entity;
      if (player.f_41909716 - this.reactionTick > this.maxReactionTime
         || this.additionalAccuracy && player.f_41909716 - this.lastReactionResetTick > this.maxReactionTime) {
         this.lastReactionResetTick = this.reactionTick = player.f_41909716
            - (
               this.minReactionTime < this.maxReactionTime
                  ? ThreadLocalRandom.current().nextInt(this.minReactionTime, this.maxReactionTime)
                  : this.minReactionTime
            );
      }

      if (this.reactionTick < player.f_41909716 && Math.random() <= this.superCorrectionProbability) {
         this.trySuperCorrection(player, entity);
      }

      this.computeOverlapPitchRange(player, entity, f2);
      RotationKinematicState rotationKinematicState = this.stepKinematicState(this.kinematicState, player, entity, d2);
      this.kinematicState = rotationKinematicState;
      float[] floats = new float[2];
      if (this.applyRecordedMouseJitter
         && ClientManagers.moduleManager.killAura.clickMode.getAbstractSubMode() instanceof RecordedClickPatternMode
         && ((RecordedClickPatternMode)ClientManagers.moduleManager.killAura.clickMode.getAbstractSubMode()).getActivePattern() != null) {
         floats = ((RecordedClickPatternMode)ClientManagers.moduleManager.killAura.clickMode.getAbstractSubMode()).getActivePattern().getCurrentRotation();
      }

      return new Rotation((float)rotationKinematicState.getYaw() + floats[0], (float)rotationKinematicState.getPitch() + floats[1]);
   }

   private AnglePredictionSample[] predictTargetAngles(
      RotationKinematicState rotationKinematicState, C_57778754 player, C_74425583 entity, double d, double d2, double d3
   ) {
      int n = this.maxLookaheadTicks > this.minLookaheadTicks ? this.random.nextInt(this.maxLookaheadTicks - this.minLookaheadTicks + 1) : 0;
      this.trajectoryPredictor.inaccuracyNoiseStep = this.predictionInaccuracySmoothness;
      int n2 = player.f_41909716 + this.minLookaheadTicks + n;
      int attentionWindow2 = this.attentionWindow;
      int reactionTick2 = this.reactionTick;
      AnglePredictionSample[] anglePredictionSamples = this.trajectoryPredictor
         .predictYawBounds(player, entity, reactionTick2, n2, attentionWindow2, d, d2, d3);
      if (n > 0
         && anglePredictionSamples != null
         && Math.abs(anglePredictionSamples[0].angularSlope + anglePredictionSamples[1].angularSlope) / 2.0 > this.maxLookaheadSlopeThreshold / n) {
         n2 = player.f_41909716 + this.minLookaheadTicks;
         int reactionTick3 = this.reactionTick;
         anglePredictionSamples = this.trajectoryPredictor.predictYawBounds(player, entity, reactionTick3, n2, 3, d, d2, d3);
      }

      return anglePredictionSamples;
   }

   public void syncCurrentRotation(float f, float f2, boolean flag) {
      if (this.kinematicState != null) {
         double d = f;
         double d2 = f2;
         this.kinematicState.setAngles(d, d2);
         if (flag) {
            RotationKinematicState kinematicState2 = this.kinematicState;
            Vec2d vec2d = new Vec2d(
               EntityBoundsUtil.getShortestSignedAngleDelta(C_45510667.m_26112402(mc.f_28396371.f_65100635), C_45510667.m_26112402(f)) / 0.15,
               (f2 - mc.f_28396371.f_61765645) / 0.15
            );
            kinematicState2.setAngularVelocity(vec2d);
         }
      }
   }

   private double computeIntervalDistance(double[] doubles, double[] doubles2) {
      return Math.min(
         HitboxAngleUtil.getShortestAngularDistance((doubles[0] + doubles[1]) * 0.5, (doubles2[0] + doubles2[1]) * 0.5),
         (HitboxAngleUtil.getShortestAngularDistance(doubles[0], doubles2[0]) + doubles[1] + doubles2[1]) * 0.5
      );
   }

   private void buildBezierCurve(
      RotationKinematicState rotationKinematicState,
      C_57778754 player,
      C_74425583 entity,
      double d,
      double[] doubles,
      double[] doubles2,
      double d2,
      boolean flag
   ) {
      double yaw = rotationKinematicState.getYaw();
      double pitch = rotationKinematicState.getPitch();
      double d3 = 0.0;
      double d4 = 0.0;
      double d5 = 0.0;
      double d6 = 1.0;
      if (this.activeCurve != null) {
         BezierCurve2D activeCurve2 = this.activeCurve;
         Vec2d vec2d = activeCurve2.evaluate(this.activeCurve.getProgress());
         activeCurve2 = this.activeCurve;
         Vec2d vec2d3 = vec2d.subtract(activeCurve2.evaluate(this.activeCurve.getPreviousProgress()));
         d4 = vec2d3.x;
         d5 = vec2d3.y;
         yaw = C_45510667.m_26112402(vec2d.x);
         pitch = vec2d.y;
         d3 = Math.atan2(vec2d3.y, vec2d3.x);
         if (!Double.isFinite(d3)) {
            d3 = 0.0;
         }

         if (!this.activeCurve.stationary) {
            double d7 = 0.5;
            double shortestAngularDistance = HitboxAngleUtil.getShortestAngularDistance(
               this.activeCurve.targetCenterYaw, C_45510667.m_26112402(HitboxAngleUtil.lerpRange(doubles, d7))
            );
            C_94584382 positionEyes = player.m_53162711(1.0F);
            if (flag
               && shortestAngularDistance < this.outOfReachYawTolerance
               && RotationUtil.clampPointToBox(positionEyes, EntityBoundsUtil.getEntityBoundingBoxAt(entity, entity.getInterpolatedPos(1.0F), true))
                     .m_74339345(positionEyes)
                  > 3.0) {
               if (this.skipYawOutOfReach) {
                  doubles = this.activeCurve.targetYawRange;
               }

               if (this.skipPitchOutOfReach) {
                  doubles2 = this.activeCurve.targetPitchRange;
               }
            }
         }
      }

      Vec2d vec2d4 = new Vec2d(yaw, pitch);
      double d9 = this.random.nextDouble() * this.maxAimpointAngleDiff * (this.random.nextBoolean() ? -1 : 1);
      double d12 = Math.min(
         HitboxAngleUtil.getShortestAngularDistance(C_45510667.m_26112402(doubles[0]), C_45510667.m_26112402(doubles[1])), Math.abs(doubles2[0] - doubles2[1])
      );
      float f = 0.0F;
      float aimRadiusNoisePhase2 = this.aimRadiusNoisePhase;
      double d13 = d12 * MathStatisticsUtil.lerp(0.3, 0.8, (double)Math.abs(this.simplexNoise.sample(aimRadiusNoisePhase2, f))) / 2.0;
      this.aimRadiusNoisePhase += 0.025F;
      Vec2d vec2d5 = new Vec2d(Math.cos(d3 + d9 / 180.0 * Math.PI) * d13, Math.sin(d3 + d9 / 180.0 * Math.PI) * d13);
      if (this.smoothedAimOffset != null) {
         double d14 = this.maxRotationOnTarget > this.minRotationOnTarget
            ? ThreadLocalRandom.current().nextDouble(this.minRotationOnTarget, this.maxRotationOnTarget)
            : this.minRotationOnTarget;
         vec2d5 = this.smoothedAimOffset.lerp(vec2d5, d14);
      }

      this.smoothedAimOffset = vec2d5;
      double d16 = HitboxAngleUtil.lerpRange(doubles, 0.5);
      double d17 = 0.5;
      Vec2d vec2d7 = vec2d5.add(new Vec2d(d16, HitboxAngleUtil.lerpRange(doubles2, d17)));
      this.angularVelocityWindow.add(Math.abs(d));
      double normalizedYawPosition = HitboxAngleUtil.getNormalizedYawPosition(doubles[0], doubles[1], C_45510667.m_26112402(vec2d7.x));
      double d20 = MathStatisticsUtil.lerp(
         HitboxAngleUtil.inverseLerpRange(doubles2, vec2d7.y), C_45510667.m_07556073(HitboxAngleUtil.inverseLerpRange(doubles2, pitch), 0.0, 1.0), 0.2
      );
      if (Double.isNaN(d20)) {
      }

      if (!Double.isFinite(this.lastPitchFactor)) {
         this.lastPitchFactor = 0.0;
      }

      double d21 = MathStatisticsUtil.lerp(d20, this.lastPitchFactor, 0.5);
      this.lastYawFactor = normalizedYawPosition;
      this.lastPitchFactor = d20;
      double d22 = Math.abs(SimplexNoise.noise(this.yawOffsetPhase, 3.23F));
      vec2d7.x = C_45510667.m_26112402(HitboxAngleUtil.lerpRange(doubles, normalizedYawPosition))
         + MathStatisticsUtil.lerp(this.minYawOffset, this.maxYawOffset, d22);
      vec2d7.y = HitboxAngleUtil.lerpRange(doubles2, d21)
         + MathStatisticsUtil.lerp(this.minPitchOffset, this.maxPitchOffset, (double)Math.abs(SimplexNoise.noise(this.pitchOffsetPhase, -5.34F)));
      vec2d7.y = MathStatisticsUtil.lerp(vec2d7.y, d2, this.bestVecPitchInterpolation);
      if (Double.isFinite(this.forcedTargetPitch)) {
         vec2d7.y = this.forcedTargetPitch;
         this.forcedTargetPitch = Double.NaN;
      }

      vec2d7.x = EntityBoundsUtil.getShortestSignedAngleDelta(vec2d4.x, C_45510667.m_26112402(vec2d7.x));
      vec2d7.y = vec2d7.y - vec2d4.y;
      Vec2d vec2d8 = vec2d7.perpendicular();
      if (vec2d7.length() == 0.0) {
         vec2d8 = vec2d7;
      }

      vec2d8 = vec2d8.normalize();
      if (!Double.isFinite(vec2d8.x) || !Double.isFinite(vec2d8.y)) {
         vec2d8 = new Vec2d(0.0, 0.0);
      }

      double d23 = this.random.nextDouble() * 0.2 + 0.4;
      double d24 = C_45510667.m_07556073(
         MathStatisticsUtil.lerp(this.minOrthogonalScale, this.maxOrthogonalScale, Math.random())
            * vec2d7.length()
            * (ThreadLocalRandom.current().nextBoolean() ? -1 : 1),
         -this.maxOrthogonalMovement,
         this.maxOrthogonalMovement
      );
      Vec2d vec2d11 = vec2d7.scale(d23).add(vec2d8.scale(d24));
      if (vec2d8.length() == 0.0) {
         vec2d11 = new Vec2d(0.0, 0.0);
      }

      BezierCurve2D bezierCurve2D = new BezierCurve2D();
      if (Double.isFinite(vec2d4.x)
         && Double.isFinite(vec2d4.y)
         && Double.isFinite(vec2d11.x)
         && Double.isFinite(vec2d11.y)
         && Double.isFinite(vec2d7.x)
         && !Double.isFinite(vec2d7.y)) {
      }

      bezierCurve2D.controlPoints.add(vec2d4);
      bezierCurve2D.controlPoints.add(vec2d11.add(vec2d4));
      bezierCurve2D.controlPoints.add(vec2d7.add(vec2d4));
      if (this.duplicateEndControlPoint) {
         bezierCurve2D.controlPoints.add(vec2d7.add(vec2d4));
      }

      bezierCurve2D.setProgress(1.0 / (this.minLookaheadTicks + 1));
      bezierCurve2D.targetCenterYaw = C_45510667.m_26112402(HitboxAngleUtil.lerpRange(doubles, 0.5));
      bezierCurve2D.speedScale = d6;
      bezierCurve2D.targetYawRange = doubles;
      bezierCurve2D.targetPitchRange = doubles2;
      bezierCurve2D.durationTicks = this.minLookaheadTicks;
      this.activeCurve = bezierCurve2D;
   }

   public void setNoiseCache(HashMap map) {
      this.simplexNoise.cache = map;
   }

   private void computeOverlapPitchRange(C_57778754 player, C_74425583 entity, double d) {
      ArrayList list;
      ArrayList list2;
      if (this.trajectoryPredictor.positionHistoryProvider != null) {
         int ticksExisted = player.f_41909716;
         list = this.trajectoryPredictor.positionHistoryProvider.getPlayerTrajectory(ticksExisted);
         int ticksExisted2 = player.f_41909716;
         list2 = this.trajectoryPredictor.positionHistoryProvider.getTargetTrajectory(ticksExisted2);
      } else {
         double posX = player.f_78826675;
         double posY = player.f_31030949;
         double posZ = player.f_97691941;
         EventMoveInput event = new EventMoveInput(
            player.f_92990329.f_54482307, player.f_92990329.f_81168741, player.f_92990329.f_92317429, player.f_92990329.f_28813338, MoveInputStage.PRE
         );
         list = PlayerUtil.predictPlayerTrajectory(5, player, posX, posY, posZ, event);
         list2 = EntityMovementPredictor.predictTrajectoryFromServerPos(entity, list.size());
      }

      list.add(player.getInterpolatedPos(1.0F));
      list2.add(entity.getInterpolatedPos(1.0F));
      int n = Math.min(list.size(), list2.size());
      double[][] doublesArr = new double[n][];
      ArrayList list3 = new ArrayList();

      for (int i = 0; i < n; i++) {
         C_82690114 entityBoundingBoxAt = EntityBoundsUtil.getEntityBoundingBoxAt(entity, (C_94584382)list2.get(i), false);
         double[] pitchRange = HitboxAngleUtil.getPitchRange(((C_94584382)list.get(i)).m_88858529(0.0, player.m_75246573(), 0.0), entityBoundingBoxAt);
         doublesArr[i] = pitchRange;
         list3.add(pitchRange[0]);
         list3.add(pitchRange[1]);
      }

      double d5 = d;
      double d6 = d;
      double d7 = 0.0;
      int n2 = -1;
      int n3 = 0;

      for (int j = 0; j < list3.size(); j++) {
         double d8 = (Double)list3.get(j);
         int n4 = 0;

         for (double[] doubles : doublesArr) {
            if (d8 >= doubles[0] && d8 <= doubles[1]) {
               n4++;
            }
         }

         if (n4 > n2 || n4 == n2 && Math.abs(d - d8) < d7) {
            d5 = d8;
            d7 = Math.abs(d - d8);
            n2 = n4;
            n3 = j;
         }
      }

      d7 = 0.0;
      n2 = -1;

      for (int k = 0; k < list3.size(); k++) {
         if (k != n3) {
            double d9 = (Double)list3.get(k);
            if (d9 != d5) {
               int n5 = 0;

               for (double[] doubles2 : doublesArr) {
                  if (d9 >= doubles2[0] && d9 <= doubles2[1]) {
                     n5++;
                  }
               }

               if (n5 > n2 || n5 == n2 && Math.abs(d5 - d9) < d7) {
                  d6 = d9;
                  d7 = Math.abs(d5 - d9);
                  n2 = n5;
                  n3 = k;
               }
            }
         }
      }

      this.overlapPitchRange = new double[]{Math.min(d5, d6), Math.max(d5, d6)};
      this.clampedOverlapPitch = C_45510667.m_07556073(d, this.overlapPitchRange[0], this.overlapPitchRange[1]);
   }

   public static boolean enforceMinimumYawSpan(C_42232651 entity, double[] doubles) {
      double[] yawRange = HitboxAngleUtil.getYawRange(
         new C_94584382(0.0, 0.0, 0.0), EntityBoundsUtil.getEntityBoundingBoxAt(entity, new C_94584382(3.4, 0.0, 0.0), true)
      );
      double shortestAngularDistance = HitboxAngleUtil.getShortestAngularDistance(C_45510667.m_26112402(yawRange[0]), C_45510667.m_26112402(yawRange[1]));
      if (HitboxAngleUtil.getShortestAngularDistance(C_45510667.m_26112402(doubles[0]), C_45510667.m_26112402(doubles[1])) < shortestAngularDistance) {
         double d2 = (doubles[0] + doubles[1]) / 2.0;
         doubles[0] = d2 - shortestAngularDistance / 2.0;
         doubles[1] = d2 + shortestAngularDistance / 2.0;
         return true;
      } else {
         return false;
      }
   }

   public BezierRotationEngine() {
      this.trajectoryPredictor = new TargetTrajectoryPredictor();
      this.curveStepper = new BezierRotationStepper();
      this.reactionTick = 0;
      this.lastReactionResetTick = 0;
      this.lastTarget = null;
      this.lastPredictionSamples = null;
      this.storedVelocityDirection = 0.0;
      this.lastVelocitySign = 0;
      this.ticksSinceDirectionChange = 0;
      this.angularVelocityWindow = new DoubleSampleWindow(4);
      this.forcedTargetPitch = Double.NaN;
      this.smoothedAimOffset = null;
      this.yawNoiseFactor = 0.5;
      this.pitchNoiseFactor = 0.5;
      this.yawOffsetPhase = 0.0F;
      this.pitchOffsetPhase = 0.0F;
      this.minReactionTime = 0;
      this.maxReactionTime = 0;
      this.minLookaheadTicks = 2;
      this.maxLookaheadTicks = 3;
      this.attentionWindow = 3;
      this.minPredictionInaccuracy = 0.0;
      this.maxPredictionInaccuracy = 0.0;
      this.predictionInaccuracySmoothness = 0.05F;
      this.superCorrectionDelay = 0;
      this.superCorrectionProbability = 0.0;
      this.additionalInaccuracy = 0.0;
      this.minOrthogonalScale = 0.0;
      this.maxOrthogonalScale = 0.3;
      this.aimSpeed = 8.0;
      this.preDecelerationFactor = 1.0;
      this.postDecelerationFactor = 1.0;
      this.additionalAccuracy = false;
      this.maxAimpointAngleDiff = 60.0;
      this.maxLookaheadSlopeThreshold = 30.0;
      this.bestVecPitchInterpolation = 0.0;
      this.minRotationOnTarget = 1.0;
      this.maxRotationOnTarget = 1.0;
      this.minYawOffset = -10.0;
      this.maxYawOffset = 10.0;
      this.minPitchOffset = 0.0;
      this.maxPitchOffset = 0.0;
      this.yawOffsetSpeed = 0.05F;
      this.pitchOffsetSpeed = 0.0;
      this.maxOrthogonalMovement = 10.0;
      this.duplicateEndControlPoint = true;
      this.adaptCurveIfNeeded = false;
      this.applyRecordedMouseJitter = false;
      this.lastYawFactor = 0.5;
      this.lastPitchFactor = 0.5;
      this.outOfReachYawTolerance = 15.0;
      this.skipYawOutOfReach = true;
      this.skipPitchOutOfReach = true;
      this.fallbackAimController = new DynamicAimController();
      this.random = new Random();
      this.aimRadiusNoisePhase = 0.0F;
   }

   private RotationKinematicState stepKinematicState(RotationKinematicState rotationKinematicState, C_57778754 player, C_74425583 entity, double d) {
      double additionalInaccuracy2 = this.additionalInaccuracy;
      double d2 = this.maxPredictionInaccuracy;
      AnglePredictionSample[] anglePredictionSamples = this.predictTargetAngles(
         rotationKinematicState, player, entity, this.minPredictionInaccuracy, d2, additionalInaccuracy2
      );
      if (anglePredictionSamples == null) {
         anglePredictionSamples = new AnglePredictionSample[]{
            new AnglePredictionSample(0.0, 0.0, rotationKinematicState.getYaw(), rotationKinematicState.getYaw(), 0),
            new AnglePredictionSample(0.0, 0.0, rotationKinematicState.getYaw(), rotationKinematicState.getYaw(), 0)
         };
         if (this.activeCurve == null || this.activeCurve.getProgress() >= 1.0) {
            this.lastPredictionSamples = anglePredictionSamples;
            this.activeCurve = new BezierCurve2D();
            this.activeCurve.stationary = true;
         }
      }

      double[] doubles = HitboxAngleUtil.normalizeYawInterval(anglePredictionSamples[0].predictedAngle, anglePredictionSamples[1].predictedAngle);
      doubles[0] -= this.additionalInaccuracy;
      doubles[1] += this.additionalInaccuracy;
      boolean flag = enforceMinimumYawSpan(entity, doubles);
      this.yawOffsetPhase = (float)(this.yawOffsetPhase + this.yawOffsetSpeed);
      this.pitchOffsetPhase = (float)(this.pitchOffsetPhase + this.pitchOffsetSpeed);
      if (this.activeCurve != null && !(this.activeCurve.getProgress() >= 1.0) && !(this.random.nextDouble() < 0.01)) {
         double d4 = 1.0 / (this.minLookaheadTicks + 1);
         this.activeCurve.advanceProgress(d4);
      } else {
         this.lastPredictionSamples = anglePredictionSamples;
         double d5 = (this.lastPredictionSamples[0].angularSlope + this.lastPredictionSamples[1].angularSlope) / 2.0;
         double d6 = d5;
         if (d5 == 0.0) {
            d6 = this.random.nextBoolean() ? -1.0 : 1.0;
         }

         int n = d5 < 0.0 ? -1 : (d5 > 0.0 ? 1 : 0);
         if (this.ticksSinceDirectionChange == -1 || (n != this.lastVelocitySign || d5 == 0.0) && this.ticksSinceDirectionChange > 20) {
            this.storedVelocityDirection = d6;
            this.ticksSinceDirectionChange = 0;
         }

         this.lastVelocitySign = n;
         this.buildBezierCurve(rotationKinematicState, player, entity, d5, doubles, this.overlapPitchRange, d, flag);
      }

      this.ticksSinceDirectionChange++;
      double d7 = (this.lastPredictionSamples[0].angularSlope + this.lastPredictionSamples[1].angularSlope) / 2.0;
      BezierCurve2D activeCurve2 = this.activeCurve;
      RotationKinematicState rotationKinematicState2 = this.curveStepper.step(rotationKinematicState, activeCurve2, d7);
      rotationKinematicState2.setTargetYawBounds(doubles);
      return rotationKinematicState2;
   }

   private void truncateAtDistanceInflection(ArrayList list, ArrayList list2) {
      C_94584382 vec = (C_94584382)list.get(0);
      double distance = ((C_94584382)list2.get(0)).m_74339345(vec);
      double d2 = 0.0;
      double d3 = 0.0;
      int n = Math.min(list.size(), list2.size());
      int n2 = 1000;

      for (int i = 1; i < n; i++) {
         if (i == 1) {
            d2 = ((C_94584382)list.get(i)).m_74339345((C_94584382)list2.get(i));
            if (distance == d2) {
               return;
            }

            d3 = d2;
         } else {
            double d4 = ((C_94584382)list.get(i)).m_74339345((C_94584382)list2.get(i));
            if (d2 > distance) {
               if (d4 < d3) {
                  n2 = i;
                  break;
               }
            } else if (d4 > d3) {
               n2 = i;
               break;
            }

            d3 = d4;
         }
      }

      while (list.size() > n2) {
         list.remove(list.size() - 1);
      }

      while (list2.size() > n2) {
         list2.remove(list2.size() - 1);
      }
   }

   private void trySuperCorrection(C_57778754 player, C_74425583 entity) {
      int ticksExisted = player.f_41909716;
      int reactionTick2 = this.reactionTick;
      C_94584382 vec = this.trajectoryPredictor.predictPlayerPosition(player, reactionTick2, ticksExisted);
      int ticksExisted2 = player.f_41909716;
      int reactionTick3 = this.reactionTick;
      C_94584382 vec2 = this.trajectoryPredictor.predictTargetPosition(entity, reactionTick3, ticksExisted2);
      C_94584382 interpolatedPos = player.getInterpolatedPos(1.0F);
      C_94584382 interpolatedPos2 = entity.getInterpolatedPos(1.0F);
      C_94584382 vec3 = vec2.m_70240096(vec);
      C_94584382 vec4 = interpolatedPos2.m_70240096(interpolatedPos);
      double d = C_45510667.m_26112402(Math.atan2(vec3.f_88390642, vec3.f_96140729) / Math.PI * 180.0);
      double d2 = C_45510667.m_26112402(Math.atan2(vec4.f_88390642, vec4.f_96140729) / Math.PI * 180.0);
      if (vec3.m_70240096(vec4).horizontalLength() < 0.2 && HitboxAngleUtil.getShortestAngularDistance(d, d2) < 2.0) {
         this.reactionTick = Math.max(player.f_41909716 - this.superCorrectionDelay, 0);
      }
   }

   public void overrideTargetPitch(double d) {
      this.forcedTargetPitch = d;
      this.activeCurve = null;
   }

   private boolean isYawRangeContained(double[] doubles, double[] doubles2) {
      double d = HitboxAngleUtil.getNormalizedAngleInWrappedRange(doubles2[0], doubles2[1], doubles[0]);
      double d2 = HitboxAngleUtil.getNormalizedAngleInWrappedRange(doubles2[0], doubles2[1], doubles[1]);
      return d >= 0.0 && d <= 1.0 && d2 >= 0.0 && d2 <= 1.0;
   }
}
