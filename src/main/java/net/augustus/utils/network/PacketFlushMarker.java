package net.augustus.utils.network;

import java.io.IOException;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.Packet;

public class PacketFlushMarker implements Packet {
   public boolean immediate = false;
   public boolean tickBoundary = false;

   public PacketFlushMarker(boolean flag) {
      this.immediate = flag;
   }

   @Override
   public void write(PacketByteBuf buf) throws IOException {
   }

   @Override
   public void read(PacketByteBuf buf) throws IOException {
   }

   public PacketFlushMarker() {
   }

   @Override
   public void handle(PacketHandler handler) {
   }
}
