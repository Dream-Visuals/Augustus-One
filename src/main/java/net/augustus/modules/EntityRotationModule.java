package net.augustus.modules;

import java.awt.Color;
import java.util.concurrent.ThreadLocalRandom;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventMove;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.MoveListener;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.math.RandomNumberGenerator;
import net.augustus.utils.rotation.MoveFixMode;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;

public abstract class EntityRotationModule extends Module implements MoveListener, MoveInputListener {
   public final RangeSetting yawSpeedInRotationModule;
   public final RangeSetting pitchSpeedInRotationModule;
   public final StringValue rotationModeInEntityRotationModule;
   public final DoubleValue hitBoxPercentageVerticalInEntityRotationModule;
   public final DoubleValue hitBoxPercentageHorizontalInEntityRotationModule;
   public final DoubleValue hitBoxPercentageVerticalInEntityRotationModule1;
   public final DoubleValue hitBoxPercentageHorizontalInEntityRotationModule1;
   public final BooleanValue advancedRotsInRotationModule;
   public final BooleanValue interpolationInRotationModule;
   public final StringValue randomTypeInRotationModule;
   public final StringValue randomizeInRotationModule;
   public final BooleanValue reducedRotateInRotationModule;
   public final DoubleValue reduceRotationPercentageInRotationModule;
   public final BooleanValue smartRotateInRotationModule;
   public final BooleanValue pitchOutliersRotationModule;
   public final RandomizedRangeSettings pitchOutliersAddRotationModule;
   public final RandomizedRangeSettings pitchOutliersDelayRotationModule;
   public final RangeSetting innerRadiusInRotationModule;
   public final DoubleValue bestHitXMinDistInRotationModule;
   public final DoubleValue bestHitYMInDistInRotationModule;
   public final DoubleValue minAbsDistInRotationModule;
   public final DoubleValue maxXAbsDistInRotationModule;
   public final DoubleValue maxYAbsDistInRotationModule;
   public final RangeSetting xRelDistInRotationModule;
   public final RangeSetting yRelDistInRotationModule;
   public final DoubleValue maxRotationAngleInRotationModule;
   public final DoubleValue randomStrengthInRotationModule;
   public final BooleanValue moveFixInRotationModule;
   public final StringValue silentMoveFix;
   public final BooleanValue silentMoveFixIntaveInRotationModule;
   public boolean rotating;
   public boolean firstRotationTick;
   private final RotationUtil rotationUtil;

