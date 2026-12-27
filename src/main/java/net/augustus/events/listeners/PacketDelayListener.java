package net.augustus.events.listeners;

import java.util.Queue;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.augustus.events.EventManager;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.PacketDelayDirection;
import net.minecraft.network.PacketFlow;
import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.Packet;

public interface PacketDelayListener {
   default void onOutgoingPacketDelay(EventPacketDelay event) {
   }

   static EventPacketDelay postOutgoingPacketDelay(Packet packet, Queue queue, ReentrantReadWriteLock reentrantReadWriteLock) {
      EventPacketDelay event = new EventPacketDelay(PacketDelayDirection.OUTGOING, packet, queue, reentrantReadWriteLock);
      EventManager.getEventBus().post(25, event);
      return event;
   }

   default void onIncomingPacketDelay(EventPacketDelay event) {
   }

   static EventPacketDelay postIncomingPacketDelay(Packet packet, PacketHandler netHandler, PacketFlow enumPacketDirection) {
      EventPacketDelay event = new EventPacketDelay(PacketDelayDirection.INCOMING, packet, netHandler, enumPacketDirection);
      EventManager.getEventBus().post(25, event);
      return event;
   }
}
