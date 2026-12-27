package fr.augustusfabric.added;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_57884255;
import net.minecraft.unmapped.C_91543234;

public final class ServerListStatics {
   public static void saveSingleServer(C_91543234 serverData) {
      C_57884255 serverList = new C_57884255(Minecraft.m_20213497());
      serverList.m_61077496();

      for (int i = 0; i < serverList.m_39715249(); i++) {
         C_91543234 serverData2 = serverList.m_74634226(i);
         if (serverData2 != null
            && serverData != null
            && serverData2.f_20279990.equals(serverData.f_20279990)
            && serverData2.f_01631523.equals(serverData.f_01631523)) {
            serverList.setServerData(i, serverData);
            break;
         }
      }

      serverList.m_50190931();
   }
}
