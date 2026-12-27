package net.augustus.viaversion.packet;

import fr.augustusfabric.added.cls.util.EnumHand;
import java.io.IOException;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_10918870;
import net.minecraft.unmapped.C_72786824;

public class C0APacketSwingHand implements C_03562565 {
   private EnumHand hand;

   public void processPacket2(C_72786824 netHandlerPlayServer) {
      netHandlerPlayServer.processSwingHand(this);
   }

   public void m_04853589(C_10918870 handler) {
      this.processPacket2((C_72786824)handler);
   }

   public void m_13296744(C_04635774 buf) throws IOException {
      this.hand = (EnumHand)buf.m_61859641(EnumHand.class);
   }

   public C0APacketSwingHand(EnumHand enumHand) {
      this.hand = enumHand;
   }

   public C0APacketSwingHand() {
   }

   public EnumHand getHand() {
      return this.hand;
   }

   public void m_17566769(C_04635774 buf) throws IOException {
      buf.m_54378485(this.hand);
   }
}
