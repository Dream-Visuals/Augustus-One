package net.augustus.modules.modes.speed;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMove;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;

public class OldMatrixSpeedMode extends SpeedMode {
   public OldMatrixSpeedMode(String str, Speed speed2) {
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
      if ((mc.player.velocityX != 0.0 || mc.player.velocityZ != 0.0) && !MoveUtil.isMoving()) {
         mc.player.velocityY -= 0.009999F;
         if (mc.player.onGround) {
            MoveUtil.strafeCurrentSpeed();
         } else if (mc.player.input.movementForward > 0.0F && mc.player.input.movementSideways != 0.0F) {
            mc.player.setSpeedInAir(0.02F);
         } else {
            mc.player.setSpeedInAir(0.0208F);
         }
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (MoveUtil.isMoving()) {
         event.setJump(true);
      }
   }

   @Override
   public void onJumpMove(EventMove event) {
      if (MoveUtil.isMoving()) {
         MoveUtil.addMotion(0.02, false);
      } else {
         MoveUtil.addMotion(0.002, false);
      }
   }
}
