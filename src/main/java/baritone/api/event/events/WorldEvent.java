package baritone.api.event.events;

import baritone.api.event.events.type.EventState;
import net.minecraft.unmapped.C_34399650;

public final class WorldEvent {
   private final C_34399650 world;
   private final EventState state;

   public WorldEvent(C_34399650 world2, EventState event) {
      this.world = world2;
      this.state = event;
   }

   public final C_34399650 getWorld() {
      return this.world;
   }

   public final EventState getState() {
      return this.state;
   }
}
