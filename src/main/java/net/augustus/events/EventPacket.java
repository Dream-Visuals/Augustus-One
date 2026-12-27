package net.augustus.events;

import de.florianmichael.dietrichevents2.CancellableEvent;
import net.augustus.events.listeners.PacketListener;
import net.minecraft.network.PacketFlow;
import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.Packet;

public class EventPacket extends CancellableEvent<PacketListener> {
   private final PacketHandler netHandler;
   private final PacketFlow direction;
   private Packet packet;
   private final PacketStage stage;
   public static final int ID = 26;

   public void setPacket(Packet packet2) {
      this.packet = packet2;
   }

   public void call(PacketListener listener) {
      switch (this.stage) {
         case READ_NETTY:
            listener.onPacketReceiveNetty(this);
            break;
         case SEND:
            listener.onPacketSend(this);
            break;
         case SEND_NETTY:
            listener.onPacketSendNetty(this);
            break;
         case SEND_NETTY_DELAY:
            listener.onPacketSendNettyDelay(this);
            break;
         case READ:
            listener.onPacketReceive(this);
      }
   }

   public PacketHandler getNetHandler() {
      return this.netHandler;
   }

   public Packet getPacket() {
      return this.packet;
   }

   public PacketFlow getDirection() {
      return this.direction;
   }

   public EventPacket(Packet packet2, PacketStage packetStage) {
      this.packet = packet2;
      this.stage = packetStage;
      this.netHandler = null;
      this.direction = null;
   }
}
