package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;

public class Verus2FlyMode extends FlyMode {
   public Verus2FlyMode(String str, Fly fly2) {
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
   }

   @Override
   public void onMotion(EventMotion event) {
      double speed = MoveUtil.getSpeed();
      if (mc.options.jumpKey.isPressed() && !mc.player.collidingVertically && mc.player.ticks % 2 == 0) {
         mc.player.jump();
      }

      if (!mc.options.jumpKey.isPressed() && mc.player.velocityY < -0.07840000152) {
         mc.player.velocityY = -0.07840000152;
      }

      if (MoveUtil.isMoving()) {
         double d = Math.toRadians(mc.player.yaw);
         mc.player.velocityX = -Math.sin(d) * speed;
         mc.player.velocityZ = Math.cos(d) * speed;
         MoveUtil.addMotion(0.01, true);
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
