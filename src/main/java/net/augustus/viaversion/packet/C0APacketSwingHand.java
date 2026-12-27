package net.augustus.viaversion.packet;

import java.io.IOException;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.EnumHand;

public class C0APacketSwingHand implements Packet {
   private EnumHand hand;

   public void processPacket2(ServerPlayPacketHandler netHandlerPlayServer) {
      netHandlerPlayServer.processSwingHand(this);
   }

   @Override
   public void handle(PacketHandler handler) {
      this.processPacket2((ServerPlayPacketHandler)handler);
   }

   @Override
   public void read(PacketByteBuf buf) throws IOException {
      this.hand = (EnumHand)buf.readEnum(EnumHand.class);
   }

   public C0APacketSwingHand(EnumHand enumHand) {
      this.hand = enumHand;
   }

   public C0APacketSwingHand() {
   }

   public EnumHand getHand() {
      return this.hand;
   }

   @Override
   public void write(PacketByteBuf buf) throws IOException {
      buf.writeEnum(this.hand);
   }
}
