package net.augustus.modules.modes.killaura.unoise3;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class UNoise3PredictionEntry {
   public boolean tooClose;
   public double angularAcceleration;
   public int tickSpan;
   public boolean filtered = false;
   public Vec3d predictedPlayerPos;
   public Vec3d predictedTargetPos;
   public double prevAngle;
   public double predictedAngle;
   public double angularVelocity;

   public UNoise3PredictionEntry(Vec3d vec, Vec3d vec2, double d, double d2, double d3, double d4, int n) {
      this.predictedPlayerPos = vec;
      this.predictedTargetPos = vec2;
      this.angularVelocity = d;
      this.angularAcceleration = d2;
      this.predictedAngle = MathHelper.wrapDegrees(d3);
      this.prevAngle = d4;
      this.tickSpan = n;
   }
}
