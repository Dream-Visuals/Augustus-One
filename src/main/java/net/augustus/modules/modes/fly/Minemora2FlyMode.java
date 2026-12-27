package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;

public class Minemora2FlyMode extends FlyMode {
   public Minemora2FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      if (mc.player.onGround) {
         mc.player.jump();
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
      if (mc.player.velocityY > 0.0) {
         mc.player.velocityY += 0.02F;
      }

      if (mc.player.ticks % 4 == 0 && mc.player.velocityY < 0.0) {
         mc.player.velocityY = 0.02;
         mc.getTimer().tpsScale = 0.6F;
      } else {
         mc.getTimer().tpsScale = 0.8F;
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