   public EntityRotationModule(String str, String str2, Color color2, Categorys categorys2) {
      super(str, str2, color2, categorys2);
      RangeSetting rangeSetting = new RangeSetting(this, "YawSpeedInRotationModule", 30.0, 50.0, 0.0, 180.0, 0);
      String str3 = "MaxYawSpeed";
      this.yawSpeedInRotationModule = rangeSetting.withBoundNames("MinYawSpeed", str3);
      RangeSetting rangeSetting2 = new RangeSetting(this, "PitchSpeedInRotationModule", 30.0, 50.0, 0.0, 180.0, 0);
      String str5 = "MaxPitchSpeed";
      this.pitchSpeedInRotationModule = rangeSetting2.withBoundNames("MinPitchSpeed", str5);
      this.rotationModeInEntityRotationModule = (StringValue)new StringValue(
            this, "RotationModeInEntityRotationModule", "BestHitVec", new String[]{"Head", "BestHitVec", "NearestHitVec"}
         )
         .withDisplayName("RotationMode");
      this.hitBoxPercentageVerticalInEntityRotationModule = new DoubleValue(this, "HitBoxPercentageVerticalInEntityRotationModule", 100.0, 1.0, 100.0, 0)
         .named("HitBoxPercentageVertical");
      this.hitBoxPercentageHorizontalInEntityRotationModule = new DoubleValue(this, "HitBoxPercentageHorizontalInEntityRotationModule", 100.0, 1.0, 100.0, 0)
         .named("HitBoxPercentageHorizontal");
      this.hitBoxPercentageVerticalInEntityRotationModule1 = new DoubleValue(this, "HitBoxPercentageVerticalInEntityRotationModule1", 100.0, 1.0, 100.0, 0)
         .named("HitBoxPercentageVertical");
      this.hitBoxPercentageHorizontalInEntityRotationModule1 = new DoubleValue(this, "HitBoxPercentageHorizontalInEntityRotationModule1", 100.0, 1.0, 100.0, 0)
         .named("HitBoxPercentageHorizontal");
      this.advancedRotsInRotationModule = (BooleanValue)new BooleanValue(this, "AdvancedRotsInRotationModule", true).withDisplayName("AdvancedRots");
      this.interpolationInRotationModule = (BooleanValue)new BooleanValue(this, "InterpolationInRotationModule", false).withDisplayName("Interpolation");
      this.randomTypeInRotationModule = (StringValue)new StringValue(
            this, "RandomTypeInRotationModule", "SecureRandom", new String[]{"Random", "SecureRandom", "Gaussian", "Intave"}
         )
         .withDisplayName("RandomType");
      this.randomizeInRotationModule = (StringValue)new StringValue(
            this, "RandomizeInRotationModule", "OnlyRotation", new String[]{"None", "Basic", "Doubled", "OnlyRotation", "Advanced"}
         )
         .withDisplayName("Randomize");
      this.reducedRotateInRotationModule = (BooleanValue)((BooleanValue)new BooleanValue(this, "ReducedRotateInRotationModule", false)
            .withDisplayName("ReducedRotate"))
         .withVisibility(() -> this.isReducedRotateVisible());
      this.reduceRotationPercentageInRotationModule = new DoubleValue(this, "ReduceRotationPercentageInRotationModule", 100.0, 0.0, 100.0, 0)
         .named("ReduceRotationPercentage")
         .visibleWhen(() -> this.isReduceRotationPercentageVisible());
      this.smartRotateInRotationModule = (BooleanValue)((BooleanValue)new BooleanValue(this, "SmartRotateInRotationModule", false)
            .withDisplayName("SmartRotate"))
         .withVisibility(() -> this.isSmartRotateVisible());
      this.pitchOutliersRotationModule = (BooleanValue)((BooleanValue)new BooleanValue(this, "PitchOutliersRotationModule", false)
            .withDisplayName("PitchOutliers"))
         .withVisibility(() -> this.isPitchOutliersVisible());
      this.pitchOutliersAddRotationModule = (RandomizedRangeSettings)((RandomizedRangeSettings)new RandomizedRangeSettings(
               this, "PitchOutliersAddRotationModule", 4.0, 10.0, 0.0, 20.0, 2
            )
            .withDisplayNamePrefix("PitchOutliersAdd"))
         .withVisibility(() -> this.isPitchOutliersAddVisible());
      this.pitchOutliersDelayRotationModule = (RandomizedRangeSettings)((RandomizedRangeSettings)new RandomizedRangeSettings(
               this, "PitchOutliersDelayRotationModule", 15.0, 20.0, 1.0, 40.0, 0
            )
            .withoutNotInARow()
            .withDisplayNamePrefix("PitchOutliersDelay"))
         .withVisibility(() -> this.isPitchOutliersDelayVisible());
      RangeSetting rangeSetting3 = new RangeSetting(this, "InnerRadiusInRotationModule", "RadiusInRotationModule", 4.0, 9.0, 0.0, 15.0, 2);
      String str22 = "Radius";
      RangeSetting rangeSetting4 = rangeSetting3.withBoundNames("InnerRadius", str22);
      SettingVisibilityCondition condition7 = () -> this.randomizeInRotationModule.getSelectedValue().equals("Advanced");
      this.innerRadiusInRotationModule = rangeSetting4.visibleWhen(condition7);
      this.bestHitXMinDistInRotationModule = new DoubleValue(this, "BestHitXMinDistInRotationModule", 2.0, 0.0, 10.0, 2)
         .named("BestHitXMinDist")
         .visibleWhen(() -> this.isBestHitXMinDistVisible());
      this.bestHitYMInDistInRotationModule = new DoubleValue(this, "BestHitYMInDistInRotationModule", 2.0, 0.0, 10.0, 2)
         .named("BestHitYMInDist")
         .visibleWhen(() -> this.isBestHitYMinDistVisible());
      this.minAbsDistInRotationModule = new DoubleValue(this, "MinAbsDistInRotationModule", 0.5, 0.0, 10.0, 2)
         .named("MinAbsDist")
         .visibleWhen(() -> this.isMinAbsDistVisible());
      this.maxXAbsDistInRotationModule = new DoubleValue(this, "MaxXAbsDistInRotationModule", 5.0, 0.0, 20.0, 2)
         .named("MaxXAbsDist")
         .visibleWhen(() -> this.isMaxXAbsDistVisible());
      this.maxYAbsDistInRotationModule = new DoubleValue(this, "MaxYAbsDistInRotationModule", 20.0, 0.0, 20.0, 2)
         .named("MaxYAbsDist")
         .visibleWhen(() -> this.isMaxYAbsDistVisible());
      RangeSetting rangeSetting5 = new RangeSetting(this, "XRelDistInRotationModule", 0.5, 10.0, 0.0, 20.0, 2);
      String str29 = "MaxXRelDist";
      this.xRelDistInRotationModule = rangeSetting5.withBoundNames("MinXRelDist", str29).visibleWhen(() -> this.isXRelDistVisible());
      RangeSetting rangeSetting7 = new RangeSetting(this, "YRelDistInRotationModule", 0.5, 10.0, 0.0, 20.0, 2);
      String str31 = "MaxYRelDist";
      RangeSetting rangeSetting8 = rangeSetting7.withBoundNames("MinYRelDist", str31);
      SettingVisibilityCondition condition14 = () -> this.randomizeInRotationModule.getSelectedValue().equals("Advanced");
      this.yRelDistInRotationModule = rangeSetting8.visibleWhen(condition14);
      this.maxRotationAngleInRotationModule = new DoubleValue(this, "MaxRotationAngleInRotationModule", 90.0, 0.0, 180.0, 0)
         .named("MaxRotationAngle")
         .visibleWhen(() -> this.isMaxRotationAngleVisible());
      this.randomStrengthInRotationModule = new DoubleValue(this, "RandomStrengthInRotationModule", 1.25, 0.01, 5.0, 2)
         .named("RandomStrength")
         .visibleWhen(() -> this.isRandomStrengthVisible());
      this.moveFixInRotationModule = (BooleanValue)new BooleanValue(this, "MoveFixInRotationModule", true).withDisplayName("MoveFix");
      this.silentMoveFix = (StringValue)new StringValue(this, "SilentMoveFix", "Default", new String[]{"None", "Default", "Advanced"})
         .withDisplayName("SilentMoveFix");
      this.silentMoveFixIntaveInRotationModule = (BooleanValue)new BooleanValue(this, "SilentMoveFixIntaveInRotationModule", true)
         .withDisplayName("SilentMoveFixIntave");
      this.rotating = false;
      this.firstRotationTick = true;
      this.rotationUtil = new RotationUtil();
   }

