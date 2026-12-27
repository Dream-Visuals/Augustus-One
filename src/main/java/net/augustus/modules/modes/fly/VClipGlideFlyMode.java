package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;

public class VClipGlideFlyMode extends FlyMode {
   public VClipGlideFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      if (mc.player.onGround) {
         mc.player.setPosition(mc.player.x, mc.player.y + 10.0, mc.player.z);
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (mc.player.input.movementForward == 0.0F && mc.player.input.movementSideways == 0.0F) {
         mc.player.velocityY *= 0.0;
         mc.player.velocityX *= 0.0;
         mc.player.velocityZ *= 0.0;
      } else {
         LocalClientPlayerEntity thePlayer = mc.player;
         if (mc.player.ticks % 40 > 30) {
            if (mc.player.ticks % 40 == 35) {
               if (mc.player.ticks % 80 == 70) {
                  mc.player.velocityY *= 0.5;
               } else {
                  mc.player.velocityY *= 0.2;
               }
            }
         } else {
            if (thePlayer.ticks % 4 == 0) {
               mc.player.velocityY = 0.0;
            }

            mc.player.velocityY *= 0.5;
            double d = Math.sqrt(mc.player.velocityX * mc.player.velocityX + mc.player.velocityZ * mc.player.velocityZ);
            if (d < 0.4 && d > 0.0 && mc.player.input.movementForward != 0.0F) {
               MoveUtil.addMotion(0.0199 + Math.random() * 0.01, false);
            }
         }
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
