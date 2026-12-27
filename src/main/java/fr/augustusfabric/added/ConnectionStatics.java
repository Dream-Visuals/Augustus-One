package fr.augustusfabric.added;

import fr.augustusfabric.added.cls.network.NetworkManager$PipelineInitializer;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollSocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import java.net.InetAddress;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_35369014;
import net.minecraft.unmapped.C_85792774;

public final class ConnectionStatics {
   public static C_05587068 createNetworkManagerAndConnect(InetAddress inetAddress, int n, boolean flag, boolean flag2) {
      C_05587068 networkManager = new C_05587068(C_35369014.f_38007858);
      Class clazz;
      C_85792774 lazyLoadBase;
      if (Epoll.isAvailable() && flag) {
         clazz = EpollSocketChannel.class;
         lazyLoadBase = C_05587068.f_17860218;
      } else {
         clazz = NioSocketChannel.class;
         lazyLoadBase = C_05587068.f_87458716;
      }

      Bootstrap bootstrap = new Bootstrap();
      bootstrap.group((EventLoopGroup)lazyLoadBase.m_33878528());
      bootstrap.handler(new NetworkManager$PipelineInitializer(flag2, networkManager, flag));
      ((Bootstrap)bootstrap.channel(clazz)).connect(inetAddress, n).syncUninterruptibly();
      return networkManager;
   }
}