   @Override
   public void onEnable() {
      this.rotationUtil.generateDeltaCandidates((float)this.innerRadiusInRotationModule.getMaxValue(), 1000);
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(28);
      this.toggleEventSubscription(21);
   }

   public EntityRotationModule(String str, String str2, boolean flag, Color color2, Categorys categorys2) {
      super(str, str2, flag, color2, categorys2);
      RangeSetting rangeSetting = new RangeSetting(this, "YawSpeedInRotationModule", 30.0, 50.0, 0.0, 180.0, 0);
      String str3 = "MaxYawSpeed";
      this.yawSpeedInRotationModule = rangeSetting.withBoundNames("MinYawSpeed", str3);
      RangeSetting rangeSetting2 = new RangeSetting(this, "PitchSpeedInRotationModule", 30.0, 50.0, 0.0, 180.0, 0);
      String str5 = "MaxPitchSpeed";
      this.pitchSpeedInRotationModule = rangeSetting2.withBoundNames("MinPitchSpeed", str5);
      this.rotationModeInEntityRotationModule = (StringValue)new StringValue(
            this, "RotationModeInEntityRotationModule", "BestHitVec", new String[]{"Head", "BestHitVec", "NearestHitVec"}
         )
         .withDisplayName("RotationMode");
      DoubleValue doubleSetting = new DoubleValue(this, "HitBoxPercentageVerticalInEntityRotationModule", 100.0, 1.0, 100.0, 0);
      this.hitBoxPercentageVerticalInEntityRotationModule = doubleSetting.named("HitBoxPercentageVertical");
      doubleSetting = new DoubleValue(this, "HitBoxPercentageHorizontalInEntityRotationModule", 100.0, 1.0, 100.0, 0);
      this.hitBoxPercentageHorizontalInEntityRotationModule = doubleSetting.named("HitBoxPercentageHorizontal");
      doubleSetting = new DoubleValue(this, "HitBoxPercentageVerticalInEntityRotationModule1", 100.0, 1.0, 100.0, 0);
      this.hitBoxPercentageVerticalInEntityRotationModule1 = doubleSetting.named("HitBoxPercentageVertical");
      doubleSetting = new DoubleValue(this, "HitBoxPercentageHorizontalInEntityRotationModule1", 100.0, 1.0, 100.0, 0);
      this.hitBoxPercentageHorizontalInEntityRotationModule1 = doubleSetting.named("HitBoxPercentageHorizontal");
      this.advancedRotsInRotationModule = (BooleanValue)new BooleanValue(this, "AdvancedRotsInRotationModule", true).withDisplayName("AdvancedRots");
      this.interpolationInRotationModule = (BooleanValue)new BooleanValue(this, "InterpolationInRotationModule", false).withDisplayName("Interpolation");
      this.randomTypeInRotationModule = (StringValue)new StringValue(
            this, "RandomTypeInRotationModule", "SecureRandom", new String[]{"Random", "SecureRandom", "Gaussian", "Intave"}
         )
         .withDisplayName("RandomType");
      this.randomizeInRotationModule = (StringValue)new StringValue(
            this, "RandomizeInRotationModule", "OnlyRotation", new String[]{"None", "Basic", "Doubled", "OnlyRotation", "Advanced"}
         )
         .withDisplayName("Randomize");
      this.reducedRotateInRotationModule = (BooleanValue)((BooleanValue)new BooleanValue(this, "ReducedRotateInRotationModule", false)
            .withDisplayName("ReducedRotate"))
         .withVisibility(() -> this.isReducedRotateVisible());
      doubleSetting = new DoubleValue(this, "ReduceRotationPercentageInRotationModule", 100.0, 0.0, 100.0, 0);
      doubleSetting = doubleSetting.named("ReduceRotationPercentage");
      this.reduceRotationPercentageInRotationModule = doubleSetting.visibleWhen(() -> this.isReduceRotationPercentageVisible());
      this.smartRotateInRotationModule = (BooleanValue)((BooleanValue)new BooleanValue(this, "SmartRotateInRotationModule", false)
            .withDisplayName("SmartRotate"))
         .withVisibility(() -> this.isSmartRotateVisible());
      this.pitchOutliersRotationModule = (BooleanValue)((BooleanValue)new BooleanValue(this, "PitchOutliersRotationModule", false)
            .withDisplayName("PitchOutliers"))
         .withVisibility(() -> this.isPitchOutliersVisible());
      this.pitchOutliersAddRotationModule = (RandomizedRangeSettings)((RandomizedRangeSettings)new RandomizedRangeSettings(
               this, "PitchOutliersAddRotationModule", 4.0, 10.0, 0.0, 20.0, 2
            )
            .withDisplayNamePrefix("PitchOutliersAdd"))
         .withVisibility(() -> this.isPitchOutliersAddVisible());
      this.pitchOutliersDelayRotationModule = (RandomizedRangeSettings)((RandomizedRangeSettings)new RandomizedRangeSettings(
               this, "PitchOutliersDelayRotationModule", 15.0, 20.0, 1.0, 40.0, 0
            )
            .withoutNotInARow()
            .withDisplayNamePrefix("PitchOutliersDelay"))
         .withVisibility(() -> this.isPitchOutliersDelayVisible());
      RangeSetting rangeSetting3 = new RangeSetting(this, "InnerRadiusInRotationModule", "RadiusInRotationModule", 4.0, 9.0, 0.0, 15.0, 2);
      String str22 = "Radius";
      RangeSetting rangeSetting4 = rangeSetting3.withBoundNames("InnerRadius", str22);
      SettingVisibilityCondition condition7 = () -> this.randomizeInRotationModule.getSelectedValue().equals("Advanced");
      this.innerRadiusInRotationModule = rangeSetting4.visibleWhen(condition7);
      this.bestHitXMinDistInRotationModule = new DoubleValue(this, "BestHitXMinDistInRotationModule", 2.0, 0.0, 10.0, 2)
         .named("BestHitXMinDist")
         .visibleWhen(() -> this.isBestHitXMinDistVisible());
      this.bestHitYMInDistInRotationModule = new DoubleValue(this, "BestHitYMInDistInRotationModule", 2.0, 0.0, 10.0, 2)
         .named("BestHitYMInDist")
         .visibleWhen(() -> this.isBestHitYMinDistVisible());
      this.minAbsDistInRotationModule = new DoubleValue(this, "MinAbsDistInRotationModule", 0.5, 0.0, 10.0, 2)
         .named("MinAbsDist")
         .visibleWhen(() -> this.isMinAbsDistVisible());
      this.maxXAbsDistInRotationModule = new DoubleValue(this, "MaxXAbsDistInRotationModule", 5.0, 0.0, 20.0, 2)
         .named("MaxXAbsDist")
         .visibleWhen(() -> this.isMaxXAbsDistVisible());
      this.maxYAbsDistInRotationModule = new DoubleValue(this, "MaxYAbsDistInRotationModule", 20.0, 0.0, 20.0, 2)
         .named("MaxYAbsDist")
         .visibleWhen(() -> this.isMaxYAbsDistVisible());
      RangeSetting rangeSetting5 = new RangeSetting(this, "XRelDistInRotationModule", 0.5, 10.0, 0.0, 20.0, 2);
      String str29 = "MaxXRelDist";
      this.xRelDistInRotationModule = rangeSetting5.withBoundNames("MinXRelDist", str29).visibleWhen(() -> this.isXRelDistVisible());
      RangeSetting rangeSetting7 = new RangeSetting(this, "YRelDistInRotationModule", 0.5, 10.0, 0.0, 20.0, 2);
      String str31 = "MaxYRelDist";
      RangeSetting rangeSetting8 = rangeSetting7.withBoundNames("MinYRelDist", str31);
      SettingVisibilityCondition condition14 = () -> this.randomizeInRotationModule.getSelectedValue().equals("Advanced");
      this.yRelDistInRotationModule = rangeSetting8.visibleWhen(condition14);
      this.maxRotationAngleInRotationModule = new DoubleValue(this, "MaxRotationAngleInRotationModule", 90.0, 0.0, 180.0, 0)
         .named("MaxRotationAngle")
         .visibleWhen(() -> this.isMaxRotationAngleVisible());
      this.randomStrengthInRotationModule = new DoubleValue(this, "RandomStrengthInRotationModule", 1.25, 0.01, 5.0, 2)
         .named("RandomStrength")
         .visibleWhen(() -> this.isRandomStrengthVisible());
      this.moveFixInRotationModule = (BooleanValue)new BooleanValue(this, "MoveFixInRotationModule", true).withDisplayName("MoveFix");
      this.silentMoveFix = (StringValue)new StringValue(this, "SilentMoveFix", "Default", new String[]{"None", "Default", "Advanced"})
         .withDisplayName("SilentMoveFix");
      this.silentMoveFixIntaveInRotationModule = (BooleanValue)new BooleanValue(this, "SilentMoveFixIntaveInRotationModule", true)
         .withDisplayName("SilentMoveFixIntave");
      this.rotating = false;
      this.firstRotationTick = true;
      this.rotationUtil = new RotationUtil();
   }

