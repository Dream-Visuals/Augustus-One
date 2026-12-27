package net.augustus.modules.fun;

import java.awt.Color;
import java.util.ArrayList;
import net.augustus.events.EventKey;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.KeyListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.fun.helper.LagReportStage;
import net.augustus.settings.KeybindSetting;
import net.augustus.utils.TextFormatUtil;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.game.inventory.ChestScreen;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;

public class Lag extends Module implements TickListener, PacketListener, KeyListener, RenderListener {
   private final KeybindSetting lagToggleKey = new KeybindSetting(this, "LagToggleKey");
   private LagReportStage lagReportStage;
   private boolean lagging = false;
   private final ArrayList discoveredPlayers = new ArrayList();
   private final ArrayList reportedPlayers = new ArrayList();

   public Lag() {
      super("Lag", "Verzögerung", new Color(201, 240, 153), Categorys.FUN);
   }

   @Override
   public void onEnable() {
      this.lagReportStage = LagReportStage.SEND_MESSAGE;
      this.lagging = false;
      this.discoveredPlayers.clear();
      this.reportedPlayers.clear();
      if (mc.player != null) {
         mc.player.sendChat("/language german");
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(14);
      this.toggleEventSubscription(32);
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (this.lagging) {
         mc.screen = (Screen)null;
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.lagging) {
         switch (this.lagReportStage) {
            case SEND_MESSAGE:
               for (String str : (Iterable<String>)(Iterable)this.discoveredPlayers) {
                  if (!this.reportedPlayers.contains(str)) {
                     mc.player.sendChat("/report " + str);
                     this.lagReportStage = LagReportStage.CLICK;
                     this.reportedPlayers.add(str);
                     break;
                  }
               }
               break;
            case CLICK:
               if (mc.lastDisplayedScreen instanceof ChestScreen) {
                  ChestScreen lastDisplayedScreen = (ChestScreen)mc.lastDisplayedScreen;

                  for (int i = 0; i < lastDisplayedScreen.menu.slots.size(); i++) {
                     ItemStack stack = lastDisplayedScreen.menu.getSlot(i).getItem();
                     if (stack != null && stack.getItem() instanceof SwordItem) {
                        mc.interactionManager.clickSlot(lastDisplayedScreen.menu.networkId, -999, 0, 4, mc.player);
                        mc.interactionManager.clickSlot(lastDisplayedScreen.menu.networkId, i, 0, 0, mc.player);
                        this.lagReportStage = LagReportStage.CLOSE;
                        break;
                     }
                  }
               }
               break;
            case CLOSE:
               if (mc.lastDisplayedScreen instanceof ChestScreen) {
                  mc.player.closeMenu();
                  this.lagReportStage = LagReportStage.SEND_MESSAGE;
               }
         }
      } else {
         if (mc.lastDisplayedScreen instanceof ChestScreen && (this.lagReportStage == LagReportStage.CLOSE || this.lagReportStage == LagReportStage.CLICK)) {
            mc.player.closeMenu();
            this.lagReportStage = LagReportStage.SEND_MESSAGE;
         }

         for (PlayerInfo networkPlayerInfo : (Iterable<PlayerInfo>)(Iterable)mc.getNetworkHandler().getOnlinePlayers()) {
            String playerName = networkPlayerInfo.getPlayerName();
            if (TextFormatUtil.isCleanPlayerName(playerName) && !this.discoveredPlayers.contains(playerName) && !playerName.equals(mc.session.getUsername())) {
               this.discoveredPlayers.add(playerName);
            }
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof PlayerRespawnS2CPacket) {
         this.reportedPlayers.clear();
      }

      if (packet instanceof ChatMessageS2CPacket && ((ChatMessageS2CPacket)packet).getMessage().getString().contains("Spieler konnte nicht gefunden werden")) {
         this.lagReportStage = LagReportStage.SEND_MESSAGE;
         event.cancel();
      }
   }

   @Override
   public void onToggleKey(EventKey event) {
      if (event.getKeyCode() == this.lagToggleKey.getKeyCode()) {
         this.lagging = !this.lagging;
         if (this.lagging) {
            this.lagReportStage = LagReportStage.SEND_MESSAGE;
            this.sendChatMessage("Start lagging");
         } else {
            this.sendChatMessage("Stop lagging");
         }
      }
   }
}
