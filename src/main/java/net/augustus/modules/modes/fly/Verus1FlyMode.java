package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;

public class Verus1FlyMode extends FlyMode {
   private double lastJumpY;

   public Verus1FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
      if (mc.player.onGround) {
         this.lastJumpY = mc.player.y;
         mc.player.jump();
      }

      if (mc.player.y > this.lastJumpY + 0.76F) {
         if (mc.player.input.movementForward > 0.0F) {
            MoveUtil.setMotionWithOffset(0.35, 45.0, MoveUtil.getMovementYaw());
         }

         mc.player.velocityY = 0.42F;
         this.lastJumpY = mc.player.y;
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
