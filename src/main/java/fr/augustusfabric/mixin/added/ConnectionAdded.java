package fr.augustusfabric.mixin.added;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.PacketEvent;
import baritone.api.event.events.type.EventState;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import fr.augustusfabric.added.ConnectionStatics;
import fr.augustusfabric.added.Connection_QueuedPacketStatics;
import fr.augustusfabric.added.cls.network.NetworkManager$PipelineInitializer2;
import fr.augustusfabric.added.cls.network.NetworkManager$WorkerTask;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.local.LocalChannel;
import io.netty.util.concurrent.GenericFutureListener;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.PacketStage;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.latency.PacketHandler;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.network.NetworkStatsTrafficHandler;
import net.augustus.utils.network.PacketFlushMarker;
import net.augustus.utils.network.ServerEntityPositionTracker;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_26036426;
import net.minecraft.unmapped.C_35369014;
import net.minecraft.unmapped.C_46766960;
import net.minecraft.unmapped.C_53425264;
import net.minecraft.unmapped.C_55766165;
import net.minecraft.unmapped.C_62140543;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_88534923;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_95208869;
import net.minecraft.unmapped.C_98834311;
import net.minecraft.unmapped.C_05587068.C_12999638;
import net.minecraft.unmapped.C_20099658.C_12465969;
import net.minecraft.unmapped.C_20099658.C_80598010;
import net.raphimc.vialegacy.api.LegacyProtocolVersion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_05587068.class)
public abstract class ConnectionAdded extends C_05587068 {
   @Shadow @Final private static org.apache.logging.log4j.Logger f_69220876;
   protected ConnectionAdded() {
      super((net.minecraft.unmapped.C_35369014)null);
   }

   @Shadow @Final private java.util.concurrent.locks.ReentrantReadWriteLock f_25564011;
   @Shadow private boolean f_51676404;
   @Shadow @Final private java.util.Queue f_52113552;
   @Shadow @Final private net.minecraft.unmapped.C_35369014 f_54741588;
   @Shadow private net.minecraft.unmapped.C_10918870 f_73554042;
   @Shadow protected abstract void m_67742570(net.minecraft.unmapped.C_03562565 value, io.netty.util.concurrent.GenericFutureListener[] genericFutureListeners);
   @Shadow protected abstract void m_70509198();

   public Cipher decryptionCipher;

   public void enableViaLegacyDecryption() {
      this.f_32499547.pipeline().addBefore("vialegacy-pre-netty-length-prepender", "decrypt", new C_46766960(this.decryptionCipher));
   }

   public void receivePacketAsync(C_03562565 packet) {
      CompletableFuture completableFuture = CompletableFuture.runAsync(() -> {
         try {
            ((ConnectionAdded)Minecraft.m_20213497().m_55181026().m_35397109()).channelRead0(null, packet);
         } catch (Exception exception) {
         }
      });

      while (!completableFuture.isDone()) {
      }
   }

   public void augustus$patch$Connection$setupEncryption(SecretKey secretKey) {
      this.decryptionCipher = C_55766165.m_32272368(2, secretKey);
      Cipher cipher = C_55766165.m_32272368(1, secretKey);
      if (ViaAugustus.targetProtocolVersion.olderThanOrEqualTo(LegacyProtocolVersion.r1_6_4)) {
         this.f_32499547.pipeline().addBefore("vialegacy-pre-netty-length-remover", "encrypt", new C_46766960(cipher));
      } else {
         this.f_32499547.pipeline().addBefore("splitter", "decrypt", new C_62140543(this.decryptionCipher));
         this.f_32499547.pipeline().addBefore("prepender", "encrypt", new C_46766960(cipher));
      }

      this.f_51676404 = true;
   }

   @Inject(method = "m_93804007(Ljavax/crypto/SecretKey;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$setupEncryption$0(SecretKey secretKey, CallbackInfo ci) {
      this.augustus$patch$Connection$setupEncryption(secretKey);
      ci.cancel();
   }

