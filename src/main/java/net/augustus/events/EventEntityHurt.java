package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.EntityHurtListener;
import net.minecraft.entity.living.LivingEntity;

public class EventEntityHurt extends AbstractEvent<EntityHurtListener> {
   public LivingEntity entity;
   public static final int ID = 50;

   private void setEntity(LivingEntity entity2) {
      this.entity = entity2;
   }

   public LivingEntity getEntity() {
      return this.entity;
   }

   public static void reset(EventEntityHurt event, LivingEntity entity2) {
      event.setEntity(entity2);
   }

   public void call(EntityHurtListener listener) {
      listener.onEntityHurt(this);
   }
}