   public Rotation calculateRotationToEntity(C_42232651 entity) {
      C_94584382 targetHitVec = this.getTargetHitVec(entity);
      if (targetHitVec != null) {
         double zCoord = targetHitVec.f_88390642;
         double yCoord = targetHitVec.f_95060918;
         return this.calculateRotationToPos(targetHitVec.f_96140729, yCoord, zCoord);
      } else {
         return null;
      }
   }

   public Rotation calculateInterpolatedRotationToEntity(C_42232651 entity, float f) {
      C_94584382 vec = this.getInterpolatedTargetHitVec(entity, f, ClientManagers.rotationController.getPreviousRotation());
      if (vec != null) {
         double zCoord = vec.f_88390642;
         double yCoord = vec.f_95060918;
         return this.calculateInterpolatedRotationToPos(vec.f_96140729, yCoord, zCoord, f);
      } else {
         return null;
      }
   }

   public Rotation calculateSmoothRotationToEntity(C_42232651 entity, Rotation rotation, float f, float f2, float f3) {
      C_94584382 vec = this.getInterpolatedTargetHitVec(entity, f, rotation);
      if (vec != null) {
         double zCoord = vec.f_88390642;
         double yCoord = vec.f_95060918;
         return this.calculateSmoothRotationToEntityPos(entity, vec.f_96140729, yCoord, zCoord, rotation, f2, f3, f);
      } else {
         return null;
      }
   }

