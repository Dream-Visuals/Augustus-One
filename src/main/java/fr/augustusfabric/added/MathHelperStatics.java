package fr.augustusfabric.added;

public final class MathHelperStatics {
   public static double fastInverseSqrt(double d) {
      double d2 = 0.5 * d;
      long l = Double.doubleToRawLongBits(d);
      l = 6910469410427058090L - (l >> 1);
      d = Double.longBitsToDouble(l);
      return d * (1.5 - d2 * d * d);
   }

   public static double frac(double d) {
      return d - Math.floor(d);
   }
}
