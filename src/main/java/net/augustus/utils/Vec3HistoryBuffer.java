package net.augustus.utils;

import java.util.ArrayList;
import net.minecraft.unmapped.C_94584382;

public class Vec3HistoryBuffer {
   private int maxSize;
   private ArrayList positions;

   public Vec3HistoryBuffer(int n) {
      this.positions = new ArrayList(n);
      this.maxSize = n;
   }

   public C_94584382 getOldest() {
      return (C_94584382)this.positions.get(0);
   }

   public void clear() {
      this.positions.clear();
   }

   public void add(C_94584382 vec) {
      this.positions.add(vec);
   }
}
