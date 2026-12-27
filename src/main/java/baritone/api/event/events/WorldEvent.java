package baritone.api.event.events;

import baritone.api.event.events.type.EventState;
import net.minecraft.client.world.ClientWorld;

public final class WorldEvent {
   private final ClientWorld world;
   private final EventState state;

   public WorldEvent(ClientWorld world2, EventState event) {
      this.world = world2;
      this.state = event;
   }

   public final ClientWorld getWorld() {
      return this.world;
   }

   public final EventState getState() {
      return this.state;
   }
}
