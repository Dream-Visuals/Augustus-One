package net.augustus.modules.modes.speed;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;

public class InteractSpeedMode extends SpeedMode {
   public InteractSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onEarlyTick() {
      if (MoveUtil.isMoving()) {
         for (int i = 0; i < this.speed.interactSpeed.getValue(); i++) {
            mc.player.networkHandler.addToSendQueueUnchecked(new PlayerUseC2SPacket(mc.player.inventory.getItem(mc.player.inventory.selectedSlot)));
            mc.player.networkHandler.addToSendQueueUnchecked(new Position(mc.player.x, mc.player.y, mc.player.z, mc.player.onGround));
            double posX = mc.player.x;
            double posY = mc.player.y;
            double posZ = mc.player.z;
            mc.player.mobTick();
            mc.player.x = posX;
            mc.player.y = posY;
            mc.player.z = posZ;
         }
      }
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}
