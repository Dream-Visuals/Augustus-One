package net.augustus.ui.proxy;

import fr.augustusfabric.added.PacketUtilsStatics;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.channels.IllegalBlockingModeException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import net.augustus.Augustus;
import net.augustus.ui.account.AccountAuthenticator;
import net.augustus.utils.TuplePair;
import net.augustus.utils.network.ProxyEntry;
import net.minecraft.unmapped.C_04787565;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_44659182;
import net.minecraft.unmapped.C_82335883;
import net.minecraft.unmapped.C_98834311;

public class ProxyChecker {
   private static final String[] MINECRAFT_TEST_SERVERS = new String[]{
      "gommehd.net", "gomme.sexy", "hypixel.net", "mineblaze.ru", "top.pika.host", "blocksmc.com"
   };

   public static TuplePair checkProxyWithMinecraftServers(ProxyEntry proxyEntry) {
      TuplePair tuplePair = pingProxySocket(proxyEntry);
      if ((Integer)tuplePair.getSecond() >= 5000) {
         return tuplePair;
      } else {
         CopyOnWriteArrayList<CompletableFuture> copyOnWriteArrayList = new CopyOnWriteArrayList();

         for (String str : MINECRAFT_TEST_SERVERS) {
            copyOnWriteArrayList.add(CompletableFuture.supplyAsync(() -> {
               double currentTimeMs = System.currentTimeMillis();
               boolean[] flags = new boolean[]{false};
               C_44659182 serverAddress = C_44659182.m_16211887(str);
               C_05587068 networkManager = null;

               try {
                  networkManager = C_05587068.m_20835321(InetAddress.getByName(serverAddress.m_89278125()), serverAddress.m_64090479(), false);
                  networkManager.m_28862542(new ProxyStatusClientHandler(flags, networkManager));

                  try {
                     networkManager.m_48086380(new C_04787565(47, serverAddress.m_89278125(), serverAddress.m_64090479(), C_98834311.f_45533495));
                     networkManager.m_48086380(new C_82335883());
                  } catch (Exception e) {
                     return false;
                  }
               } catch (Exception var9x) {
                  return false;
               }

               if (networkManager == null) {
                  return false;
               } else {
                  while (System.currentTimeMillis() - currentTimeMs < 5000.0) {
                     try {
                        Thread.sleep(50L);
                     } catch (InterruptedException var7x) {
                     }

                     if (flags[0]) {
                        return true;
                     }
                  }

                  return false;
               }
            }));
         }

         while (!copyOnWriteArrayList.isEmpty()) {
            for (CompletableFuture completableFuture : copyOnWriteArrayList) {
               if (completableFuture.isDone()) {
                  try {
                     if ((Boolean)completableFuture.get()) {
                        return tuplePair;
                     }
                  } catch (InterruptedException | ExecutionException e) {
                     e.printStackTrace();
                  }

                  copyOnWriteArrayList.remove(completableFuture);
               }
            }
         }

         return new TuplePair("Failed to reach proxy", 5000);
      }
   }

   public static TuplePair pingProxySocket(ProxyEntry proxyEntry) {
      Socket socket = new Socket();

      TuplePair tuplePair;
      Exception e = null;
      try {
         try {
            long currentTimeMs = System.currentTimeMillis();
            socket.connect(proxyEntry.getSocketAddress(), 5000);
            int n = (int)(System.currentTimeMillis() - currentTimeMs);
            proxyEntry.setPing(n);
            Augustus.getInstance().setProxy(proxyEntry);
            ProxyManagerScreen.setPendingProxy(proxyEntry);
            return new TuplePair("Reached proxy in " + n + "ms §8[§7" + proxyEntry.getHost() + ":" + proxyEntry.getPort() + "§8]", n);
         } catch (Exception e2) {
            e2 = e2;
            if (e2 instanceof SocketTimeoutException) {
               return new TuplePair("Timeout reached, unreachable", 5000);
            }
         }

         if (e instanceof IOException) {
            return new TuplePair("Failed to reach proxy", 5000);
         }

         if (e instanceof IllegalBlockingModeException) {
            return new TuplePair("Illegal blocking method", 5000);
         }

         if (e instanceof IllegalArgumentException) {
            return new TuplePair("Invalid IP or port", 5000);
         }

         tuplePair = new TuplePair("Unknown error", 5000);
      } finally {
         try {
            socket.close();
         } catch (IOException e3) {
            e3.printStackTrace();
         }
      }

      return tuplePair;
   }

   public static TuplePair testAndApplyProxy(ProxyEntry proxyEntry, ProxyEntry proxyEntry2, boolean flag) {
      TuplePair tuplePair = flag ? checkProxyWithMinecraftServers(proxyEntry) : pingProxySocket(proxyEntry);
      if ((Integer)tuplePair.getSecond() >= 5000) {
         Augustus.getInstance().setProxy(proxyEntry2);
         PacketUtilsStatics.runOnMainThread(() -> AccountAuthenticator.playFailureSound());
         return tuplePair;
      } else {
         PacketUtilsStatics.runOnMainThread(() -> AccountAuthenticator.playSuccessSound());
         ProxyEntry proxyEntry3 = new ProxyEntry(proxyEntry);

         for (ProxyEntry proxyEntry4 : ProxyManagerScreen.proxies) {
            if (proxyEntry4.matches(proxyEntry3)) {
               proxyEntry4.setPing(proxyEntry3.getPing());
               break;
            }
         }

         if (!ProxyManagerScreen.proxies.contains(proxyEntry3)) {
            ProxyManagerScreen.proxies.add(proxyEntry3);
            ProxyManagerScreen.proxyListEntries.put(proxyEntry3, new ProxyListEntry(proxyEntry3));
         }

         return tuplePair;
      }
   }
}
