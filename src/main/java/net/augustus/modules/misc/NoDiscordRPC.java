package net.augustus.modules.misc;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.clickgui.ClickGuiScreen;
import net.augustus.discord.DiscordRpcManager;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.minecraft.unmapped.C_63704535;

public class NoDiscordRPC extends Module {
   public NoDiscordRPC() {
      super("NoDiscordRPC", "KeinDiscord", new Color(180, 246, 250), Categorys.MISC);
   }

   @Override
   public void onEnable() {
      if (mc.isNotInGui() || mc.f_70816363 instanceof C_63704535 || mc.f_28396371 != null || mc.f_26407825 != null || mc.f_70816363 instanceof ClickGuiScreen) {
         Augustus.getInstance().getDiscordRpcManager().shutdown();
         Augustus.getInstance().getDiscordRpcManager().start();
      }
   }

   @Override
   public void onDisable() {
      if (mc.isNotInGui() || mc.f_70816363 instanceof C_63704535 || mc.f_28396371 != null || mc.f_26407825 != null || mc.f_70816363 instanceof ClickGuiScreen) {
         Augustus.getInstance().getDiscordRpcManager().start();
         if (mc.f_26407825 != null) {
            if (mc.f_26407825.f_50876584) {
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
