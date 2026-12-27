package fr.augustusfabric.added.cls.client.multiplayer;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import fr.augustusfabric.added.ConnectScreenStatics;
import java.net.InetAddress;
import java.net.UnknownHostException;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.discord.DiscordRpcManager;
import net.augustus.ui.account.AccountAuthenticator;
import net.augustus.ui.multiplayer.ConnectionStatus;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_04787565;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_19869088;
import net.minecraft.unmapped.C_22489475;
import net.minecraft.unmapped.C_25689155;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_52592795;
import net.minecraft.unmapped.C_98834311;

public class GuiConnecting$WorkerTask extends Thread {
   public final String ip;
   public final int port;
   public final C_43496149 guiConnecting;

   @Override
   public void run() {
      ConnectScreenStatics.getConnectionStatuses().clear();
      ConnectScreenStatics.addConnectionStatus(ConnectionStatus.STARTING_NETTY_CONNECTION);
      InetAddress inetAddress = null;

      try {
         if (ConnectScreenStatics.accessCancel(this.guiConnecting)) {
            return;
         }

         ConnectScreenStatics.addConnectionStatus(ConnectionStatus.RESOLVING_IP);
         inetAddress = InetAddress.getByName(this.ip);
         ClientManagers.moduleManager.timerRange.timerBalanceMs = 0L;
         ConnectScreenStatics.assignNetworkManager(
            this.guiConnecting, C_05587068.m_20835321(inetAddress, this.port, ConnectScreenStatics.getMcForConnect(this.guiConnecting).f_58088711.m_07719294())
         );
         ConnectScreenStatics.addConnectionStatus(ConnectionStatus.CONNECTING);
         ConnectScreenStatics.accessNetworkManager(this.guiConnecting)
            .m_28862542(
               new C_22489475(
                  ConnectScreenStatics.accessNetworkManager(this.guiConnecting),
                  ConnectScreenStatics.getMcForLoginHandler(this.guiConnecting),
                  ConnectScreenStatics.accessPreviousGuiScreen(this.guiConnecting)
               )
            );
         ConnectScreenStatics.addConnectionStatus(ConnectionStatus.SENDING_LOGIN_PACKETS);
         if (ViaAugustus.targetProtocolVersion.newerThan(ProtocolVersion.v1_17)) {
            ConnectScreenStatics.accessNetworkManager(this.guiConnecting)
               .m_48086380(new C_04787565(47, inetAddress.getHostName(), this.port, C_98834311.f_61509709));
         } else {
            ConnectScreenStatics.accessNetworkManager(this.guiConnecting).m_48086380(new C_04787565(47, this.ip, this.port, C_98834311.f_61509709));
         }

         ConnectScreenStatics.accessNetworkManager(this.guiConnecting)
            .m_48086380(new C_25689155(ConnectScreenStatics.getMcForUnknownHost(this.guiConnecting).m_69521290().m_57854410()));
         AccountAuthenticator.recordServerConnection(Minecraft.m_20213497().f_69329575.m_46001946(), this.ip + (this.port == 25565 ? "" : ":" + this.port));
         DiscordRpcManager discordRpcManager = Augustus.getInstance().getDiscordRpcManager();
         String str2 = "Cheating";
         discordRpcManager.updatePresence("Maybe cheating on ReifenHD.net", str2);
         ConnectScreenStatics.addConnectionStatus(ConnectionStatus.WAITING_FOR_RESPONSE);
      } catch (UnknownHostException e) {
         if (ConnectScreenStatics.accessCancel(this.guiConnecting)) {
            return;
         }

         ConnectScreenStatics.accessLogger().error("Couldn't connect to server", e);
         C_19869088 guiDisconnected = new C_19869088(
            ConnectScreenStatics.accessPreviousGuiScreen(this.guiConnecting),
            "connect.failed",
            new C_52592795("disconnect.genericReason", new Object[]{"Unknown host"})
         );
         ConnectScreenStatics.getMcForException(this.guiConnecting).m_52715402(guiDisconnected);
      } catch (Exception e) {
         if (ConnectScreenStatics.accessCancel(this.guiConnecting)) {
            return;
         }

         ConnectScreenStatics.accessLogger().error("Couldn't connect to server", e);
         String str4 = e.toString();
         if (inetAddress != null) {
            str4 = str4.replaceAll(inetAddress + ":" + this.port, "");
         }

         C_19869088 guiDisconnected2 = new C_19869088(
            ConnectScreenStatics.accessPreviousGuiScreen(this.guiConnecting), "connect.failed", new C_52592795("disconnect.genericReason", new Object[]{str4})
         );
         ConnectScreenStatics.getMcForError(this.guiConnecting).m_52715402(guiDisconnected2);
      }
   }

   public GuiConnecting$WorkerTask(C_43496149 guiConnecting2, String str, String str2, int n) {
      super(str);
      this.guiConnecting = guiConnecting2;
      this.ip = str2;
      this.port = n;
   }
}
