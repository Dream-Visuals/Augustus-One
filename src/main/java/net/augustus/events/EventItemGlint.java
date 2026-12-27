package net.augustus.events;

import de.florianmichael.dietrichevents2.CancellableEvent;
import net.augustus.events.listeners.ItemGlintListener;
import net.minecraft.unmapped.C_88708284;

public class EventItemGlint extends CancellableEvent<ItemGlintListener> {
   public static final int ID = 12;
   private int color;
   private C_88708284 itemStack;
   private double speed;

   public static void reset(EventItemGlint event, C_88708284 stack, int n, double d) {
      event.reset(stack, n, d);
   }

   public void call(ItemGlintListener listener) {
      listener.onItemGlint(this);
   }

   public C_88708284 getItemStack() {
      return this.itemStack;
   }

   public void setSpeed(double d) {
      this.speed = d;
   }

   public double getSpeed() {
      return this.speed;
   }

   public void setColor(int n) {
      this.color = n;
   }

   private void reset(C_88708284 stack, int n, double d) {
      this.setCancelled(false);
      this.itemStack = stack;
      this.color = n;
      this.speed = d;
   }

   public int getColor() {
      return this.color;
   }
}
