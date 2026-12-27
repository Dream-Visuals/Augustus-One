package net.augustus.events.listeners;

import java.util.Queue;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.augustus.events.EventManager;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.PacketDelayDirection;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_10918870;
import net.minecraft.unmapped.C_35369014;

public interface PacketDelayListener {
   default void onOutgoingPacketDelay(EventPacketDelay event) {
   }

   static EventPacketDelay postOutgoingPacketDelay(C_03562565 packet, Queue queue, ReentrantReadWriteLock reentrantReadWriteLock) {
      EventPacketDelay event = new EventPacketDelay(PacketDelayDirection.OUTGOING, packet, queue, reentrantReadWriteLock);
      EventManager.getEventBus().post(25, event);
      return event;
   }

   default void onIncomingPacketDelay(EventPacketDelay event) {
   }

   static EventPacketDelay postIncomingPacketDelay(C_03562565 packet, C_10918870 netHandler, C_35369014 enumPacketDirection) {
      EventPacketDelay event = new EventPacketDelay(PacketDelayDirection.INCOMING, packet, netHandler, enumPacketDirection);
      EventManager.getEventBus().post(25, event);
      return event;
   }
}
