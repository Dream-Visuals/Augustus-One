package net.augustus.utils.rotation;

import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

public class BoxAngleBoundsUtil {
   public static final double lerpRange(double[] doubles, double d) {
      return doubles[0] + (doubles[1] - doubles[0]) * d;
   }

   public static double getNormalizedYawPosition(C_82690114 box, C_94584382 vec, double d) {
      double[] sortedYawRange = getSortedYawRange(vec, box);
      double d2 = normalizeAngle360(d);
      double shortestAngularDistance = getShortestAngularDistance(d2, sortedYawRange[0]);
      double d4 = getShortestAngularDistance(sortedYawRange[0], sortedYawRange[1]);
      double d5 = getShortestAngularDistance(sortedYawRange[1], d2);
      double d7 = shortestAngularDistance / (sortedYawRange[1] - sortedYawRange[0]);
      if (d5 > d4) {
         d7 = -d7;
      }

      return d7;
   }

   public static double[] getSortedYawRange(C_94584382 vec, C_82690114 box) {
      double[] extremeYawAngles = getExtremeYawAngles(vec, box);
      double d = normalizeAngle360(extremeYawAngles[0]);
      double d2 = normalizeAngle360(extremeYawAngles[1]);
      if (Math.abs(d - d2) > 180.0) {
         if (d < d2) {
            d += 360.0;
         } else {
            d2 += 360.0;
         }
      }

      double d4 = Math.min(d, d2);
      double d5 = Math.max(d, d2);
      return new double[]{d4, d5, extremeYawAngles[2]};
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
         doubles[i] = -Math.toDegrees(Math.atan2(vec3.f_95060918, Math.sqrt(vec3.f_96140729 * vec3.f_96140729 + vec3.f_88390642 * vec3.f_88390642)));
      }

      return findMinMaxWithIndices(doubles);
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

   public static final double getNormalizedPitchPosition(C_82690114 box, C_94584382 vec, double d) {
      double[] pitchRange = getPitchRange(vec, box);
      return (d - pitchRange[0]) / (pitchRange[1] - pitchRange[0]);
   }

   public static double getShortestAngularDistance(double d, double d2) {
      double d3 = Math.abs(d - d2);
      return Math.min(d3, 360.0 - d3);
   }
}
