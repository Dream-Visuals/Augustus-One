package baritone.api.utils;

import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_93816630;

public final class BetterBlockPos extends C_32594356 {
   private static final int NUM_X_BITS2 = 26;
   private static final int NUM_Z_BITS2 = 26;
   private static final int NUM_Y_BITS2 = 12;
   private static final int Y_SHIFT2 = 26;
   private static final int X_SHIFT2 = 38;
   private static final long X_MASK2 = 67108863L;
   private static final long Y_MASK2 = 4095L;
   private static final long Z_MASK2 = 67108863L;
   public static final BetterBlockPos ORIGIN2 = new BetterBlockPos(0, 0, 0);
   public final int x2;
   public final int y2;
   public final int z2;

   public C_32594356 m_05458247(int n) {
      return this.south2(n);
   }

   public static long longHash(BetterBlockPos betterBlockPos) {
      return longHash(betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2);
   }

   public C_32594356 m_10876766() {
      return this.north2();
   }

   public BetterBlockPos south2(int n) {
      return n == 0 ? this : new BetterBlockPos(this.x2, this.y2, this.z2 + n);
   }

   public BetterBlockPos west2() {
      return new BetterBlockPos(this.x2 - 1, this.y2, this.z2);
   }

   public BetterBlockPos(double d, double d2, double d3) {
      this(C_45510667.m_80489169(d), C_45510667.m_80489169(d2), C_45510667.m_80489169(d3));
   }

   public BetterBlockPos offset2(C_28786548 facing) {
      C_93816630 directionVec = facing.m_50026159();
      return new BetterBlockPos(this.x2 + directionVec.m_32364273(), this.y2 + directionVec.m_62825721(), this.z2 + directionVec.m_23514936());
   }

   public static BetterBlockPos deserializeFromLong(long l) {
      int n = (int)(l << 0 >> 38);
      int n2 = (int)(l << 26 >> 52);
      int n3 = (int)(l << 38 >> 38);
      return new BetterBlockPos(n, n2, n3);
   }

   public C_32594356 m_35498386(int n) {
      return this.west2(n);
   }

   public static BetterBlockPos from(C_32594356 pos) {
      return pos == null ? null : new BetterBlockPos(pos);
   }

   public BetterBlockPos(C_32594356 pos) {
      this(pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
   }

   public C_32594356 m_95494876(int n) {
      return this.down2(n);
   }

   public BetterBlockPos north2(int n) {
      return n == 0 ? this : new BetterBlockPos(this.x2, this.y2, this.z2 - n);
   }

   public C_32594356 m_17686175(int n) {
      return this.east2(n);
   }

   public int hashCode() {
      return (int)longHash(this.x2, this.y2, this.z2);
   }

   public BetterBlockPos(int n, int n2, int n3) {
      super(n, n2, n3);
      this.x2 = n;
      this.y2 = n2;
      this.z2 = n3;
   }

   public BetterBlockPos up2(int n) {
      return n == 0 ? this : new BetterBlockPos(this.x2, this.y2 + n, this.z2);
   }

   public static long longHash(int n, int n2, int n3) {
      long l = 3241L;
      l = 3457689L * l + n;
      l = 8734625L * l + n2;
      return 2873465L * l + n3;
   }

   public C_32594356 m_23145905() {
      return this.down2();
   }

   public BetterBlockPos east2() {
      return new BetterBlockPos(this.x2 + 1, this.y2, this.z2);
   }

   public BetterBlockPos down2(int n) {
      return n == 0 ? this : new BetterBlockPos(this.x2, this.y2 - n, this.z2);
   }

   public static long serializeToLong(int n, int n2, int n3) {
      return (n & 67108863L) << 38 | (n2 & 4095L) << 26 | n3 & 67108863L;
   }

   public String toString() {
      return String.format(
         "BetterBlockPos{x=%s,y=%s,z=%s}", SettingsUtil.maybeCensor(this.x2), SettingsUtil.maybeCensor(this.y2), SettingsUtil.maybeCensor(this.z2)
      );
   }

   public double distanceSq2(BetterBlockPos betterBlockPos) {
      double d = (double)this.x2 - betterBlockPos.x2;
      double d2 = (double)this.y2 - betterBlockPos.y2;
      double d3 = (double)this.z2 - betterBlockPos.z2;
      return d * d + d2 * d2 + d3 * d3;
   }

   public C_32594356 m_61542932() {
      return this.up2();
   }

   public C_32594356 m_02091058(int n) {
      return this.north2(n);
   }

   public BetterBlockPos west2(int n) {
      return n == 0 ? this : new BetterBlockPos(this.x2 - n, this.y2, this.z2);
   }

   public C_32594356 m_15177183() {
      return this.east2();
   }

   public C_32594356 m_27527718() {
      return this.west2();
   }

   public BetterBlockPos offset2(C_28786548 facing, int n) {
      if (n == 0) {
         return this;
      } else {
         C_93816630 directionVec = facing.m_50026159();
         return new BetterBlockPos(this.x2 + directionVec.m_32364273() * n, this.y2 + directionVec.m_62825721() * n, this.z2 + directionVec.m_23514936() * n);
      }
   }

   public C_32594356 m_24883721(C_28786548 facing, int n) {
      return this.offset2(facing, n);
   }

   public C_32594356 m_39481470(C_28786548 facing) {
      return this.offset2(facing);
   }

   public BetterBlockPos east2(int n) {
      return n == 0 ? this : new BetterBlockPos(this.x2 + n, this.y2, this.z2);
   }

   public double distance(BetterBlockPos betterBlockPos) {
      double d = (double)this.x2 - betterBlockPos.x2;
      double d2 = (double)this.y2 - betterBlockPos.y2;
      double d3 = (double)this.z2 - betterBlockPos.z2;
      return Math.sqrt(d * d + d2 * d2 + d3 * d3);
   }

   public BetterBlockPos down2() {
      return new BetterBlockPos(this.x2, this.y2 - 1, this.z2);
   }

   public BetterBlockPos south2() {
      return new BetterBlockPos(this.x2, this.y2, this.z2 + 1);
   }

   public BetterBlockPos north2() {
      return new BetterBlockPos(this.x2, this.y2, this.z2 - 1);
   }

   public BetterBlockPos up2() {
      return new BetterBlockPos(this.x2, this.y2 + 1, this.z2);
   }

   public C_32594356 m_64154259(int n) {
      return this.up2(n);
   }

   public boolean equals(Object obj) {
      if (obj == null) {
         return false;
      } else if (obj instanceof BetterBlockPos) {
         BetterBlockPos betterBlockPos = (BetterBlockPos)obj;
         return betterBlockPos.x2 == this.x2 && betterBlockPos.y2 == this.y2 && betterBlockPos.z2 == this.z2;
      } else {
         C_32594356 pos = (C_32594356)obj;
         return pos.m_32364273() == this.x2 && pos.m_62825721() == this.y2 && pos.m_23514936() == this.z2;
      }
   }

   public C_32594356 m_76976825() {
      return this.south2();
   }
}