   public void augustus$patch$Connection$flushQueue() {
      if (this.f_32499547 != null && this.f_32499547.isOpen()) {
         this.f_25564011.readLock().lock();

         try {
            while (!this.f_52113552.isEmpty()) {
               C_12999638 listener = (C_12999638)this.f_52113552.poll();
               C_03562565 packet = Connection_QueuedPacketStatics.accessPacket(listener);
               if ((packet instanceof C_80598010 || packet instanceof C_12465969)
                  && Minecraft.m_20213497().f_26407825 != null
                  && Minecraft.m_20213497().f_28396371 != null) {
                  C_20099658 packet2 = (C_20099658)packet;
                  Minecraft.m_20213497().f_28396371.setPrevServerPos(Minecraft.m_20213497().f_28396371.getServerPos());
                  Minecraft.m_20213497().f_28396371.setServerPos(new C_94584382(packet2.m_45198588(), packet2.m_73525502(), packet2.m_66475275()));
               }

               if (!(packet instanceof PacketFlushMarker)) {
                  PacketListener.postPacket(packet, PacketStage.SEND_NETTY_DELAY);
                  this.m_67742570(packet, Connection_QueuedPacketStatics.accessFutureListeners(listener));
               }
            }
         } finally {
            this.f_25564011.readLock().unlock();
         }
      }
   }

   @Inject(method = "m_70509198()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$flushQueue$1(CallbackInfo ci) {
      this.augustus$patch$Connection$flushQueue();
      ci.cancel();
   }

   public void augustus$patch$Connection$doSend(C_03562565 packet, GenericFutureListener[] listeners) {
      if (Augustus.getInstance().getModuleManager().baritone.isToggled() && this.f_54741588 == C_35369014.f_38007858) {
         for (IBaritone baritone : BaritoneAPI.getProvider().getAllBaritones()) {
            if (baritone.getPlayerContext().player() != null && baritone.getPlayerContext().player().f_92520382.m_35397109() == this) {
               baritone.getGameEventHandler().onSendPacket(new PacketEvent(this, EventState.PRE, packet));
            }
         }
      }

      if (packet instanceof PacketFlushMarker) {
         ChatUtil.sendChat("That should not happen!");
      }

      ChannelHandler channelHandler = this.f_32499547.pipeline().get("network-stats-tracker");
      if (channelHandler instanceof NetworkStatsTrafficHandler) {
         ((NetworkStatsTrafficHandler)channelHandler).recordOutgoingPacket();
      }

      C_98834311 fromPacket = C_98834311.m_20817279(packet);
      C_98834311 enumConnectionState = (C_98834311)this.f_32499547.attr(C_05587068.f_56494702).get();
      if (enumConnectionState != fromPacket) {
         f_69220876.debug("Disabled auto read");
         this.f_32499547.config().setAutoRead(false);
      }

      if (this.f_32499547.eventLoop().inEventLoop()) {
         if (fromPacket != enumConnectionState) {
            this.m_26191327(fromPacket);
         }

         ChannelFuture channelFuture = this.f_32499547.writeAndFlush(packet);
         if (listeners != null) {
            channelFuture.addListeners(listeners);
         }

         channelFuture.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
      } else {
         this.f_32499547.eventLoop().execute(new NetworkManager$WorkerTask(this, fromPacket, enumConnectionState, packet, listeners));
      }

      if (Augustus.getInstance().getModuleManager().baritone.isToggled() && this.f_54741588 != C_35369014.f_38007858) {
         for (IBaritone baritone2 : BaritoneAPI.getProvider().getAllBaritones()) {
            if (baritone2.getPlayerContext().player() != null && baritone2.getPlayerContext().player().f_92520382.m_35397109() == this) {
               baritone2.getGameEventHandler().onSendPacket(new PacketEvent(this, EventState.POST, packet));
            }
         }
      }
   }

