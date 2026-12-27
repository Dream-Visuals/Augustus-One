package net.augustus.modules.fun;

import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import net.augustus.ClientManagers;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;

public class PartySpammer extends Module implements PacketListener, TickListener {
   private final DoubleValue inviteDelay = new DoubleValue(this, "InviteDelay", 1000.0, 0.0, 4000.0, 0);
   private final BooleanValue hidePartyMessage = new BooleanValue(this, "HidePartyMessage", true);
   private Collection pendingPlayerInfos = new LinkedList();

   public PartySpammer() {
      super("PartySpammer", "FeierNachrichtenÜberschütter", new Color(204, 230, 122), Categorys.FUN);
   }

   @Override
   public void onEnable() {
      if (mc.player != null) {
         this.pendingPlayerInfos = mc.getNetworkHandler().getPlayerInfoMap2().values();
      }
   }

   @Override
   public void onDisable() {
      this.pendingPlayerInfos.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      if (mc.getNetworkHandler().getPlayerInfoMap2().values().size() > 1) {
         if (mc.player.ticks % (int)Math.max(1.0, this.inviteDelay.getValue() / 50.0 * 2.0) == 0) {
            if (this.pendingPlayerInfos.isEmpty()) {
               this.pendingPlayerInfos = mc.getNetworkHandler().getPlayerInfoMap2().values();
            }

            Iterator it = this.pendingPlayerInfos.iterator();

            while (it.hasNext()) {
               PlayerInfo networkPlayerInfo = (PlayerInfo)it.next();
               if (networkPlayerInfo != null && networkPlayerInfo.getProfile() != null) {
                  String name2 = networkPlayerInfo.getProfile().getName();
                  if (name2 != null && name2.length() >= 3 && !name2.contains("§") && !name2.contains("#") && !name2.contains(" ") && name2.length() < 17) {
                     if (!name2.equals(mc.player.getName()) && !ClientManagers.moduleManager.midClick.isFriend(name2)) {
                        mc.player.sendChat("/party invite " + name2);
                        it.remove();
                        break;
                     }

                     it.remove();
                  }
               }
            }
         } else if (mc.player.ticks % (int)Math.max(1.0, this.inviteDelay.getValue() / 50.0) == 0) {
            mc.player.sendChat("/party leave");
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.hidePartyMessage.getValue()) {
         Packet packet = event.getPacket();
         if (packet instanceof ChatMessageS2CPacket) {
            ChatMessageS2CPacket packet2 = (ChatMessageS2CPacket)packet;
            if (packet2.getMessage().getString().contains("Party") || packet2.getMessage().getString().contains("party")) {
               event.cancel();
            }
         }
      }
   }
}
