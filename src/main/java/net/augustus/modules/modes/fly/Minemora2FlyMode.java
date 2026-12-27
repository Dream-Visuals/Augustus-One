package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;

public class Minemora2FlyMode extends FlyMode {
   public Minemora2FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      if (mc.f_28396371.f_47825615) {
         mc.f_28396371.m_47773948();
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
      if (mc.f_28396371.f_35148123 > 0.0) {
         mc.f_28396371.f_35148123 += 0.02F;
      }

      if (mc.f_28396371.f_41909716 % 4 == 0 && mc.f_28396371.f_35148123 < 0.0) {
         mc.f_28396371.f_35148123 = 0.02;
         mc.getTimer().f_18308006 = 0.6F;
      } else {
         mc.getTimer().f_18308006 = 0.8F;
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
