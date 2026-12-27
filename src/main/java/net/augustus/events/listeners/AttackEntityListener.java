package net.augustus.events.listeners;

import de.florianmichael.dietrichevents2.StateTypes;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.EventManager;
import net.minecraft.unmapped.C_42232651;

public interface AttackEntityListener {
   EventAttackEntity ATTACK_ENTITY_EVENT = new EventAttackEntity();

   default void onPostAttackEntity() {
   }

   static void onAttackEntity(C_42232651 entity, StateTypes stateTypes) {
      EventAttackEntity.reset(ATTACK_ENTITY_EVENT, entity, stateTypes);
      EventManager.getEventBus().post(1, ATTACK_ENTITY_EVENT);
   }

   void onAttackEntity(EventAttackEntity eventAttackEntity);
}
