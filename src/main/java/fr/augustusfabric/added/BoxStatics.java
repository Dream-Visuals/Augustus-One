package fr.augustusfabric.added;

import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

public final class BoxStatics {
   public static C_82690114 fromCenter(C_94584382 vec, double d) {
      return fromCenter(vec.f_96140729, vec.f_95060918, vec.f_88390642, d);
   }

   public static double squareDistance(double d, double d2, double d3, double d4, double d5, double d6) {
      double d7 = d4 - d;
      double d8 = d5 - d2;
      double d9 = d6 - d3;
      return d7 * d7 + d8 * d8 + d9 * d9;
   }

   public static C_82690114 fromCenter(double d, double d2, double d3, double d4) {
      return new C_82690114(d - d4 / 2.0, d2 - d4 / 2.0, d3 - d4 / 2.0, d + d4 / 2.0, d2 + d4 / 2.0, d3 + d4 / 2.0);
   }
}
