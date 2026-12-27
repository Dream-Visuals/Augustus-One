package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;

public class Verus3FlyMode extends GroundCollisionFlyMode {
   public Verus3FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.collisionFloorY = mc.player.y - 0.5;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (MoveUtil.isMoving() && !mc.player.onGround) {
         MoveUtil.addMotion(0.0083, true);
      }

      MoveUtil.strafe();
   }
}
