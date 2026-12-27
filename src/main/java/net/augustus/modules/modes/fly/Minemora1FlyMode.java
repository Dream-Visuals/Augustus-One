package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;

public class Minemora1FlyMode extends FlyMode {
   public Minemora1FlyMode(String str, Fly fly2) {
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
      mc.f_28396371.f_35148123 += 0.02F;
      if (mc.f_28396371.f_35148123 < -0.16) {
         mc.f_28396371.f_35148123 = 0.0;
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
