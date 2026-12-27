package net.augustus.modules.latency.helper;

import net.minecraft.unmapped.C_03562565;

public class DelayedPacketEntry {
   private final C_03562565 packet;
   private final long queuedTimestampMs;

   public DelayedPacketEntry(C_03562565 packet2) {
      this.packet = packet2;
      this.queuedTimestampMs = System.currentTimeMillis();
   }

   public C_03562565 getPacket() {
      return this.packet;
   }

   public long getQueuedTimestampMs() {
      return this.queuedTimestampMs;
   }

   public boolean isExpired(long l) {
      return System.currentTimeMillis() > this.queuedTimestampMs + l;
   }
}
