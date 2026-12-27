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
      if (!this.selfDamaged && mc.player.onGround && MoveUtil.hasHorizontalMotion()) {
         PlayerUtil.damageSelfShort();
         this.selfDamaged = true;
      }

      if (mc.player.damagedTimer != 0) {
         this.damageReceived = true;
      }

      if (!this.damageReceived) {
         double speed = MoveUtil.getSpeed();
         if (mc.options.jumpKey.isPressed() && !mc.player.collidingVertically && mc.player.ticks % 2 == 0) {
            mc.player.jump();
         }

         if (!mc.options.jumpKey.isPressed() && mc.player.velocityY < -0.07840000152) {
            mc.player.velocityY = -0.07840000152;
         }

         if (MoveUtil.isMoving()) {
            double d = Math.toRadians(mc.player.yaw);
            mc.player.velocityX = -Math.sin(d) * speed;
            mc.player.velocityZ = Math.cos(d) * speed;
            MoveUtil.addMotion(0.01, true);
         }
      }

      if (this.damageReceived) {
         if (mc.options.jumpKey.isPressed()) {
            mc.player.velocityY = 1.5;
         } else if (mc.options.sneakKey.isPressed()) {
            mc.player.velocityY = -1.5;
         } else {
            mc.player.velocityY = 0.0;
         }
      }
   }

   @Override
   public void onMotion(EventMotion event) {
      if (this.damageReceived) {
         mc.getTimer().tpsScale = 0.3F;
         MoveUtil.setSpeed((float)this.fly.verusSpeedCombined.getValue());
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
