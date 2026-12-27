package net.augustus.events.listeners;

import net.augustus.events.EventEntityHurt;
import net.augustus.events.EventManager;
import net.minecraft.entity.living.LivingEntity;

public interface EntityHurtListener {
   EventEntityHurt ENTITY_HURT_EVENT = new EventEntityHurt();

   static void postEntityHurt(LivingEntity entity) {
      EventEntityHurt.reset(ENTITY_HURT_EVENT, entity);
      EventManager.getEventBus().post(50, ENTITY_HURT_EVENT);
   }

   void onEntityHurt(EventEntityHurt var1);
}
