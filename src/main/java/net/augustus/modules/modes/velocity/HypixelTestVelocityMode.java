package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.SettingGroup;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;

public class HypixelTestVelocityMode extends VelocityMode implements PacketListener {
   public HypixelTestVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "HypixelTest");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new HypixelTestVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof EntityVelocityS2CPacket && this.canApplyVelocity()) {
         EntityVelocityS2CPacket packet2 = (EntityVelocityS2CPacket)packet;
         if (packet2.getId() == mc.player.getNetworkId()) {
            event.cancel();
            if (mc.player.onGround && packet2.getVelocityY() / 8000.0 < 0.2 && packet2.getVelocityY() / 8000.0 > 0.41995) {
               mc.player.velocityY = packet2.getVelocityY() / 8000.0;
            }
         }
      }
   }
}
