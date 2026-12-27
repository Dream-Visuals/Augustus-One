package net.augustus.events.listeners;

import de.florianmichael.dietrichevents2.StateTypes;
import net.augustus.events.EventManager;
import net.augustus.events.EventSafeWalk;

public interface SafeWalkListener {
   EventSafeWalk SAFE_WALK_EVENT = new EventSafeWalk();

   void onPreSafeWalk(EventSafeWalk eventSafeWalk);

   static EventSafeWalk onSafeWalk(StateTypes stateTypes, boolean flag) {
      EventSafeWalk.reset(SAFE_WALK_EVENT, stateTypes, flag);
      EventManager.getEventBus().post(33, SAFE_WALK_EVENT);
      return SAFE_WALK_EVENT;
   }

   default void onPostSafeWalk(EventSafeWalk event) {
   }
}
