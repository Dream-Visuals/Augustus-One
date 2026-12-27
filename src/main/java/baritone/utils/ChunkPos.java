package baritone.utils;

import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;

public class ChunkPos {
   public final int x;
   public final int z;

   public ChunkPos(int n, int n2) {
      this.x = n;
      this.z = n2;
   }

   public int getZStart() {
      return this.z << 4;
   }

   public ChunkPos(C_32594356 pos) {
      this.x = pos.m_32364273() >> 4;
      this.z = pos.m_23514936() >> 4;
   }

   @Override
   public String toString() {
      return "[" + this.x + ", " + this.z + "]";
   }

   public int getZEnd() {
      return (this.z << 4) + 15;
   }

   public int getXStart() {
      return this.x << 4;
   }

   public double getDistanceSq(C_42232651 entity) {
      double d = this.x * 16 + 8;
      double d2 = this.z * 16 + 8;
      double d3 = d - entity.f_78826675;
      double d4 = d2 - entity.f_97691941;
      return d3 * d3 + d4 * d4;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (!(obj instanceof ChunkPos)) {
         return false;
      } else {
         ChunkPos chunkPos = (ChunkPos)obj;
         return this.x == chunkPos.x && this.z == chunkPos.z;
      }
   }

   @Override
   public int hashCode() {
      return 1664525 * this.x + 1013904223 ^ 1664525 * (this.z ^ -559038737) + 1013904223;
   }

   public C_32594356 getBlock(int n, int n2, int n3) {
      return new C_32594356((this.x << 4) + n, n2, (this.z << 4) + n3);
   }

   public int getXEnd() {
      return (this.x << 4) + 15;
   }

   public static long asLong(int n, int n2) {
      return n & 4294967295L | (n2 & 4294967295L) << 32;
   }
}
