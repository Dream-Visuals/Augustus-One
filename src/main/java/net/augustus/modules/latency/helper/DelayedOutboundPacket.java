package net.augustus.modules.latency.helper;

import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_05587068.C_12999638;

public class DelayedOutboundPacket extends DelayedPacketEntry {
   private final GenericFutureListener[] futureListeners;

   public DelayedOutboundPacket(C_03562565 packet2, GenericFutureListener[] listeners) {
      super(packet2);
      this.futureListeners = listeners;
   }

   public C_12999638 toInboundHandlerTuple() {
      return new C_12999638(this.getPacket(), this.futureListeners);
   }
}