   @Inject(
      method = "m_67742570(Lnet/minecraft/unmapped/C_03562565;[Lio/netty/util/concurrent/GenericFutureListener;)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void augustus$replace$doSend$2(C_03562565 value, GenericFutureListener[] genericFutureListeners, CallbackInfo ci) {
      this.augustus$patch$Connection$doSend(value, genericFutureListeners);
      ci.cancel();
   }

   public void augustus$patch$Connection$channelRead0(ChannelHandlerContext ctx, C_03562565 msg) throws Exception {
      if (this.f_32499547.isOpen()) {
         ChannelHandler channelHandler = this.f_32499547.pipeline().get("network-stats-tracker");
         if (channelHandler instanceof NetworkStatsTrafficHandler) {
            ((NetworkStatsTrafficHandler)channelHandler).recordIncomingPacket();
         }

         try {
            ServerEntityPositionTracker.onPacket(msg, this.f_54741588);
         } catch (Exception e) {
         }

         try {
            EventPacket event = PacketListener.postPacket(msg, PacketStage.READ_NETTY);
            if (event.isCancelled()) {
               return;
            }

            if (ClientManagers.moduleManager.packetHandler.shouldDelayIncomingPacket(msg) && this.f_54741588 == C_35369014.f_38007858) {
               C_35369014 direction3 = this.f_54741588;
               EventPacketDelay event2 = PacketDelayListener.postIncomingPacketDelay(msg, this.f_73554042, direction3);
               C_03562565 packet = event2.getPacket();
               boolean flag = ClientManagers.moduleManager.packetHandler.shouldHoldTransactionInMacroDelay(packet);
               if (event2.isDelayed() || event2.hasIncomingDelay() && ClientManagers.moduleManager.packetHandler.isWorldAndPlayerReady() || flag) {
                  if (!event2.isDelayed()
                     && (!event2.hasIncomingDelay() || !ClientManagers.moduleManager.packetHandler.isWorldAndPlayerReady())
                     && ClientManagers.moduleManager.packetHandler.macroDelayModes.getSelectedValue().equals("ExperimentalMacroDelay")
                     && Minecraft.m_20213497().f_28396371 != null
                     && Minecraft.m_20213497().f_28396371.f_41909716 > 5
                     && packet instanceof C_26036426) {
                     ClientManagers.moduleManager.packetHandler.setFlushingPackets(true);
                  } else {
                     ClientManagers.moduleManager.packetHandler.setFlushingPackets(false);
                  }

                  ClientManagers.moduleManager.packetHandler.enqueueIncomingPacket(event2);
                  if (event2.hasIncomingDelay() && !event2.isDelayed()) {
                     PacketHandler packetHandler = ClientManagers.moduleManager.packetHandler;
                     packetHandler.flushExpiredIncomingPackets(event2.getIncomingDelayMs());
                     packetHandler = ClientManagers.moduleManager.packetHandler;
                     C_74425583 targetEntity = event2.getTargetEntity();
                     packetHandler.flushIncomingUntilTargetRange(event2.getMaxTargetDistance(), targetEntity);
                  }

                  if (event2.isDelayed() && !event2.hasIncomingDelay()) {
                     PacketHandler packetHandler2 = ClientManagers.moduleManager.packetHandler;
                     C_74425583 targetEntity2 = event2.getTargetEntity();
                     packetHandler2.flushIncomingUntilTargetRange(event2.getMaxTargetDistance(), targetEntity2);
                  }

                  return;
               }

               ClientManagers.moduleManager.packetHandler.flushAllIncomingPackets();
            }

            if (ClientManagers.moduleManager.packetHandler.shouldAbortIncomingDelay(msg)) {
               ClientManagers.moduleManager.packetHandler.flushAllIncomingPackets();
            }

            if (msg instanceof PacketFlushMarker) {
               return;
            }

            ClientManagers.moduleManager.packetHandler.cleanupTrackedEntityPacket(msg);
            if (Augustus.getInstance().getModuleManager().baritone.isToggled() && this.f_54741588 == C_35369014.f_38007858) {
               for (IBaritone baritone : BaritoneAPI.getProvider().getAllBaritones()) {
                  if (baritone.getPlayerContext().player() != null && baritone.getPlayerContext().player().f_92520382.m_35397109() == this) {
                     baritone.getGameEventHandler().onReceivePacket(new PacketEvent(this, EventState.PRE, msg));
                  }
               }
            }

            event.getPacket().m_04853589(this.f_73554042);
         } catch (C_53425264 value) {
         }

         if (Augustus.getInstance().getModuleManager().baritone.isToggled() && this.f_54741588 == C_35369014.f_38007858) {
            for (IBaritone baritone2 : BaritoneAPI.getProvider().getAllBaritones()) {
               if (baritone2.getPlayerContext().player() != null && baritone2.getPlayerContext().player().f_92520382.m_35397109() == this) {
                  baritone2.getGameEventHandler().onReceivePacket(new PacketEvent(this, EventState.POST, msg));
               }
            }
         }
      }
   }

