package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class AntiFire extends Module implements UpdateListener {
   public final BooleanValue onlyOnGround = new BooleanValue(this, "OnlyOnGround", false);
   public final DoubleValue maxPacketsPerTick = new DoubleValue(this, "MaxPacketsPerTick", 20.0, 0.0, 100.0, 0);

   public AntiFire() {
      super("AntiFire", "GegenFeuer", new Color(252, 186, 3), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(43);
   }

   @Override
   public void onPreUpdate() {
      if (mc.player.isOnFire() && (mc.player.onGround || !this.onlyOnGround.getValue())) {
         for (int i = 0; i < this.maxPacketsPerTick.getValue(); i++) {
            mc.player.networkHandler.addToSendQueueUnchecked(new PlayerMoveC2SPacket(mc.player.onGround));
         }
      }
   }
}
