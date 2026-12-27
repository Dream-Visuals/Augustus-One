package net.augustus.utils;

public class TuplePair<A, B> {
   private final B second;
   private final A first;

   public TuplePair(A obj, B obj2) {
      this.first = obj;
      this.second = obj2;
   }

   public B getSecond() {
      return this.second;
   }

   public A getFirst() {
      return this.first;
   }
}
