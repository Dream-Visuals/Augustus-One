package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.ZoomListener;

public class EventZoom extends AbstractEvent<ZoomListener> {
   public static final int ID = 46;
   private float fovMultiplier;

   public float getFovMultiplier() {
      return this.fovMultiplier;
   }

   public void setFovMultiplier(float f) {
      this.fovMultiplier = f;
   }

   public void call(ZoomListener listener) {
      listener.onZoom(this);
   }

   public static void reset(EventZoom event, float f) {
      event.setFovMultiplier(f);
   }
}