   private C_94584382 getTargetHitVec(C_42232651 entity) {
      C_94584382 vec = null;
      String str = this.rotationModeInEntityRotationModule.getSelectedValue();
      switch (str) {
         case "Head":
            vec = new C_94584382(entity.f_78826675, entity.f_31030949 + entity.m_75246573(), entity.f_97691941);
            break;
         case "BestHitVec":
            vec = RotationUtil.getBestHitVec(
               entity,
               (int)this.hitBoxPercentageVerticalInEntityRotationModule.getValue(),
               (int)this.hitBoxPercentageHorizontalInEntityRotationModule.getValue()
            );
            break;
         case "NearestHitVec":
            vec = RotationUtil.getNearestLookPointOnEntity(
               entity,
               (int)this.hitBoxPercentageVerticalInEntityRotationModule1.getValue(),
               (int)this.hitBoxPercentageHorizontalInEntityRotationModule1.getValue(),
               ClientManagers.rotationController.getPreviousRotation()
            );
      }

      return vec;
   }

   private C_94584382 getInterpolatedTargetHitVec(C_42232651 entity, float f, Rotation rotation) {
      C_94584382 vec = null;
      String str = this.rotationModeInEntityRotationModule.getSelectedValue();
      switch (str) {
         case "Head":
            vec = new C_94584382(
               entity.f_09368719 + (entity.f_78826675 - entity.f_09368719) * mc.getTimer().f_09102819,
               entity.f_93723721 + (entity.f_31030949 - entity.f_93723721) * mc.getTimer().f_09102819 + entity.m_75246573(),
               entity.f_84066837 + (entity.f_97691941 - entity.f_84066837) * mc.getTimer().f_09102819
            );
            break;
         case "BestHitVec":
            vec = RotationUtil.getInterpolatedBestHitVec(
               entity,
               f,
               (int)this.hitBoxPercentageVerticalInEntityRotationModule.getValue(),
               (int)this.hitBoxPercentageHorizontalInEntityRotationModule.getValue()
            );
            break;
         case "NearestHitVec":
            vec = RotationUtil.getInterpolatedNearestLookPoint(
               entity,
               f,
               (int)this.hitBoxPercentageVerticalInEntityRotationModule1.getValue(),
               (int)this.hitBoxPercentageHorizontalInEntityRotationModule1.getValue(),
               rotation
            );
      }

      return vec;
   }

   public Rotation applyRotation(float[] floats) {
      return this.applyRotation(floats[0], floats[1]);
   }

   public Rotation applyRotation(Rotation rotation) {
      float pitch = rotation.pitch;
      return this.applyRotation(rotation.yaw, pitch);
   }

   public Rotation calculateRotationToVec(C_94584382 vec) {
      double zCoord = vec.f_88390642;
      double yCoord = vec.f_95060918;
      return this.calculateRotationToPos(vec.f_96140729, yCoord, zCoord);
   }

