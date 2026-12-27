package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.ShouldRenderEntityListener;
import net.minecraft.unmapped.C_42232651;

public class EventShouldRenderEntity extends AbstractEvent<ShouldRenderEntityListener> {
   public static final int ID = 58;
   private boolean shouldRender;
   private C_42232651 entity;

   public static boolean isShouldRender(EventShouldRenderEntity event) {
      return event.shouldRender;
   }

   private void reset(C_42232651 entity2) {
      this.entity = entity2;
      this.shouldRender = false;
   }

   public void call(ShouldRenderEntityListener listener) {
      listener.onShouldRenderEntity(this);
   }

   public boolean shouldRender() {
      return this.shouldRender;
   }

   public static void reset(EventShouldRenderEntity event, C_42232651 entity2) {
      event.reset(entity2);
   }

   public void setShouldRender(boolean flag) {
      this.shouldRender = flag;
   }

   public C_42232651 getEntity() {
      return this.entity;
   }
}
