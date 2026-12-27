package net.augustus.utils.rotation;

import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

public class HitboxAngleUtil {
   public static double[] getPitchRange(C_94584382 vec, C_82690114 box) {
      C_94584382[] vecs = new C_94584382[]{
         new C_94584382(box.f_87518512, box.f_80314167, box.f_85940458),
         new C_94584382(box.f_87518512, box.f_80314167, box.f_24562106),
         new C_94584382(box.f_89130367, box.f_80314167, box.f_24562106),
         new C_94584382(box.f_89130367, box.f_80314167, box.f_85940458),
         new C_94584382(box.f_87518512, box.f_98553650, box.f_85940458),
         new C_94584382(box.f_87518512, box.f_98553650, box.f_24562106),
         new C_94584382(box.f_89130367, box.f_98553650, box.f_24562106),
         new C_94584382(box.f_89130367, box.f_98553650, box.f_85940458)
      };
      double[] doubles = new double[8];

      for (int i = 0; i < vecs.length; i++) {
         C_94584382 vec3 = vecs[i].m_70240096(vec);
         doubles[i] = C_45510667.m_07556073(
            -Math.toDegrees(Math.atan2(vec3.f_95060918, Math.sqrt(vec3.f_96140729 * vec3.f_96140729 + vec3.f_88390642 * vec3.f_88390642))), -90.0, 90.0
         );
      }

      return findMinMaxWithIndices(doubles);
   }

   public static double getNormalizedAngleInWrappedRange(double d, double d2, double d3) {
      double[] doubles = normalizeYawInterval(d, d2);
      return getNormalizedYawPosition(doubles[0], doubles[1], d3);
   }

   public static double[] getYawRange(C_94584382 vec, C_82690114 box) {
      double d = Double.NaN;
      return getExpandedYawRange(vec, box, 0.0, d);
   }

   public static double getNormalizedYawInExpandedBox(C_82690114 box, C_94584382 vec, double d, double d2, double d3) {
      double[] expandedYawRange = getExpandedYawRange(vec, box, d2, d3);
      return getNormalizedYawPosition(expandedYawRange[0], expandedYawRange[1], d);
   }

   public static final double lerp(double start, double end, double progress) {
      return start + (end - start) * progress;
   }

   public static double[] getExtremeYawAngles(C_94584382 vec, C_82690114 box) {
      C_94584382[] vecs = new C_94584382[]{
         new C_94584382(box.f_87518512, box.f_80314167, box.f_85940458),
         new C_94584382(box.f_87518512, box.f_80314167, box.f_24562106),
         new C_94584382(box.f_89130367, box.f_80314167, box.f_24562106),
         new C_94584382(box.f_89130367, box.f_80314167, box.f_85940458)
      };
      double[] doubles = new double[4];

      for (int i = 0; i < vecs.length; i++) {
         C_94584382 vec3 = vecs[i].m_70240096(vec);
         doubles[i] = Math.toDegrees(Math.atan2(vec3.f_88390642, vec3.f_96140729));
      }

      double d2 = 0.0;
      double d3 = Double.NaN;
      double d4 = Double.NaN;
      int n = -1;

      for (int j = 0; j < doubles.length; j++) {
         for (int k = 0; k < doubles.length; k++) {
            if (j != k) {
               double d5 = doubles[j];
               double d6 = doubles[k];
               double d7 = Math.abs(d5 - d6);
               double d8 = Math.min(d7, 360.0 - d7);
               if (d8 > d2) {
                  d2 = d8;
                  d3 = d5;
                  d4 = d6;
                  n = (byte)j << 4 | (byte)k;
               }
            }
         }
      }

      return new double[]{d3 - 90.0, d4 - 90.0, n};
   }

   public static final double lerpRange(double[] doubles, double d) {
      return doubles[0] + (doubles[1] - doubles[0]) * d;
   }

   public static double[] normalizeYawInterval(double d, double d2) {
      double d3 = normalizeAngle360(d);
      double d4 = normalizeAngle360(d2);
      if (Math.abs(d3 - d4) > 180.0) {
         if (d3 < d4) {
            d3 += 360.0;
         } else {
            d4 += 360.0;
         }
      }

      double d6 = Math.min(d3, d4);
      double d7 = Math.max(d3, d4);
      return new double[]{d6, d7};
   }

   public static final double inverseLerpRange(double[] doubles, double d) {
      return (d - doubles[0]) / (doubles[1] - doubles[0]);
   }

   public static double getNormalizedYawPosition(double d, double d2, double d3) {
      double d4 = normalizeAngle360(d3);
      double shortestAngularDistance = getShortestAngularDistance(d4, normalizeAngle360(d));
      double d6 = getShortestAngularDistance(normalizeAngle360(d), normalizeAngle360(d2));
      double d7 = getShortestAngularDistance(normalizeAngle360(d2), d4);
      double d9 = shortestAngularDistance / (d2 - d);
      if (!Double.isFinite(d9)) {
         d9 = 0.5;
      }

      if (d7 > d6) {
         d9 = -d9;
      }

      return d9;
   }

   public static double[] findMinMaxWithIndices(double[] doubles) {
      double d = 1000.0;
      double d2 = -1000.0;
      int n = 0;
      int n2 = 0;
      int n3 = 0;

      for (double d3 : doubles) {
         if (d3 < d) {
            d = d3;
            n = n3;
         }

         if (d3 > d2) {
            d2 = d3;
            n2 = n3;
         }

         n3++;
      }

      return new double[]{d, d2, n, n2};
   }

   public static double getNormalizedYawInBox(C_82690114 box, C_94584382 vec, double d) {
      double[] yawRange = getYawRange(vec, box);
      return getNormalizedYawPosition(yawRange[0], yawRange[1], d);
   }

   public static double getShortestAngularDistance(double d, double d2) {
      double d3 = Math.abs(d - d2);
      return Math.min(d3, 360.0 - d3);
   }

   public static double normalizeAngle360(double d) {
      d %= 360.0;
      if (d >= 360.0) {
         d -= 360.0;
      }

      if (d < 0.0) {
         d += 360.0;
      }

      return d;
   }

   public static final double getNormalizedPitchInBox(C_82690114 box, C_94584382 vec, double d) {
      double[] pitchRange = getPitchRange(vec, box);
      return (d - pitchRange[0]) / (pitchRange[1] - pitchRange[0]);
   }

   public static double[] getExpandedYawRange(C_94584382 vec, C_82690114 box, double d, double d2) {
      double[] extremeYawAngles = getExtremeYawAngles(vec, box);
      double d3 = normalizeAngle360(extremeYawAngles[0]);
      double d4 = normalizeAngle360(extremeYawAngles[1]);
      if (Math.abs(d3 - d4) > 180.0) {
         if (d3 < d4) {
            d3 += 360.0;
         } else {
            d4 += 360.0;
         }
      }

      double d6 = Math.min(d3, d4);
      double d7 = Math.max(d3, d4);
      return Double.isFinite(d2)
         ? new double[]{(d7 + d6) / 2.0 - d2, (d7 + d6) / 2.0 + d2, extremeYawAngles[2]}
         : new double[]{d6 - d, d7 + d, extremeYawAngles[2]};
   }
}