   @Inject(
      method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/unmapped/C_03562565;)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void augustus$replace$channelRead0$3(ChannelHandlerContext channelHandlerContext, C_03562565 value, CallbackInfo ci) {
      try {
         this.augustus$patch$Connection$channelRead0(channelHandlerContext, value);
         } catch (Exception exception) {
            throw new RuntimeException(exception);
         }
      ci.cancel();
   }

   public void augustus$patch$Connection$setCompressionThreshold(int n) {
      if (n >= 0) {
         if (this.f_32499547.pipeline().get("decompress") instanceof C_95208869) {
            ((C_95208869)this.f_32499547.pipeline().get("decompress")).m_32702438(n);
         } else {
            this.f_32499547.pipeline().addBefore("decoder", "decompress", new C_95208869(n));
         }

         if (this.f_32499547.pipeline().get("compress") instanceof C_88534923) {
            ((C_88534923)this.f_32499547.pipeline().get("decompress")).m_90031381(n);
         } else {
            this.f_32499547.pipeline().addBefore("encoder", "compress", new C_88534923(n));
         }
      } else {
         if (this.f_32499547.pipeline().get("decompress") instanceof C_95208869) {
            this.f_32499547.pipeline().remove("decompress");
         }

         if (this.f_32499547.pipeline().get("compress") instanceof C_88534923) {
            this.f_32499547.pipeline().remove("compress");
         }
      }

      if (ViaAugustus.targetProtocolVersion != ProtocolVersion.v1_8) {
         ViaAugustus.reorderCompressionHandlers(this.f_32499547.pipeline());
      }
   }

   @Inject(method = "m_63287756(I)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$setCompressionThreshold$4(int n, CallbackInfo ci) {
      this.augustus$patch$Connection$setCompressionThreshold(n);
      ci.cancel();
   }

