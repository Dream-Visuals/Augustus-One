package fr.augustusfabric.added;

import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_05587068.C_12999638;

public final class Connection_QueuedPacketStatics {
   public static C_03562565 accessPacket(C_12999638 listener) {
      return listener.f_11815113;
   }

   public static GenericFutureListener[] accessFutureListeners(C_12999638 listener) {
      return listener.f_16595652;
   }
}
