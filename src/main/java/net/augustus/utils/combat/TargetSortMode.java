package net.augustus.utils.combat;

import java.util.function.ToDoubleFunction;
import net.augustus.settings.EnumSettingOption;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.target.TargetPriorityMetrics;
import net.augustus.utils.target.TargetSortEvaluator;
import net.minecraft.unmapped.C_42232651;

public enum TargetSortMode implements EnumSettingOption {
   FOV("Fov", (rotation, entity, d, flag) -> createFovKey(rotation, entity, d, flag)),
   SHORT_AIM("ShortAim", (rotation, entity, d, flag) -> createShortAimKey(rotation, entity, d, flag)),
   SHORT_AIM_SWITCH("ShortAimSwitch", (rotation, entity, d, flag) -> obj -> scoreShortAimSwitch(rotation, d, (C_42232651)obj)),
   ULTIMATE_TARGET("UltimateTarget", (rotation, entity, d, flag) -> createUltimateTargetKey(rotation, entity, d, flag)),
   SINGLE_TARGET("SingleTarget", (rotation, entity, d, flag) -> createSingleTargetKey(rotation, entity, d, flag)),
   HEALTH("Health", (rotation, entity, d, flag) -> obj -> TargetPriorityMetrics.healthScore((C_42232651)obj)),
   DISTANCE("Distance", (rotation, entity, d, flag) -> createDistanceKey(rotation, entity, d, flag));

   public final TargetSortEvaluator evaluator;
   public final String displayName;

   @Override
   public String getDisplayName() {
      return this.displayName;
   }

   private static double scoreShortAimSwitch(Rotation rotation, double d, C_42232651 entity) {
      return TargetPriorityMetrics.shortAimSwitchScore(entity, rotation, d);
   }

   public ToDoubleFunction createComparatorKey(Rotation rotation, C_42232651 entity, double d, boolean flag) {
      return this.evaluator.createKeyExtractor(rotation, entity, d, flag);
   }

   private static ToDoubleFunction createDistanceKey(Rotation rotation, C_42232651 entity, double d, boolean flag) {
      return obj -> TargetPriorityMetrics.distanceScore((C_42232651)obj);
   }

   private static double scoreShortAim(Rotation rotation, double d, C_42232651 entity) {
      return TargetPriorityMetrics.shortAimScore(entity, rotation, d);
   }

   private TargetSortMode(String str, TargetSortEvaluator targetSortEvaluator) {
      this.displayName = str;
      this.evaluator = targetSortEvaluator;
   }

   private static ToDoubleFunction createShortAimKey(Rotation rotation, C_42232651 entity, double d, boolean flag) {
      return obj -> scoreShortAim(rotation, d, (C_42232651)obj);
   }

   private static ToDoubleFunction createUltimateTargetKey(Rotation rotation, C_42232651 entity, double d, boolean flag) {
      return obj -> scoreUltimateTarget(rotation, entity, d, flag, (C_42232651)obj);
   }

   private static ToDoubleFunction createSingleTargetKey(Rotation rotation, C_42232651 entity, double d, boolean flag) {
      return obj -> scoreSingleTarget(entity, (C_42232651)obj);
   }

   private static double scoreUltimateTarget(Rotation rotation, C_42232651 entity, double d, boolean flag, C_42232651 entity2) {
      return TargetPriorityMetrics.ultimateTargetScore(entity2, rotation, entity, d, flag);
   }

   private static ToDoubleFunction createFovKey(Rotation rotation, C_42232651 entity, double d, boolean flag) {
      return obj -> TargetPriorityMetrics.fovScore((C_42232651)obj);
   }

   private static double scoreSingleTarget(C_42232651 entity, C_42232651 entity2) {
      return TargetPriorityMetrics.singleTargetScore(entity2, entity);
   }
}
