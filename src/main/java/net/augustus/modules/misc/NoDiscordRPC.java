package net.augustus.modules.misc;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.clickgui.ClickGuiScreen;
import net.augustus.discord.DiscordRpcManager;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.minecraft.client.gui.screen.game.ChatScreen;

public class NoDiscordRPC extends Module {
   public NoDiscordRPC() {
      super("NoDiscordRPC", "KeinDiscord", new Color(180, 246, 250), Categorys.MISC);
   }

   @Override
   public void onEnable() {
      if (mc.isNotInGui() || mc.screen instanceof ChatScreen || mc.player != null || mc.world != null || mc.screen instanceof ClickGuiScreen) {
         Augustus.getInstance().getDiscordRpcManager().shutdown();
         Augustus.getInstance().getDiscordRpcManager().start();
      }
   }

   @Override
   public void onDisable() {
      if (mc.isNotInGui() || mc.screen instanceof ChatScreen || mc.player != null || mc.world != null || mc.screen instanceof ClickGuiScreen) {
         Augustus.getInstance().getDiscordRpcManager().start();
         if (mc.world != null) {
            if (mc.world.isClient) {
               DiscordRpcManager discordRpcManager = Augustus.getInstance().getDiscordRpcManager();
               String str = "Ingame";
               discordRpcManager.updatePresence("Playing lonely in singleplayer", str);
            } else {
               DiscordRpcManager discordRpcManager2 = Augustus.getInstance().getDiscordRpcManager();
               String str3 = "Cheating";
               discordRpcManager2.updatePresence("Maybe cheating on ReifenHD.net", str3);
            }
         }
      }
   }

   @Override
   public void updateEventSubscriptions() {
   }
}