   public Rotation calculateRotationToPos(double d, double d2, double d3) {
      double d4 = d - mc.f_28396371.f_78826675;
      double d5 = d2 - (mc.f_28396371.f_31030949 + mc.f_28396371.m_75246573());
      double d6 = d3 - mc.f_28396371.f_97691941;
      return this.applyRotation(
         (float)(C_45510667.m_25598974(d6, d4) * 180.0 / Math.PI - 90.0),
         (float)(-(C_45510667.m_25598974(d5, C_45510667.m_14578936(d4 * d4 + d6 * d6)) * 180.0 / Math.PI))
      );
   }

   public Rotation calculateSmoothRotationToEntityPos(C_42232651 entity, double d, double d2, double d3, Rotation rotation, float f, float f2, float f3) {
      double d4 = mc.f_28396371.f_09368719 + (mc.f_28396371.f_78826675 - mc.f_28396371.f_09368719) * f3;
      double d5 = mc.f_28396371.f_93723721 + (mc.f_28396371.f_31030949 - mc.f_28396371.f_93723721) * f3;
      double d6 = mc.f_28396371.f_84066837 + (mc.f_28396371.f_97691941 - mc.f_28396371.f_84066837) * f3;
      double d7 = d - d4;
      double d8 = d2 - (d5 + mc.f_28396371.m_75246573());
      double d9 = d3 - d6;
      return this.computeSmoothedRotation(
         entity,
         (float)(C_45510667.m_25598974(d9, d7) * 180.0 / Math.PI - 90.0),
         (float)(-(C_45510667.m_25598974(d8, C_45510667.m_14578936(d7 * d7 + d9 * d9)) * 180.0 / Math.PI)),
         rotation,
         f,
         f2
      );
   }

   public Rotation calculateInterpolatedRotationToPos(double d, double d2, double d3, float f) {
      double d4 = mc.f_28396371.f_09368719 + (mc.f_28396371.f_78826675 - mc.f_28396371.f_09368719) * f;
      double d5 = mc.f_28396371.f_93723721 + (mc.f_28396371.f_31030949 - mc.f_28396371.f_93723721) * f;
      double d6 = mc.f_28396371.f_84066837 + (mc.f_28396371.f_97691941 - mc.f_28396371.f_84066837) * f;
      double d7 = d - d4;
      double d8 = d2 - (d5 + mc.f_28396371.m_75246573());
      double d9 = d3 - d6;
      return this.applyRotation(
         (float)(C_45510667.m_25598974(d9, d7) * 180.0 / Math.PI - 90.0),
         (float)(-(C_45510667.m_25598974(d8, C_45510667.m_14578936(d7 * d7 + d9 * d9)) * 180.0 / Math.PI))
      );
   }

   public Rotation applyRotation(float f, float f2) {
      Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
      return this.applyRotationWithRandomSpeed((C_74425583)null, f, f2, previousRotation);
   }

   public Rotation applyRotationWithRandomSpeed(C_74425583 entity, float f, float f2, Rotation rotation) {
      RandomNumberGenerator instance = DefaultRandomGenerator.instance;
      double minValue = this.yawSpeedInRotationModule.getMinValue();
      float f3 = instance.nextSecureFloat(minValue, this.yawSpeedInRotationModule.getMaxValue());
      instance = DefaultRandomGenerator.instance;
      minValue = this.pitchSpeedInRotationModule.getMinValue();
      return this.computeSmoothedRotation(entity, f, f2, rotation, f3, instance.nextSecureFloat(minValue, this.pitchSpeedInRotationModule.getMaxValue()));
   }

