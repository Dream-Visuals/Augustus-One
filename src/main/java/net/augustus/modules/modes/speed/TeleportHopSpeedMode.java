package net.augustus.modules.modes.speed;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;

public class TeleportHopSpeedMode extends SpeedMode {
   public TeleportHopSpeedMode(String str, Speed speed2) {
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
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (mc.player.onGround) {
         MoveUtil.addMotion(0.2, true);
         mc.player.velocityY = 0.0;
         mc.player.setPosition(mc.player.x, mc.player.y + 0.42, mc.player.z);
      } else {
         mc.player.velocityY *= 1.3;
         if (mc.player.ticks % 5 == 0) {
            MoveUtil.addMotion(0.02, true);
         }
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}
