package fr.augustusfabric.added.cls.client.network;

import fr.augustusfabric.added.ClientLoginNetworkHandlerStatics;
import fr.augustusfabric.added.ConnectScreenStatics;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import javax.crypto.SecretKey;
import net.augustus.ui.multiplayer.ConnectionStatus;
import net.minecraft.unmapped.C_22489475;

public class NetHandlerLoginClient$DefaultGenericFutureListener implements GenericFutureListener {
   public final SecretKey secretKey;
   public final C_22489475 netHandlerLoginClient;

   public void operationComplete(Future future) throws Exception {
      ConnectScreenStatics.addConnectionStatus(ConnectionStatus.ENCRYPTING);
      ClientLoginNetworkHandlerStatics.accessNetworkManager(this.netHandlerLoginClient).m_93804007(this.secretKey);
   }

   public NetHandlerLoginClient$DefaultGenericFutureListener(C_22489475 netHandlerLoginClient2, SecretKey secretKey2) {
      this.netHandlerLoginClient = netHandlerLoginClient2;
      this.secretKey = secretKey2;
   }
}
