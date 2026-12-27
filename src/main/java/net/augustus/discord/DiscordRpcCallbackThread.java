package net.augustus.discord;

import net.arikia.dev.drpc.DiscordEventHandlers;
import net.arikia.dev.drpc.DiscordRPC;

public class DiscordRpcCallbackThread extends Thread {
   public final DiscordRpcManager discordRpcManager;
   public final DiscordEventHandlers handlers;

   public DiscordRpcCallbackThread(DiscordRpcManager discordRpcManager2, String str, DiscordEventHandlers discordEventHandlers) {
      super(str);
      this.discordRpcManager = discordRpcManager2;
      this.handlers = discordEventHandlers;
   }

   @Override
   public void finalize() {
      DiscordRpcManager.setConnected(this.discordRpcManager, false);
      try {
         DiscordRPC.discordShutdown();
      } catch (Throwable ignored) {
      }
   }

   @Override
   public void run() {
      while (DiscordRpcManager.isConnected(this.discordRpcManager) || !DiscordRpcManager.getConnectTimer(this.discordRpcManager).reached(10000L)) {
         try {
            DiscordRPC.discordRunCallbacks();
            DiscordRPC.discordUpdateEventHandlers(this.handlers);
         } catch (Throwable t) {
            // Port Fabric : bibliothèque native indisponible, on arrête le fil.
            DiscordRpcManager.setConnected(this.discordRpcManager, false);
            return;
         }

         try {
            Thread.sleep(10L);
         } catch (InterruptedException var2) {
         }
      }
   }
}
