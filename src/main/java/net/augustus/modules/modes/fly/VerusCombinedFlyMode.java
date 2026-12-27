package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.player.PlayerUtil;

public class VerusCombinedFlyMode extends FlyMode {
   public boolean damageReceived = false;
   public boolean selfDamaged = false;

   public VerusCombinedFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.damageReceived = false;
      this.selfDamaged = false;
   }

   @Override
   public void onDisable() {
      MoveUtil.setSpeed(0.0F);
   }

   @Override
   public void onPreUpdate() {
      if (!this.selfDamaged && mc.f_28396371.f_47825615 && MoveUtil.hasHorizontalMotion()) {
         PlayerUtil.damageSelfShort();
         this.selfDamaged = true;
      }

      if (mc.f_28396371.f_51635995 != 0) {
         this.damageReceived = true;
      }

      if (!this.damageReceived) {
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

      if (this.damageReceived) {
         if (mc.f_58088711.f_94470987.m_70603120()) {
            mc.f_28396371.f_35148123 = 1.5;
         } else if (mc.f_58088711.f_89071996.m_70603120()) {
            mc.f_28396371.f_35148123 = -1.5;
         } else {
            mc.f_28396371.f_35148123 = 0.0;
         }
      }
   }

   @Override
   public void onMotion(EventMotion event) {
      if (this.damageReceived) {
         mc.getTimer().f_18308006 = 0.3F;
         MoveUtil.setSpeed((float)this.fly.verusSpeedCombined.getValue());
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
