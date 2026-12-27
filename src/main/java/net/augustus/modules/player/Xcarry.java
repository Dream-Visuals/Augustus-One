package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.minecraft.unmapped.C_07273679;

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
      if (event.getPacket() instanceof C_07273679 && ((C_07273679)event.getPacket()).getWindowId() == mc.f_28396371.f_25936683.f_66294390) {
         event.cancel();
      }
   }
}
