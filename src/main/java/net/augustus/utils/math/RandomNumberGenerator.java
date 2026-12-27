package net.augustus.utils.math;

public interface RandomNumberGenerator {
   long nextLong(long var1, long var3);

   long nextLong(double var1, double var3);

   int nextInt(int var1, int var2);

   double nextDouble(double var1, double var3);

   float nextSecureFloat(double var1, double var3);

   double nextSecureDouble(double var1, double var3);

   float nextFloat(double var1, double var3);

   int nextInt(double var1, double var3);

   double nextRandomSin();

   double nextSecureIntAsDouble(double var1, double var3);

   int nextSecureInt(int var1, int var2);

   float nextFloat(float var1, float var2);
}
