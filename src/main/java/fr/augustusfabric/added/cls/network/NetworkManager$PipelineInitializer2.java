package fr.augustusfabric.added.cls.network;

import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import net.minecraft.unmapped.C_05587068;

public final class NetworkManager$PipelineInitializer2 extends ChannelInitializer {
   public final C_05587068 networkManager;

   public void initChannel(Channel channel) {
      channel.pipeline().addLast("packet_handler", this.networkManager);
   }

   public NetworkManager$PipelineInitializer2(C_05587068 networkManager2) {
      this.networkManager = networkManager2;
   }
}