   public Rotation computeSmoothedRotation(C_42232651 entity, float f, float f2, Rotation rotation, float f3, float f4) {
      float f5;
      float f6;
      if (this.interpolationInRotationModule.getValue()) {
         f5 = RotationUtil.interpolateAngleIfLarge(rotation.yaw, f, f3 / 180.0F);
         f6 = RotationUtil.interpolateAngleIfLarge(rotation.pitch, f2, f4 / 180.0F);
      } else {
         f5 = RotationUtil.updateAngle(rotation.yaw, f, f3);
         f6 = RotationUtil.updateAngle(rotation.pitch, f2, f4);
      }

      String str = this.randomizeInRotationModule.getSelectedValue();
      switch (str) {
         case "Basic":
            f5 += this.computeRandomOffset(f6);
            f6 += this.computeRandomOffset(f5);
            break;
         case "OnlyRotation":
            double d = C_45510667.m_83449261(f - rotation.yaw);
            double d2 = C_45510667.m_83449261(f2 - rotation.pitch);
            if (!(-f3 <= d) || !(d <= f3) || !(-f4 <= d2) || !(d2 <= f4)) {
               f5 += this.computeRandomOffset(f6);
               f6 += this.computeRandomOffset(f5);
            }
            break;
         case "Doubled":
            float f7 = this.computeRandomOffset(f6);
            float f8 = this.computeRandomOffset(f6);
            float f9 = this.computeRandomOffset(f6);
            float f10 = this.computeRandomOffset(f6);
            float f11 = this.computeRandomOffset(f5);
            float f12 = this.computeRandomOffset(f5);
            float f13 = this.computeRandomOffset(f5);
            float f14 = this.computeRandomOffset(f5);
            RandomNumberGenerator instance = DefaultRandomGenerator.instance;
            double d3 = Math.max(f7, f8);
            double d4 = Math.min(f7, f8);
            f5 += instance.nextSecureFloat(d4, d3);
            instance = DefaultRandomGenerator.instance;
            double d5 = Math.max(f9, f10);
            double d6 = Math.min(f9, f10);
            f5 += instance.nextSecureFloat(d6, d5);
            instance = DefaultRandomGenerator.instance;
            double d7 = Math.max(f11, f12);
            double d8 = Math.min(f11, f12);
            f6 += instance.nextSecureFloat(d8, d7);
            instance = DefaultRandomGenerator.instance;
            double d9 = Math.max(f13, f14);
            double d10 = Math.min(f13, f14);
            f6 += instance.nextSecureFloat(d10, d9);
            break;
         case "Advanced":
            if (entity instanceof C_74425583) {
               RotationUtil rotationUtil2 = this.rotationUtil;
               boolean firstRotationTick2 = this.firstRotationTick;
               C_74425583 entity2 = (C_74425583)entity;
               float yaw = rotation.yaw;
               float pitch = rotation.pitch;
               String selectedValue2 = this.randomTypeInRotationModule.getSelectedValue();
               double value = this.reduceRotationPercentageInRotationModule.getValue();
               boolean value2 = this.reducedRotateInRotationModule.getValue();
               boolean value3 = this.pitchOutliersRotationModule.getValue();
               RandomizedRangeSettings randomizedRangeSettings = this.pitchOutliersAddRotationModule;
               RandomizedRangeSettings randomizedRangeSettings2 = this.pitchOutliersDelayRotationModule;
               double d11 = ClientManagers.moduleManager.range.isToggled() ? ClientManagers.moduleManager.range.getCurrentRange() : 3.0;
               boolean value4 = this.smartRotateInRotationModule.getValue();
               float value5 = (float)this.maxXAbsDistInRotationModule.getValue();
               float value6 = (float)this.maxYAbsDistInRotationModule.getValue();
               float value7 = (float)this.minAbsDistInRotationModule.getValue();
               float minValue = (float)this.xRelDistInRotationModule.getMinValue();
               Rotation rotation2 = rotationUtil2.computeAdvancedRotation(
                  firstRotationTick2,
                  entity2,
                  f5,
                  f6,
                  yaw,
                  pitch,
                  selectedValue2,
                  f,
                  f2,
                  value,
                  value2,
                  value3,
                  randomizedRangeSettings,
                  randomizedRangeSettings2,
                  d11,
                  value4,
                  value5,
                  value6,
                  value7,
                  minValue,
                  (float)this.yRelDistInRotationModule.getMinValue(),
                  (float)this.xRelDistInRotationModule.getMaxValue(),
                  (float)this.yRelDistInRotationModule.getMaxValue(),
                  (float)this.maxRotationAngleInRotationModule.getValue(),
                  (float)this.innerRadiusInRotationModule.getMinValue(),
                  (float)this.bestHitXMinDistInRotationModule.getValue(),
                  (float)this.bestHitYMInDistInRotationModule.getValue()
               );
               this.firstRotationTick = false;
               f5 = rotation2.yaw;
               f6 = rotation2.pitch;
            }
      }

      if (this.advancedRotsInRotationModule.getValue()) {
         f6 = (float)(f6 + Math.sin(0.06981317007977318 * (RotationUtil.updateAngle(rotation.yaw, f, 180.0F) - f5)) * 8.0);
      }

      return RotationUtil.applyGcdFix(f5, f6, rotation.yaw, rotation.pitch);
   }

   private float computeRandomOffset(float f) {
      double value = this.randomStrengthInRotationModule.getValue();
      String str = this.randomTypeInRotationModule.getSelectedValue();
      switch (str) {
         case "Random":
            double d = -value;
            return DefaultRandomGenerator.instance.nextFloat(d, value);
         case "Gaussian":
            return (float)(ThreadLocalRandom.current().nextGaussian() * value);
         case "SecureRandom":
            double d2 = -value;
            return DefaultRandomGenerator.instance.nextSecureFloat(d2, value);
         case "Intave":
            double d3 = 2.0;
            double d4 = 1.0;
            return (float)((float)(DefaultRandomGenerator.instance.nextSecureFloat(d4, d3) * value) * Math.sin(f * Math.PI));
         default:
            return 1.0F;
      }
   }

   @Override
   public void onMoveFlying(EventMove event) {
      if (this.rotating && !this.moveFixInRotationModule.getValue()) {
         event.setYaw(Augustus.getInstance().getYawPitchHelper().realYaw);
      }
   }

