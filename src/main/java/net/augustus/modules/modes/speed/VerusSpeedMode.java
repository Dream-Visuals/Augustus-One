package net.augustus.modules.modes.speed;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;

public class VerusSpeedMode extends SpeedMode {
   public VerusSpeedMode(String str, Speed speed2) {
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
      MoveUtil.setMoveSpeed(0.292F);
      if (this.speed.damageBoost.getValue() && mc.f_28396371.f_51635995 != 0 && mc.f_28396371.f_80036488 < 3.0F) {
         MoveUtil.setMoveSpeed((float)this.speed.dmgSpeed.getValue());
      } else {
         MoveUtil.setMoveSpeed(0.292F);
      }

      if (this.isMovingOnGround()) {
         mc.f_28396371.m_47773948();
      } else {
         mc.f_28396371.f_12506421 = 0.1F;
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}
