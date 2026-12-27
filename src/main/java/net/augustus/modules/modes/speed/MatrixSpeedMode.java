package net.augustus.modules.modes.speed;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;

public class MatrixSpeedMode extends SpeedMode {
   public MatrixSpeedMode(String str, Speed speed2) {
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
      if (MoveUtil.isMoving()) {
         if (mc.player.onGround && mc.player.velocityY < 0.003) {
            mc.player.jump();
            mc.getTimer().tpsScale = 1.0F;
         }

         if (mc.player.velocityY > 0.003) {
            mc.player.velocityX *= 1.0012F;
            mc.player.velocityZ *= 1.0012F;
            mc.getTimer().tpsScale = 1.05F;
         }
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      event.setJump(false);
   }
}