   @Override
   public void onJumpMove(EventMove event) {
      if (this.rotating && !this.moveFixInRotationModule.getValue()) {
         event.setYaw(Augustus.getInstance().getYawPitchHelper().realYaw);
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.rotating
         && this.moveFixInRotationModule.getValue()
         && !this.silentMoveFix.getSelectedValue().equals("None")
         && ClientManagers.rotationController.isOwnedBy(this)) {
         if (this.silentMoveFix.getSelectedValue().equals("Advanced")) {
            event.setMoveFixMode(MoveFixMode.ADVANCED);
         } else {
            event.setMoveFixMode(MoveFixMode.DEFAULT);
         }

         if (this.silentMoveFixIntaveInRotationModule.getValue()) {
            event.setPreventInstantReverse(true);
         }
      }
   }

   public void initVisibilityConditions() {
      DoubleValue doubleSetting = this.hitBoxPercentageHorizontalInEntityRotationModule;
      doubleSetting.visibleWhen(() -> this.isBestHitHorizontalVisible());
      doubleSetting = this.hitBoxPercentageVerticalInEntityRotationModule;
      doubleSetting.visibleWhen(() -> this.isBestHitVerticalVisible());
      doubleSetting = this.hitBoxPercentageHorizontalInEntityRotationModule1;
      doubleSetting.visibleWhen(() -> this.isNearestHitHorizontalVisible());
      doubleSetting = this.hitBoxPercentageVerticalInEntityRotationModule1;
      doubleSetting.visibleWhen(() -> this.isNearestHitVerticalVisible());
      this.silentMoveFix.withVisibility(() -> this.isSilentMoveFixVisible());
      BooleanValue booleanValue = this.silentMoveFixIntaveInRotationModule;
      SettingVisibilityCondition condition6 = () -> this.silentMoveFix.isVisible() && !this.silentMoveFix.getSelectedValue().equals("None");
      booleanValue.withVisibility(condition6);
   }

   private boolean isSilentMoveFixVisible() {
      return this.moveFixInRotationModule.getValue() && this.moveFixInRotationModule.isVisible();
   }

   private boolean isNearestHitVerticalVisible() {
      return this.rotationModeInEntityRotationModule.getSelectedValue().equalsIgnoreCase("NearestHitVec");
   }

   private boolean isNearestHitHorizontalVisible() {
      return this.rotationModeInEntityRotationModule.getSelectedValue().equalsIgnoreCase("NearestHitVec");
   }

   private boolean isBestHitVerticalVisible() {
      return this.rotationModeInEntityRotationModule.getSelectedValue().equalsIgnoreCase("BestHitVec");
   }

   private boolean isBestHitHorizontalVisible() {
      return this.rotationModeInEntityRotationModule.getSelectedValue().equalsIgnoreCase("BestHitVec");
   }

   private boolean isRandomStrengthVisible() {
      return !this.randomizeInRotationModule.getSelectedValue().equals("Advanced") && !this.randomizeInRotationModule.getSelectedValue().equals("None");
   }

   private boolean isMaxRotationAngleVisible() {
      return this.randomizeInRotationModule.getSelectedValue().equals("Advanced");
   }

   private boolean isXRelDistVisible() {
      return this.randomizeInRotationModule.getSelectedValue().equals("Advanced");
   }

   private boolean isMaxYAbsDistVisible() {
      return this.randomizeInRotationModule.getSelectedValue().equals("Advanced");
   }

   private boolean isMaxXAbsDistVisible() {
      return this.randomizeInRotationModule.getSelectedValue().equals("Advanced");
   }

   private boolean isMinAbsDistVisible() {
      return this.randomizeInRotationModule.getSelectedValue().equals("Advanced");
   }

   private boolean isBestHitYMinDistVisible() {
      return this.randomizeInRotationModule.getSelectedValue().equals("Advanced");
   }

   private boolean isBestHitXMinDistVisible() {
      return this.randomizeInRotationModule.getSelectedValue().equals("Advanced");
   }

   private boolean isPitchOutliersDelayVisible() {
      return this.randomizeInRotationModule.getSelectedValue().equals("Advanced") && this.pitchOutliersRotationModule.getValue();
   }

   private boolean isPitchOutliersAddVisible() {
      return this.randomizeInRotationModule.getSelectedValue().equals("Advanced") && this.pitchOutliersRotationModule.getValue();
   }

   private boolean isPitchOutliersVisible() {
      return this.randomizeInRotationModule.getSelectedValue().equals("Advanced");
   }

   private boolean isSmartRotateVisible() {
      return this.randomizeInRotationModule.getSelectedValue().equals("Advanced");
   }

   private boolean isReduceRotationPercentageVisible() {
      return this.randomizeInRotationModule.getSelectedValue().equals("Advanced") && this.reducedRotateInRotationModule.getValue();
   }

   private boolean isReducedRotateVisible() {
      return this.randomizeInRotationModule.getSelectedValue().equals("Advanced");
   }
}
