package net.augustus.utils.pathfinding;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_94584382;

public class PathBlockPos {
   private C_94584382 cachedVec;
   public final int y;
   private int cachedHash = 0;
   public final int z;
   private C_15815210 blockState;
   public final int x;
   private String cachedKey = null;

   public C_15815210 getBlockState() {
      return this.blockState;
   }

   @Override
   public boolean equals(Object obj) {
      PathBlockPos pathBlockPos = (PathBlockPos)obj;
      return this.x == pathBlockPos.x && this.y == pathBlockPos.y && this.z == pathBlockPos.z;
   }

   public PathBlockPos(int n, int n2, int n3) {
      this.cachedVec = null;
      this.x = n;
      this.y = n2;
      this.z = n3;
   }

   public PathBlockPos add(int n, int n2, int n3) {
      return new PathBlockPos(this.x + n, this.y + n2, this.z + n3);
   }

   public PathBlockPos subtract(int n, int n2, int n3) {
      return new PathBlockPos(this.x - n, this.y - n2, this.z - n3);
   }

   @Override
   public int hashCode() {
      if (this.cachedHash == 0) {
         this.cachedHash = (this.x * 31 + this.y) * 31 + this.z;
      }

      return this.cachedHash;
   }

   public double distanceTo(int n, int n2, int n3) {
      double d = this.x - n;
      double d2 = this.y - n2;
      double d3 = this.z - n3;
      return Math.sqrt(d * d + d2 * d2 + d3 * d3);
   }

   public double distanceTo(PathBlockPos pathBlockPos) {
      double d = this.x - pathBlockPos.x;
      double d2 = this.y - pathBlockPos.y;
      double d3 = this.z - pathBlockPos.z;
      return Math.sqrt(d * d + d2 * d2 + d3 * d3);
   }

   public void setBlockState(C_15815210 state) {
      this.blockState = state;
   }

   public String toKeyString() {
      return this.cachedKey == null ? (this.cachedKey = this.x + "_" + this.y + "_" + this.z) : this.cachedKey;
   }

   public C_32594356 toBlockPos() {
      return new C_32594356(this.x, this.y, this.z);
   }

   public C_94584382 toVec3() {
      if (this.cachedVec == null) {
         this.cachedVec = new C_94584382(this.x, this.y, this.z);
      }

      return this.cachedVec;
   }

   public double distanceSqTo(PathBlockPos pathBlockPos) {
      double d = this.x - pathBlockPos.x;
      double d2 = this.y - pathBlockPos.y;
      double d3 = this.z - pathBlockPos.z;
      return d * d + d2 * d2 + d3 * d3;
   }
}
