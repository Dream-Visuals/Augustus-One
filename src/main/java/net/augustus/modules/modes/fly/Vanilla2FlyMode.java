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
      mc.player.abilities.flying = false;
      this.damageReceived = false;
   }

   @Override
   public void onDisable() {
      mc.player.velocityX = 0.0;
      mc.player.velocityZ = 0.0;
      mc.player.velocityY = 0.0;
      mc.player.abilities.flying = false;
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (mc.player.damagedTimer != 0) {
         this.damageReceived = true;
      }

      if (this.damageReceived || !ClientManagers.moduleManager.fly.waitForDamage.getValue()) {
         if (MoveUtil.isMoving()) {
            MoveUtil.setSpeed((float)(0.2 * this.fly.vanillaSpeedHorizontal.getValue()));
         } else {
            MoveUtil.setSpeed(0.0F);
         }

         if (!mc.options.jumpKey.isPressed() && !mc.options.sneakKey.isPressed()) {
            mc.player.velocityY = 0.0;
         } else {
            mc.player.velocityY = mc.options.sneakKey.isPressed()
               ? -0.2 * this.fly.vanillaSpeedVertical.getValue()
               : 0.2 * this.fly.vanillaSpeedVertical.getValue();
         }
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
