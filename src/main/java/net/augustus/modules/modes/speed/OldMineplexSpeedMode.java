package net.augustus.modules.modes.speed;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;

public class OldMineplexSpeedMode extends SpeedMode {
   private int airTicks;
   private int speedStage;

   public OldMineplexSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      this.speedStage = -2;
      this.airTicks = 0;
   }

   @Override
   public void onDisable() {
      this.speedStage = -2;
      this.airTicks = 0;
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (this.isMovingOnGround()) {
         if (this.speedStage < 0) {
            this.speedStage++;
         }

         if (mc.f_28396371.f_31030949 != (int)mc.f_28396371.f_31030949) {
            this.speedStage = -2;
         }

         mc.f_28396371.m_47773948();
         this.airTicks = 0;
         float movementYaw = MoveUtil.getMovementYaw();
         double d = 0.0;
         MoveUtil.setMotionWithOffsetAndSprint(-0.2F, d, movementYaw, true);
         mc.getTimer().f_18308006 = 1.0F;
      } else if (this.isMoving()) {
         if (mc.f_28396371.f_76585361) {
            this.speedStage = -2;
            return;
         }

         this.airTicks++;
         if (mc.f_28396371.f_35148123 < -0.4) {
            return;
         }

         if (mc.f_28396371.f_35148123 < 0.0) {
            mc.f_28396371.f_35148123 += 0.033;
         }

         if (mc.f_28396371.f_35148123 > 0.0) {
            mc.f_28396371.f_35148123 += 0.03;
         }

         if (mc.f_28396371.f_33223369 == 0.0F) {
            MoveUtil.setMotionWithOffsetAndSprint(0.61F - this.airTicks / 100.0F + this.speedStage / 7.0F, 0.0, MoveUtil.getMovementYaw(), true);
         } else {
            this.speedStage = this.airTicks < 1 ? this.airTicks : 0;
            MoveUtil.setMotionWithOffsetAndSprint(0.61F - this.airTicks / 100.0F + this.speedStage / 7.0F, 0.0, MoveUtil.getMovementYaw(), true);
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
