package net.augustus.modules.modes.speed;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;

public class TeleportHopSpeedMode extends SpeedMode {
   public TeleportHopSpeedMode(String str, Speed speed2) {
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
      if (mc.f_28396371.f_47825615) {
         MoveUtil.addMotion(0.2, true);
         mc.f_28396371.f_35148123 = 0.0;
         mc.f_28396371.m_70517412(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + 0.42, mc.f_28396371.f_97691941);
      } else {
         mc.f_28396371.f_35148123 *= 1.3;
         if (mc.f_28396371.f_41909716 % 5 == 0) {
            MoveUtil.addMotion(0.02, true);
         }
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}
