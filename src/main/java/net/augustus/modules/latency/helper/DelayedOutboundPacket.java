package net.augustus.modules.latency.helper;

import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.network.Connection.QueuedPacket;
import net.minecraft.network.packet.Packet;

public class DelayedOutboundPacket extends DelayedPacketEntry {
   private final GenericFutureListener[] futureListeners;

   public DelayedOutboundPacket(Packet packet2, GenericFutureListener[] listeners) {
      super(packet2);
      this.futureListeners = listeners;
   }

   public QueuedPacket toInboundHandlerTuple() {
      return new QueuedPacket(this.getPacket(), this.futureListeners);
   }
}
