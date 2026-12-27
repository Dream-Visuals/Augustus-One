package net.augustus.utils.network;

import java.io.IOException;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_10918870;

public class PacketFlushMarker implements C_03562565 {
   public boolean immediate = false;
   public boolean tickBoundary = false;

   public PacketFlushMarker(boolean flag) {
      this.immediate = flag;
   }

   public void m_17566769(C_04635774 buf) throws IOException {
   }

   public void m_13296744(C_04635774 buf) throws IOException {
   }

   public PacketFlushMarker() {
   }

   public void m_04853589(C_10918870 handler) {
   }
}
