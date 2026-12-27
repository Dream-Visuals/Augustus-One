package net.augustus.modules.modes.fly;

import net.augustus.events.EventClick;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventPacket;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AttachEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;

public class BoatTeleportFlyMode extends FlyMode {
   private boolean attachedToBoat;
   private int teleportTicks = 0;

   public BoatTeleportFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.attachedToBoat = false;
      this.teleportTicks = 0;
      if (this.fly.helpMessage.getValue()) {
         String str = "1. Toggle Fly";
         this.fly.sendChatMessage(str);
         String str2 = "2. Look at boat (in hit reach)";
         this.fly.sendChatMessage(str2);
         String str3 = "3. Enjoy flying";
         this.fly.sendChatMessage(str3);
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.crosshairTarget != null && mc.crosshairTarget.entity instanceof BoatEntity && this.teleportTicks > 2) {
         event.addRightClicks(1);
         event.addLeftClicks(2);
      }
   }

   @Override
   public void onPreUpdate() {
      double d = Math.toRadians(MoveUtil.getDirectionDegrees(false));
      double d2 = -(Math.sin(d) * 4.0);
      double d3 = Math.cos(d) * 4.0;
      if (mc.world != null && mc.player != null) {
         mc.player.setPosition(mc.player.x + d2, mc.player.y, mc.player.z + d3);
      }

      this.teleportTicks++;
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onReadPacket(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof AttachEntityS2CPacket && ((AttachEntityS2CPacket)packet).getId() == mc.player.getNetworkId()) {
         event.cancel();
         this.attachedToBoat = true;
      }

      if (packet instanceof PlayerMoveS2CPacket && this.attachedToBoat && this.teleportTicks < 1) {
         this.teleportTicks = 2;
      }
   }
}
