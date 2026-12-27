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
      if (this.speed.damageBoost.getValue() && mc.player.damagedTimer != 0 && mc.player.fallDistance < 3.0F) {
         MoveUtil.setMoveSpeed((float)this.speed.dmgSpeed.getValue());
      } else {
         MoveUtil.setMoveSpeed(0.292F);
      }

      if (this.isMovingOnGround()) {
         mc.player.jump();
      } else {
         mc.player.speedInAir = 0.1F;
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}
