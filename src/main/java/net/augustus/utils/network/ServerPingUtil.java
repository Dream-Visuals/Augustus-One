package net.augustus.utils.network;

import java.net.InetAddress;
import java.net.Socket;
import java.util.concurrent.CompletableFuture;
import net.augustus.Augustus;
import net.augustus.utils.interfaces.MC;

public class ServerPingUtil implements MC {
   private static long lastCheckTime;
   private static int cachedPing = 0;

   public static int getPing() {
      if (System.currentTimeMillis() - lastCheckTime > 15000L) {
         CompletableFuture.runAsync(
            () -> {
               lastCheckTime = System.currentTimeMillis();

               try {
                  int n = 0;
                  if (Augustus.getInstance().getProxy() != null) {
                     Socket socket = new Socket();
                     long currentTimeMs = System.currentTimeMillis();
                     socket.connect(Augustus.getInstance().getProxy().getSocketAddress(), 4000);
                     n = (int)(System.currentTimeMillis() - currentTimeMs);
                  }

                  String str;
                  if (mc.m_73689431() == null) {
                     str = "www.youtube.com";
                  } else if (mc.m_73689431().f_01631523.contains("gommehd.net")) {
                     short s = 19048;
                     str = "gomme.sexy";
                  } else {
                     str = mc.m_73689431().f_01631523;
                  }

                  InetAddress byName = InetAddress.getByName(str);
                  long l2 = System.currentTimeMillis();
                  if (byName.isReachable(4000)) {
                     setCachedPing((int)(System.currentTimeMillis() - l2) + n);
                  }
               } catch (Exception e) {
                  setCachedPing(
                     mc.m_55181026() != null && mc.m_55181026().m_00890679(mc.f_28396371.m_90846921()) != null
                        ? mc.m_55181026().m_00890679(mc.f_28396371.m_90846921()).m_77971615()
                        : 0
                  );
               }
            }
         );
      }

      return cachedPing;
   }

   private static synchronized void setCachedPing(int n) {
      cachedPing = n;
   }
}
