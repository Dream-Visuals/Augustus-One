package net.augustus.modules.modes.fly;

import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;

public class Vanilla2FlyMode extends FlyMode {
   private boolean damageReceived = false;

   public Vanilla2FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      mc.f_28396371.f_77844715.f_86452611 = false;
      this.damageReceived = false;
   }

   @Override
   public void onDisable() {
      mc.f_28396371.f_24826402 = 0.0;
      mc.f_28396371.f_21201587 = 0.0;
      mc.f_28396371.f_35148123 = 0.0;
      mc.f_28396371.f_77844715.f_86452611 = false;
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (mc.f_28396371.f_51635995 != 0) {
         this.damageReceived = true;
      }

      if (this.damageReceived || !ClientManagers.moduleManager.fly.waitForDamage.getValue()) {
         if (MoveUtil.isMoving()) {
            MoveUtil.setSpeed((float)(0.2 * this.fly.vanillaSpeedHorizontal.getValue()));
         } else {
            MoveUtil.setSpeed(0.0F);
         }

         if (!mc.f_58088711.f_94470987.m_70603120() && !mc.f_58088711.f_89071996.m_70603120()) {
            mc.f_28396371.f_35148123 = 0.0;
         } else {
            mc.f_28396371.f_35148123 = mc.f_58088711.f_89071996.m_70603120()
               ? -0.2 * this.fly.vanillaSpeedVertical.getValue()
               : 0.2 * this.fly.vanillaSpeedVertical.getValue();
         }
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
