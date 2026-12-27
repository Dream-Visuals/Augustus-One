package net.augustus.modules.modes.fly;

import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.input.MouseInputUtil;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AttachEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;

public class IntaveBoatFlyMode extends FlyMode {
   private boolean blinkActive = false;
   private boolean attachedToBoat = false;
   private boolean justAttached = false;
   private int verticalSetbackCount = 0;
   private int blinkTicks = 0;
   private double lastSetbackX;
   private double lastSetbackY;
   private double lastSetbackZ;

   public IntaveBoatFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.blinkActive = false;
      this.attachedToBoat = false;
      this.justAttached = false;
      this.lastSetbackX = 0.0;
      this.lastSetbackY = 0.0;
      this.lastSetbackZ = 0.0;
      this.verticalSetbackCount = 0;
      this.blinkTicks = 0;
      if (this.fly.helpMessage.getValue()) {
         String str = "1. Toggle Fly";
         this.fly.sendChatMessage(str);
         String str2 = "2. Right click boat";
         this.fly.sendChatMessage(str2);
         String str3 = "3. Enjoy flying (if you fail, press Sneak to tp back)";
         this.fly.sendChatMessage(str3);
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (this.attachedToBoat && !this.blinkActive) {
         mc.player.velocityY = this.justAttached ? 0.2 : 0.0;
         mc.player.velocityX = 0.0;
         mc.player.velocityZ = 0.0;
         this.blinkTicks = 0;
      }

      this.justAttached = false;
      if (MouseInputUtil.isButtonDown(0)) {
         this.blinkActive = true;
      }

      if (this.blinkActive) {
         this.blinkTicks++;
      }
   }

   @Override
   public void onMoveInput(EventMoveInput event) {
      if (this.blinkActive && this.blinkTicks > 20) {
         ClientManagers.moduleManager.fly.setToggled(false);
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      if (this.blinkActive) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onReadPacket(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof AttachEntityS2CPacket && ((AttachEntityS2CPacket)packet).getId() == mc.player.getNetworkId()) {
         this.attachedToBoat = true;
         event.cancel();
         this.justAttached = true;
      }

      if (packet instanceof PlayerMoveS2CPacket) {
         PlayerMoveS2CPacket packet3 = (PlayerMoveS2CPacket)packet;
         if (this.verticalSetbackCount > 3) {
            this.blinkActive = true;
         }

         if (this.lastSetbackX == packet3.getX() && this.lastSetbackY != packet3.getY() && this.lastSetbackZ == packet3.getZ() && this.attachedToBoat) {
            this.verticalSetbackCount++;
         } else {
            this.verticalSetbackCount = 0;
         }

         this.lastSetbackX = packet3.getX();
         this.lastSetbackY = packet3.getY();
         this.lastSetbackZ = packet3.getZ();
      }
   }
}
