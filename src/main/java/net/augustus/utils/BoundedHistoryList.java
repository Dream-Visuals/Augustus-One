package net.augustus.utils;

import java.util.ArrayList;
import net.minecraft.unmapped.C_45510667;

public class BoundedHistoryList<T> {
   private int maxSize;
   private ArrayList<T> entries;

   public boolean isFull() {
      return this.entries.size() == this.maxSize;
   }

   public T getFromEnd(int n) {
      return this.get(this.entries.size() - n - 1);
   }

   public int size() {
      return this.entries.size();
   }

   public void add(T obj) {
      this.entries.add(obj);
      if (this.entries.size() > this.maxSize) {
         this.entries.remove(0);
      }
   }

   public void clear() {
      this.entries.clear();
   }

   public int getMaxSize() {
      return this.maxSize;
   }

   public ArrayList<T> getEntries() {
      return this.entries;
   }

   public T get(int n) {
      return this.entries.get(C_45510667.m_42950628(n, 0, this.entries.size() - 1));
   }

   public T getOldest() {
      return this.entries.get(0);
   }

   public BoundedHistoryList(int n) {
      this.entries = new ArrayList<T>(n);
      this.maxSize = n;
   }
}
