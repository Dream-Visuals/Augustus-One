package net.augustus.modules.modes.killaura.unoise3;

import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_94584382;

public class UNoise3PredictionEntry {
   public boolean tooClose;
   public double angularAcceleration;
   public int tickSpan;
   public boolean filtered = false;
   public C_94584382 predictedPlayerPos;
   public C_94584382 predictedTargetPos;
   public double prevAngle;
   public double predictedAngle;
   public double angularVelocity;

   public UNoise3PredictionEntry(C_94584382 vec, C_94584382 vec2, double d, double d2, double d3, double d4, int n) {
      this.predictedPlayerPos = vec;
      this.predictedTargetPos = vec2;
      this.angularVelocity = d;
      this.angularAcceleration = d2;
      this.predictedAngle = C_45510667.m_26112402(d3);
      this.prevAngle = d4;
      this.tickSpan = n;
   }
}
