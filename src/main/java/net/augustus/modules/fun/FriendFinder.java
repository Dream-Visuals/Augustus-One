package net.augustus.modules.fun;

import java.awt.Color;
import java.util.ArrayList;
import net.augustus.ClientManagers;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.TextFormatUtil;
import net.augustus.utils.TimeHelper;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;

public class FriendFinder extends Module implements PacketListener, TickListener {
   private final DoubleValue inviteDelay = new DoubleValue(this, "InviteDelay", 1000.0, 0.0, 10000.0, 0);
   private final BooleanValue hideFriendMessage = new BooleanValue(this, "HideFriendMessage", true);
   private final TimeHelper timeHelper = new TimeHelper();
   private final ArrayList invitedPlayers = new ArrayList();

   public FriendFinder() {
      super("FriendFinder", "FreundeFinder", new Color(235, 201, 52), Categorys.FUN);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.invitedPlayers.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      if (mc.getNetworkHandler().getPlayerInfoMap2().values().size() > 1 && this.timeHelper.reached(this.inviteDelay.getValue())) {
         for (PlayerInfo networkPlayerInfo : (Iterable<PlayerInfo>)(Iterable)mc.getNetworkHandler().getPlayerInfoMap2().values()) {
            String name2 = networkPlayerInfo.getProfile().getName();
            if (TextFormatUtil.isCleanPlayerName(name2)
               && !name2.equals(mc.player.getName())
               && !ClientManagers.moduleManager.midClick.isFriend(name2)
               && !this.invitedPlayers.contains(name2)) {
               mc.player.sendChat("/friend add " + name2);
               this.invitedPlayers.add(name2);
               this.timeHelper.reset();
               break;
            }
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.hideFriendMessage.getValue()) {
         Packet packet = event.getPacket();
         if (packet instanceof ChatMessageS2CPacket) {
            String unformattedText = ((ChatMessageS2CPacket)packet).getMessage().getString();
            if (unformattedText.contains("Friends") || unformattedText.contains("friends") || unformattedText.contains("Freunde")) {
               event.cancel();
            }
         }
      }
   }
}
