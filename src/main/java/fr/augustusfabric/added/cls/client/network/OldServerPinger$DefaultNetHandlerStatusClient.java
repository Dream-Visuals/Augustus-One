package fr.augustusfabric.added.cls.client.network;

import com.mojang.authlib.GameProfile;
import fr.augustusfabric.added.MultiplayerServerListPingerStatics;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_09234308;
import net.minecraft.unmapped.C_11520433;
import net.minecraft.unmapped.C_38271450;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_52280265;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_84401788;
import net.minecraft.unmapped.C_86465839;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_95231345;
import org.apache.commons.lang3.ArrayUtils;

public class OldServerPinger$DefaultNetHandlerStatusClient implements C_09234308 {
   private boolean successful;
   private boolean receivedStatus;
   private long pingStartTime;
   public final C_05587068 networkManager;
   public final C_91543234 serverData;
   public final C_84401788 oldServerPinger;

   public OldServerPinger$DefaultNetHandlerStatusClient(C_84401788 oldServerPinger2, C_05587068 networkManager2, C_91543234 serverData2) {
      this.oldServerPinger = oldServerPinger2;
      this.networkManager = networkManager2;
      this.serverData = serverData2;
      this.successful = false;
      this.receivedStatus = false;
      this.pingStartTime = 0L;
   }

   public void m_13942618(C_95231345 component) {
      if (!this.successful) {
         MultiplayerServerListPingerStatics.accessLogger().error("Can't ping " + this.serverData.f_01631523 + ": " + component.m_30058393());
         this.serverData.f_66672935 = C_49122968.f_10222237 + "Can't connect to server.";
         this.serverData.f_90739178 = "";
      }
   }

   public void m_71997204(C_38271450 packet) {
      long pingStartTime2 = this.pingStartTime;
      long systemTime = Minecraft.m_55160953();
      this.serverData.f_42674065 = systemTime - pingStartTime2;
      this.networkManager.m_13595665(new C_69136080("Finished"));
   }

   public void m_17483587(C_52280265 packet) {
      if (this.receivedStatus) {
         this.networkManager.m_13595665(new C_69136080("Received unrequested status"));
      } else {
         this.receivedStatus = true;
         C_11520433 response = packet.m_78224136();
         if (response.m_82163995() != null) {
            this.serverData.f_66672935 = response.m_82163995().m_42269114();
         } else {
            this.serverData.f_66672935 = "";
         }

         if (response.m_46745038() != null) {
            this.serverData.f_80588774 = response.m_46745038().m_15649521();
            this.serverData.f_02771442 = response.m_46745038().m_58866565();
         } else {
            this.serverData.f_80588774 = "Old";
            this.serverData.f_02771442 = 0;
         }

         if (response.m_99832948() == null) {
            this.serverData.f_90739178 = C_49122968.f_66329312 + "???";
         } else {
            this.serverData.f_90739178 = C_49122968.f_63112394
               + ""
               + response.m_99832948().m_50447693()
               + C_49122968.f_66329312
               + "/"
               + C_49122968.f_63112394
               + response.m_99832948().m_82308524();
            if (ArrayUtils.isNotEmpty(response.m_99832948().m_80988966())) {
               StringBuilder sb = new StringBuilder();

               for (GameProfile profile : response.m_99832948().m_80988966()) {
                  if (sb.length() > 0) {
                     sb.append("\n");
                  }

                  sb.append(profile.getName());
               }

               if (response.m_99832948().m_80988966().length < response.m_99832948().m_50447693()) {
                  if (sb.length() > 0) {
                     sb.append("\n");
                  }

                  sb.append("... and ").append(response.m_99832948().m_50447693() - response.m_99832948().m_80988966().length).append(" more ...");
               }

               this.serverData.f_54272623 = sb.toString();
            }
         }

         if (response.m_01719969() != null) {
            String favicon = response.m_01719969();
            if (favicon.startsWith("data:image/png;base64,")) {
               this.serverData.m_19541485(favicon.substring("data:image/png;base64,".length()));
            } else {
               MultiplayerServerListPingerStatics.accessLogger().error("Invalid server icon (unknown format)");
            }
         } else {
            this.serverData.m_19541485(null);
         }

         this.pingStartTime = Minecraft.m_55160953();
         this.networkManager.m_48086380(new C_86465839(this.pingStartTime));
         this.successful = true;
      }
   }
}
