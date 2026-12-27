package fr.augustusfabric.compat.optifine;

public class LockCounter {
   private int count;

   public boolean lock() {
      return ++this.count == 1;
   }

   public boolean unlock() {
      if (this.count > 0) {
         this.count--;
      }

      return this.count == 0;
   }

   public boolean isLocked() {
      return this.count > 0;
   }
}
