package net.augustus.modules.modes.speed;

import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;

public class VerusLowHopSpeedMode extends SpeedMode {
   private boolean justJumped = false;

   public VerusLowHopSpeedMode(String str, Speed speed2) {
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
         if (ClientManagers.moduleManager.step.isToggled() && (!ClientManagers.moduleManager.step.postStepTimer.reached(500L) || mc.f_28396371.f_76585361)) {
            return;
         }

         if (mc.f_28396371.f_47825615) {
            mc.f_28396371.m_47773948();
            this.justJumped = true;
         } else if (this.justJumped) {
            if (!mc.f_28396371.f_76585361) {
               mc.f_28396371.f_35148123 = -0.0784000015258789;
            }

            this.justJumped = false;
         }

         MoveUtil.setSpeed(0.34);
      } else {
         mc.f_28396371.f_24826402 = mc.f_28396371.f_21201587 = 0.0;
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (MoveUtil.isMoving()) {
         event.setJump(false);
      }
   }
}
