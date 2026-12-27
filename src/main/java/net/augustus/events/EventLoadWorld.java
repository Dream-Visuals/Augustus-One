package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.LoadWorldListener;
import net.minecraft.unmapped.C_64041439;

public class EventLoadWorld extends AbstractEvent<LoadWorldListener> {
   public static final int ID = 17;
   private C_64041439 world;

   public C_64041439 getWorld() {
      return this.world;
   }

   public static void reset(EventLoadWorld event, C_64041439 world2) {
      event.setWorld(world2);
   }

   private void setWorld(C_64041439 world2) {
      this.world = world2;
   }

   public void call(LoadWorldListener listener) {
      listener.onLoadWorld(this);
   }

   private void clearWorld() {
      this.world = null;
   }

   public static void clearWorld(EventLoadWorld event) {
      event.clearWorld();
   }
}