   public void augustus$patch$Connection$send(C_03562565 packet) {
      if (!PacketListener.postPacket(packet, PacketStage.SEND_NETTY).isCancelled()) {
         if (ClientManagers.moduleManager.packetHandler.shouldDelayOutgoingPacket(packet)) {
            ReentrantReadWriteLock readWriteLock2 = this.f_25564011;
            EventPacketDelay event2 = PacketDelayListener.postOutgoingPacketDelay(packet, this.f_52113552, readWriteLock2);
            if (event2.isDelayed() || event2.hasOutgoingDelay() && ClientManagers.moduleManager.packetHandler.isWorldAndPlayerReady()) {
               ClientManagers.moduleManager.packetHandler.enqueueOutgoingPacket(event2);
               if (event2.hasOutgoingDelay() && !event2.isDelayed()) {
                  ClientManagers.moduleManager.packetHandler.flushExpiredOutgoingPackets(event2, event2.getOutgoingDelayMs());
                  this.m_70509198();
               }

               return;
            }

            ReentrantReadWriteLock readWriteLock3 = this.f_25564011;
            Queue outboundPacketsQueue3 = this.f_52113552;
            ClientManagers.moduleManager.packetHandler.flushAllOutgoingPackets(outboundPacketsQueue3, readWriteLock3);
         }

         if (ClientManagers.moduleManager.packetHandler.shouldAbortOutgoingDelay(packet)) {
            ReentrantReadWriteLock readWriteLock4 = this.f_25564011;
            Queue outboundPacketsQueue4 = this.f_52113552;
            ClientManagers.moduleManager.packetHandler.flushAllOutgoingPackets(outboundPacketsQueue4, readWriteLock4);
         }

         if (this.m_89401393()) {
            this.m_70509198();
            if ((packet instanceof C_80598010 || packet instanceof C_12465969)
               && Minecraft.m_20213497().f_26407825 != null
               && Minecraft.m_20213497().f_28396371 != null) {
               C_20099658 packet2 = (C_20099658)packet;
               Minecraft.m_20213497().f_28396371.setPrevServerPos(Minecraft.m_20213497().f_28396371.getServerPos());
               Minecraft.m_20213497().f_28396371.setServerPos(new C_94584382(packet2.m_45198588(), packet2.m_73525502(), packet2.m_66475275()));
            }

            if (!(packet instanceof PacketFlushMarker)) {
               PacketListener.postPacket(packet, PacketStage.SEND_NETTY_DELAY);
               this.m_67742570(packet, (GenericFutureListener[])null);
            }
         } else {
            this.f_25564011.writeLock().lock();

            try {
               this.f_52113552.add(new C_12999638(packet, (GenericFutureListener[])null));
            } finally {
               this.f_25564011.writeLock().unlock();
            }
         }
      }
   }

   @Inject(method = "m_48086380(Lnet/minecraft/unmapped/C_03562565;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$send$5(C_03562565 value, CallbackInfo ci) {
      this.augustus$patch$Connection$send(value);
      ci.cancel();
   }

   private static C_05587068 augustus$patch$Connection$connect(InetAddress inetAddress, int n, boolean flag) {
      return ConnectionStatics.createNetworkManagerAndConnect(inetAddress, n, flag, true);
   }

   @Inject(method = "m_20835321(Ljava/net/InetAddress;IZ)Lnet/minecraft/unmapped/C_05587068;", at = @At("HEAD"), cancellable = true, require = 1)
   private static void augustus$replace$connect$6(InetAddress inetAddress, int n, boolean flag, CallbackInfoReturnable cir) {
      C_05587068 value = ConnectionAdded.augustus$patch$Connection$connect(inetAddress, n, flag);
      cir.setReturnValue(value);
   }

   private static C_05587068 augustus$patch$Connection$connectLocal(SocketAddress socketAddress2) {
      C_05587068 networkManager = new C_05587068(C_35369014.f_38007858);
      ((Bootstrap)((Bootstrap)((Bootstrap)new Bootstrap().group((EventLoopGroup)C_05587068.f_81753641.m_33878528()))
               .handler(new NetworkManager$PipelineInitializer2(networkManager)))
            .channel(LocalChannel.class))
         .connect(socketAddress2)
         .syncUninterruptibly();
      return networkManager;
   }

   @Inject(method = "m_64314410(Ljava/net/SocketAddress;)Lnet/minecraft/unmapped/C_05587068;", at = @At("HEAD"), cancellable = true, require = 1)
   private static void augustus$replace$connectLocal$7(SocketAddress socketAddress, CallbackInfoReturnable cir) {
      C_05587068 value = ConnectionAdded.augustus$patch$Connection$connectLocal(socketAddress);
      cir.setReturnValue(value);
   }
}
