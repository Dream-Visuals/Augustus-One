package net.augustus.modules.modes.fly;

import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.player.PlayerUtil;

public class OldVerusFlyMode extends FlyMode {
   public boolean damageReceived = false;
   public boolean selfDamaged = false;

   public OldVerusFlyMode(String str, Fly fly2) {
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
      if (!this.selfDamaged && (mc.player.onGround || !ClientManagers.moduleManager.fly.onlyOnGround.getValue())) {
         PlayerUtil.damageSelfShort();
         this.selfDamaged = true;
      }

      if (mc.player.damagedTimer != 0) {
         this.damageReceived = true;
      }

      if (!this.damageReceived && this.selfDamaged) {
         mc.player.velocityZ = 0.0;
         mc.player.velocityX = 0.0;
         mc.options.jumpKey.setPressed(false);
      }

      if (this.damageReceived) {
         mc.getTimer().tpsScale = 0.3F;
         if (mc.options.jumpKey.isPressed()) {
            mc.player.velocityY = 1.5;
         } else if (mc.options.sneakKey.isPressed()) {
            mc.player.velocityY = -1.5;
         } else {
            mc.player.velocityY = 0.0;
         }

         mc.player.onGround = true;
         MoveUtil.setSpeed((float)this.fly.verusSpeed.getValue());
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
