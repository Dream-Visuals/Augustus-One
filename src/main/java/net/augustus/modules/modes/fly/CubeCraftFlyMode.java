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
      this.baseY = mc.f_28396371.f_31030949;
   }

   @Override
   public void onDisable() {
      mc.f_28396371.f_24826402 = 0.0;
      mc.f_28396371.f_21201587 = 0.0;
   }

   @Override
   public void onPreUpdate() {
      if (MoveUtil.isMoving()) {
         if (this.moveTickCounter % this.fly.cubeCraftStopDuration.getValue() == 0.0) {
            MoveUtil.setSpeed((float)this.fly.cubeCraftSpeed.getValue());
            if (mc.f_28396371.f_31030949 < this.baseY) {
               mc.f_28396371.f_35148123 = 0.2;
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
      if (mc.f_58088711.f_94470987.m_70603120()) {
         if (this.moveTickCounter % this.fly.cubeCraftStopDuration.getValue() == 0.0) {
            event.setY(event.getY() + 2.0);
            this.baseY += 2.0;
         }
      } else if (mc.f_58088711.f_89071996.m_70603120()) {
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
