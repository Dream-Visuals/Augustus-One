package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import de.florianmichael.dietrichevents2.StateTypes;
import net.augustus.events.listeners.AttackEntityListener;
import net.minecraft.unmapped.C_42232651;

public class EventAttackEntity extends AbstractEvent<AttackEntityListener> {
   public static final int ID = 1;
   private StateTypes state;
   private C_42232651 target;

   public C_42232651 getTarget() {
      return this.target;
   }

   public void call(AttackEntityListener listener) {
      if (this.state == StateTypes.PRE) {
         listener.onAttackEntity(this);
      } else {
         listener.onPostAttackEntity();
      }
   }

   public static void reset(EventAttackEntity event, C_42232651 entity, StateTypes stateTypes) {
      event.reset(entity, stateTypes);
   }

   private void reset(C_42232651 entity, StateTypes stateTypes) {
      this.state = stateTypes;
      this.target = entity;
   }
}
