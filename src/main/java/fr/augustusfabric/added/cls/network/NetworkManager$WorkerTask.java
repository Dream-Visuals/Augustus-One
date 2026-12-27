package fr.augustusfabric.added.cls.network;

import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_98834311;

public class NetworkManager$WorkerTask implements Runnable {
   public final C_98834311 packetState;
   public final C_98834311 currentState;
   public final C_03562565 packet;
   public final GenericFutureListener[] futureListeners;
   public final C_05587068 networkManager;

   @Override
   public void run() {
      if (this.packetState != this.currentState) {
         this.networkManager.m_26191327(this.packetState);
      }

      ChannelFuture channelFuture = this.networkManager.f_32499547.writeAndFlush(this.packet);
      if (this.futureListeners != null) {
         channelFuture.addListeners(this.futureListeners);
      }

      channelFuture.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
   }

   public NetworkManager$WorkerTask(
      C_05587068 networkManager2, C_98834311 enumConnectionState, C_98834311 enumConnectionState2, C_03562565 packet2, GenericFutureListener[] listeners
   ) {
      this.networkManager = networkManager2;
      this.packetState = enumConnectionState;
      this.currentState = enumConnectionState2;
      this.packet = packet2;
      this.futureListeners = listeners;
   }
}
