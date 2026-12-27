package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.SettingGroup;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;

public class SpoofVelocityMode extends VelocityMode implements PacketListener {
   public SpoofVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "Spoof");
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
      return (obj, obj2) -> new SpoofVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof EntityVelocityS2CPacket && this.canApplyVelocity()) {
         EntityVelocityS2CPacket packet2 = (EntityVelocityS2CPacket)packet;
         if (packet2.getId() == mc.player.getNetworkId()) {
            event.cancel();
            mc.getNetworkHandler()
               .sendPacket(
                  new Position(
                     mc.player.x + packet2.getVelocityX() / 8000.0,
                     mc.player.y + packet2.getVelocityY() / 8000.0,
                     mc.player.z + packet2.getVelocityZ() / 8000.0,
                     false
                  )
               );
         }
      }
   }
}
