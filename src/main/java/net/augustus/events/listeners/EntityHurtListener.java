package net.augustus.events.listeners;

import net.augustus.events.EventEntityHurt;
import net.augustus.events.EventManager;
import net.minecraft.unmapped.C_74425583;

public interface EntityHurtListener {
   EventEntityHurt ENTITY_HURT_EVENT = new EventEntityHurt();

   static void postEntityHurt(C_74425583 entity) {
      EventEntityHurt.reset(ENTITY_HURT_EVENT, entity);
      EventManager.getEventBus().post(50, ENTITY_HURT_EVENT);
   }

   void onEntityHurt(EventEntityHurt eventEntityHurt);
}
