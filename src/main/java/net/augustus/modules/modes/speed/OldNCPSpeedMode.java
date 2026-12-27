package net.augustus.modules.modes.speed;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;

public class OldNCPSpeedMode extends SpeedMode {
   public OldNCPSpeedMode(String str, Speed speed2) {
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
      if (MoveUtil.isMoving()) {
         if (mc.player.onGround) {
            mc.player.jump();
            mc.player.velocityX *= 1.01;
            mc.player.velocityZ *= 1.01;
            mc.player.setSpeedInAir(0.022F);
         }

         mc.player.velocityY -= 9.9999E-4;
         MoveUtil.strafe();
      } else {
         mc.player.velocityX = 0.0;
         mc.player.velocityZ = 0.0;
      }

      mc.getTimer().tpsScale = 1.0865F;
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
