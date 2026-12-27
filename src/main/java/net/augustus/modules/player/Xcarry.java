package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.minecraft.network.packet.c2s.play.CloseInventoryMenuC2SPacket;

public class Xcarry extends Module implements PacketListener {
   public Xcarry() {
      super("Xcarry", "Behalten des X Förmigen Inventares", Color.WHITE, Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
   }

   @Override
   public void onPacketSend(EventPacket event) {
      if (event.getPacket() instanceof CloseInventoryMenuC2SPacket
         && ((CloseInventoryMenuC2SPacket)event.getPacket()).getWindowId() == mc.player.menu.networkId) {
         event.cancel();
      }
   }
}
