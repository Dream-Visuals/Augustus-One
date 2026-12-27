package net.augustus.utils.rotation;

import net.minecraft.unmapped.C_45510667;

public class AnglePredictionSample {
   public double angularSlope;
   public double angularIntercept;
   public double baseAngle;
   public int predictionTicks;
   public double predictedAngle;

   public AnglePredictionSample(double d, double d2, double d3, double d4, int n) {
      this.angularSlope = d;
      this.angularIntercept = d2;
      this.predictedAngle = C_45510667.m_26112402(d3);
      this.baseAngle = d4;
      this.predictionTicks = n;
   }
}
