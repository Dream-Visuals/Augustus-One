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
         if (mc.f_28396371.f_47825615 && mc.f_28396371.f_35148123 < 0.003) {
            mc.f_28396371.m_47773948();
            mc.getTimer().f_18308006 = 1.0F;
         }

         if (mc.f_28396371.f_35148123 > 0.003) {
            mc.f_28396371.f_24826402 *= 1.0012F;
            mc.f_28396371.f_21201587 *= 1.0012F;
            mc.getTimer().f_18308006 = 1.05F;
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
