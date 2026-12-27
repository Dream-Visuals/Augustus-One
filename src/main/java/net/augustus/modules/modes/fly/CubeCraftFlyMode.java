package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;

public class CubeCraftFlyMode extends FlyMode {
   private int moveTickCounter = 0;
   private double baseY = 0.0;

   public CubeCraftFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.baseY = mc.player.y;
   }

   @Override
   public void onDisable() {
      mc.player.velocityX = 0.0;
      mc.player.velocityZ = 0.0;
   }

   @Override
   public void onPreUpdate() {
      if (MoveUtil.isMoving()) {
         if (this.moveTickCounter % this.fly.cubeCraftStopDuration.getValue() == 0.0) {
            MoveUtil.setSpeed((float)this.fly.cubeCraftSpeed.getValue());
            if (mc.player.y < this.baseY) {
               mc.player.velocityY = 0.2;
            }
         } else {
            MoveUtil.setSpeed(0.0F);
         }
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      if (mc.options.jumpKey.isPressed()) {
         if (this.moveTickCounter % this.fly.cubeCraftStopDuration.getValue() == 0.0) {
            event.setY(event.getY() + 2.0);
            this.baseY += 2.0;
         }
      } else if (mc.options.sneakKey.isPressed()) {
         if (this.moveTickCounter % this.fly.cubeCraftStopDuration.getValue() == 0.0) {
            event.setY(event.getY() - 2.0);
            this.baseY -= 2.0;
         }
      } else if (!MoveUtil.isMoving()) {
         event.setY(0.0);
      }

      if (!MoveUtil.isMoving()) {
         event.setX(0.0);
         event.setZ(0.0);
      }

      this.moveTickCounter++;
   }
}
