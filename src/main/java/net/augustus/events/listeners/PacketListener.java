package net.augustus.events.listeners;

import fr.augustusfabric.AugustusMod;
import net.augustus.events.EventManager;
import net.augustus.events.EventPacket;
import net.augustus.events.PacketStage;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_47909326;
import net.minecraft.unmapped.C_96114107;

public interface PacketListener {
   default void onPacketReceive(EventPacket event) {
   }

   default void onPacketSend(EventPacket event) {
   }

   default void onPacketSendNettyDelay(EventPacket event) {
   }

   default void onPacketReceiveNetty(EventPacket event) {
   }

   default void onPacketSendNetty(EventPacket event) {
   }

   static EventPacket postPacket(C_03562565 packet, PacketStage packetStage) {
      EventPacket event = new EventPacket(packet, packetStage);
      EventManager.getEventBus().post(26, event);
      if (Boolean.getBoolean("augustus.tracepackets") && (packet instanceof C_24866764 || packet instanceof C_96114107 || packet instanceof C_47909326)) {
         AugustusMod.LOGGER
            .info(
               "[trace] "
                  + packet.getClass().getSimpleName()
                  + " "
                  + packetStage
                  + " annulé="
                  + event.isCancelled()
                  + " thread="
                  + Thread.currentThread().getName()
            );
      }

      return event;
   }
}
