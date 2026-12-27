package net.augustus.modules.modes.speed;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;

public class IntaveSpeedMode extends SpeedMode {
   public IntaveSpeedMode(String str, Speed speed2) {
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
      if (mc.f_28396371.f_47825615 && MoveUtil.isMoving()) {
         if (mc.f_28396371.f_51635995 == 0) {
            MoveUtil.addMotion(0.22, false);
         }

         mc.f_28396371.f_35148123 = 0.35F;
      }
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
