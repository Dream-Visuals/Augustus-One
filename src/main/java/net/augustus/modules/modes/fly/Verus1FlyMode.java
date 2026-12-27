package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;

public class Verus1FlyMode extends FlyMode {
   private double lastJumpY;

   public Verus1FlyMode(String str, Fly fly2) {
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
      if (mc.f_28396371.f_47825615) {
         this.lastJumpY = mc.f_28396371.f_31030949;
         mc.f_28396371.m_47773948();
      }

      if (mc.f_28396371.f_31030949 > this.lastJumpY + 0.76F) {
         if (mc.f_28396371.f_92990329.f_81168741 > 0.0F) {
            MoveUtil.setMotionWithOffset(0.35, 45.0, MoveUtil.getMovementYaw());
         }

         mc.f_28396371.f_35148123 = 0.42F;
         this.lastJumpY = mc.f_28396371.f_31030949;
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
