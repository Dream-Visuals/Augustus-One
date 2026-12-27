package fr.augustusfabric.added.cls.network;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import net.augustus.Augustus;
import net.augustus.utils.network.NetworkStatsTrafficHandler;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_08836320;
import net.minecraft.unmapped.C_21248918;
import net.minecraft.unmapped.C_35260063;
import net.minecraft.unmapped.C_35369014;
import net.minecraft.unmapped.C_56712964;

public final class NetworkManager$PipelineInitializer extends ChannelInitializer {
   public final boolean useProxy;
   public final C_05587068 networkManager;
   public final boolean trackNetworkStats;

   public void initChannel(Channel channel) {
      try {
         channel.config().setOption(ChannelOption.TCP_NODELAY, Boolean.TRUE);
      } catch (ChannelException e) {
      }

      if (Augustus.getInstance().getProxy() != null && this.useProxy) {
         Augustus.getInstance().getProxy().applyToChannel(channel);
      }

      channel.pipeline()
         .addLast("timeout", new ReadTimeoutHandler(30))
         .addLast("splitter", new C_56712964())
         .addLast("decoder", new C_35260063(C_35369014.f_38007858))
         .addLast("prepender", new C_08836320())
         .addLast("encoder", new C_21248918(C_35369014.f_35542044))
         .addLast("packet_handler", this.networkManager);
      if (channel instanceof SocketChannel && ViaAugustus.targetProtocolVersion != ProtocolVersion.v1_8) {
         ViaAugustus.injectChannelHandlers(channel);
      }

      if (this.trackNetworkStats) {
         channel.pipeline().addFirst("network-stats-tracker", new NetworkStatsTrafficHandler());
      }
   }

   public NetworkManager$PipelineInitializer(boolean flag, C_05587068 networkManager2, boolean flag2) {
      this.useProxy = flag;
      this.networkManager = networkManager2;
      this.trackNetworkStats = flag2;
   }
}
