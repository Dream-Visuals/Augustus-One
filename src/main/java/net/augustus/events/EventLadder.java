package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.LadderListener;

public class EventLadder extends AbstractEvent<LadderListener> {
   public static final int ID = 15;
   private double motionY;

   public static void reset(EventLadder event, double d) {
      event.setMotionY(d);
   }

   public void call(LadderListener listener) {
      listener.onLadder(this);
   }

   public double getMotionY() {
      return this.motionY;
   }

   public void setMotionY(double d) {
      this.motionY = d;
   }
}
