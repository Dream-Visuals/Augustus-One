package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.EntityHurtListener;
import net.minecraft.unmapped.C_74425583;

public class EventEntityHurt extends AbstractEvent<EntityHurtListener> {
   public C_74425583 entity;
   public static final int ID = 50;

   private void setEntity(C_74425583 entity2) {
      this.entity = entity2;
   }

   public C_74425583 getEntity() {
      return this.entity;
   }

   public static void reset(EventEntityHurt event, C_74425583 entity2) {
      event.setEntity(entity2);
   }

   public void call(EntityHurtListener listener) {
      listener.onEntityHurt(this);
   }
}
