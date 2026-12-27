package net.augustus.events;

import de.florianmichael.dietrichevents2.CancellableEvent;
import net.augustus.events.listeners.PacketListener;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_10918870;
import net.minecraft.unmapped.C_35369014;

public class EventPacket extends CancellableEvent<PacketListener> {
   private final C_10918870 netHandler;
   private final C_35369014 direction;
   private C_03562565 packet;
   private final PacketStage stage;
   public static final int ID = 26;

   public void setPacket(C_03562565 packet2) {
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

   public C_10918870 getNetHandler() {
      return this.netHandler;
   }

   public C_03562565 getPacket() {
      return this.packet;
   }

   public C_35369014 getDirection() {
      return this.direction;
   }

   public EventPacket(C_03562565 packet2, PacketStage packetStage) {
      this.packet = packet2;
      this.stage = packetStage;
      this.netHandler = null;
      this.direction = null;
   }
}
