package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class AirJumpFlyMode extends FlyMode {
   public AirJumpFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
      if (mc.options.jumpKey.isPressed()) {
         if (!mc.player.onGround) {
            mc.player.onGround = true;
            if (this.fly.onGroundPacket.getValue()) {
               mc.player.networkHandler.addToSendQueueUnchecked(new PlayerMoveC2SPacket(true));
            }
         }
      } else if (this.fly.autoJump.getValue() && mc.player.velocityY < -0.44 && !mc.player.onGround) {
         mc.player.jump();
         if (this.fly.onGroundPacket.getValue()) {
            mc.player.networkHandler.addToSendQueueUnchecked(new PlayerMoveC2SPacket(true));
         }
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
