package net.augustus.modules.modes.fly;

import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;

public class Vanilla1FlyMode extends FlyMode {
   private float savedFlySpeed;
   private boolean damageReceived = false;

   public Vanilla1FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.savedFlySpeed = mc.player.abilities.getFlySpeed();
      this.damageReceived = false;
   }

   @Override
   public void onDisable() {
      mc.player.velocityX = 0.0;
      mc.player.velocityZ = 0.0;
      mc.player.abilities.setFlySpeed(this.savedFlySpeed);
      mc.player.abilities.flying = false;
   }

   @Override
   public void onPreUpdate() {
      if (mc.player.damagedTimer != 0) {
         this.damageReceived = true;
      }

      if (this.damageReceived || !ClientManagers.moduleManager.fly.waitForDamage.getValue()) {
         mc.player.abilities.flying = true;
         mc.player.abilities.setFlySpeed((float)this.fly.vanillaSpeed.getValue() / 4.0F);
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
