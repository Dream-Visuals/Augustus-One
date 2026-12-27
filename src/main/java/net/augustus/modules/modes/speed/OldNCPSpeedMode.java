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
         if (mc.f_28396371.f_47825615) {
            mc.f_28396371.m_47773948();
            mc.f_28396371.f_24826402 *= 1.01;
            mc.f_28396371.f_21201587 *= 1.01;
            mc.f_28396371.setSpeedInAir(0.022F);
         }

         mc.f_28396371.f_35148123 -= 9.9999E-4;
         MoveUtil.strafe();
      } else {
         mc.f_28396371.f_24826402 = 0.0;
         mc.f_28396371.f_21201587 = 0.0;
      }

      mc.getTimer().f_18308006 = 1.0865F;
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
