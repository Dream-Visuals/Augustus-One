package baritone.api.event.events;

import baritone.api.event.events.type.EventState;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_05587068;

public final class PacketEvent {
   private final C_05587068 networkManager;
   private final EventState state;
   private final C_03562565 packet;

   public final C_03562565 getPacket() {
      return this.packet;
   }

   public final C_03562565 getPacket2() {
      return this.packet;
   }

   public final C_05587068 getNetworkManager() {
      return this.networkManager;
   }

   public final EventState getState() {
      return this.state;
   }

   public PacketEvent(C_05587068 networkManager2, EventState event, C_03562565 packet2) {
      this.networkManager = networkManager2;
      this.state = event;
      this.packet = packet2;
   }
}
