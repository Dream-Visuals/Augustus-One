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
      if (mc.f_58088711.f_94470987.m_70603120() && !mc.f_28396371.f_09676126 && mc.f_28396371.f_41909716 % 2 == 0) {
         mc.f_28396371.m_47773948();
      }

      if (!mc.f_58088711.f_94470987.m_70603120() && mc.f_28396371.f_35148123 < -0.07840000152) {
         mc.f_28396371.f_35148123 = -0.07840000152;
      }

      if (MoveUtil.isMoving()) {
         double d = Math.toRadians(mc.f_28396371.f_80130373);
         mc.f_28396371.f_24826402 = -Math.sin(d) * speed;
         mc.f_28396371.f_21201587 = Math.cos(d) * speed;
         MoveUtil.addMotion(0.01, true);
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
