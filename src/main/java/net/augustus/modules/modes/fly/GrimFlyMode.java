package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventPacket;
import net.augustus.modules.movement.Fly;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;

public class GrimFlyMode extends FlyMode {
   private boolean receivedVelocity = false;

   public GrimFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.receivedVelocity = false;
   }

   @Override
   public void onDisable() {
      this.receivedVelocity = false;
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (this.receivedVelocity) {
         float f = (float)Math.toRadians(mc.player.yaw);
         float f2 = (float)Math.toRadians(mc.player.pitch);
         event.setYaw(f + 20.0F);
         event.setYaw(f2);
         event.setX(Math.sin(f) * 10000.0);
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onReadPacket(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof EntityVelocityS2CPacket && ((EntityVelocityS2CPacket)packet).getId() == mc.player.getNetworkId()) {
         this.receivedVelocity = true;
      }

      if (packet instanceof ExplosionS2CPacket) {
         ExplosionS2CPacket packet3 = (ExplosionS2CPacket)packet;
         if (mc.player.distanceTo(packet3.getX(), packet3.getY(), packet3.getZ()) < 5.0) {
            this.receivedVelocity = true;
         }
      }
   }
}
