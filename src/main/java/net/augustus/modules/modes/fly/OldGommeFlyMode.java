package net.augustus.modules.modes.fly;

import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventPacket;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;

public class OldGommeFlyMode extends FlyMode {
   private boolean boostActive = false;

   public OldGommeFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.resetState();
   }

   @Override
   public void onDisable() {
      this.resetState();
   }

   @Override
   public void onPreUpdate() {
      if (this.boostActive) {
         mc.player.velocityX = -Math.sin(MoveUtil.getDirection()) * ClientManagers.moduleManager.fly.boost.getValue();
         mc.player.velocityY = ClientManagers.moduleManager.fly.height.getValue();
         mc.player.velocityZ = Math.cos(MoveUtil.getDirection()) * ClientManagers.moduleManager.fly.boost.getValue();
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   private void resetState() {
      this.boostActive = false;
      mc.getTimer().tpsScale = 1.0F;
   }

   @Override
   public void onReadPacket(EventPacket event) {
      if (event.getPacket() instanceof PlayerMoveS2CPacket && mc.player != null && mc.player.isRiding()) {
         this.boostActive = true;
         mc.getTimer().tpsScale = 0.2F;
      }
   }
}
