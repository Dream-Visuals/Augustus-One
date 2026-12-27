package fr.augustusfabric.added.cls.client.network;

import java.net.Authenticator;
import java.net.PasswordAuthentication;
import net.minecraft.unmapped.C_22489475;

public class NetHandlerLoginClient$DefaultAuthenticator extends Authenticator {
   public final String proxyUser;
   public final String proxyPassword;
   public final C_22489475 netHandlerLoginClient;

   public NetHandlerLoginClient$DefaultAuthenticator(C_22489475 netHandlerLoginClient2, String str, String str2) {
      this.netHandlerLoginClient = netHandlerLoginClient2;
      this.proxyUser = str;
      this.proxyPassword = str2;
   }

   @Override
   public PasswordAuthentication getPasswordAuthentication() {
      return new PasswordAuthentication(this.proxyUser, this.proxyPassword != null ? this.proxyPassword.toCharArray() : new char[0]);
   }
}
