package net.augustus.utils;

import java.util.ArrayList;
import net.minecraft.util.math.Vec3d;

public class Vec3HistoryBuffer {
   private int maxSize;
   private ArrayList positions;

   public Vec3HistoryBuffer(int n) {
      this.positions = new ArrayList(n);
      this.maxSize = n;
   }

   public Vec3d getOldest() {
      return (Vec3d)this.positions.get(0);
   }

   public void clear() {
      this.positions.clear();
   }

   public void add(Vec3d vec) {
      this.positions.add(vec);
   }
}
