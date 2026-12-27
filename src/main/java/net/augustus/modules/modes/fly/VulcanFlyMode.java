package net.augustus.modules.modes.fly;

import net.augustus.ClientManagers;
import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.TimeHelper;
import net.minecraft.block.AirBlock;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class VulcanFlyMode extends FlyMode {
   public double collisionFloorY = 0.0;
   private float activeTimerSpeed = 1.0F;
   private final TimeHelper timeHelper = new TimeHelper();
   private int setbackCount = 0;

   public VulcanFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.collisionFloorY = mc.player.y - 0.5;
      this.timeHelper.reset();
      this.setbackCount = 0;
      this.activeTimerSpeed = (float)this.fly.timerSpeed.getValue();
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onMoveInput(EventMoveInput event) {
      if (this.setbackCount > 3) {
         if (this.fly.timer.getValue()) {
            mc.getTimer().tpsScale = this.activeTimerSpeed;
         }

         if (mc.world.getBlockState(new BlockPos(mc.player.x, mc.player.y, mc.player.z).down()).getBlock().isOpaque()) {
            if (!this.timeHelper.reached(500L)) {
               this.activeTimerSpeed = (float)this.fly.timerSpeedEnd.getValue();
            }

            event.setSneak(true);
         } else {
            this.timeHelper.reset();
            this.setbackCount = 4;
         }
      } else {
         this.timeHelper.reset();
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (event.getBlock() instanceof AirBlock && event.getBlockPos().getY() < this.collisionFloorY) {
         BlockPos blockPos = event.getBlockPos();
         Box box = new Box(
            blockPos.getX(),
            blockPos.getY(),
            blockPos.getZ(),
            blockPos.getX() + 1,
            blockPos.getY() + ClientManagers.moduleManager.fly.vulcanCollisionY.getValue(),
            blockPos.getZ() + 1
         );
         event.setBoundingBox(box);
      }
   }

   @Override
   public void onReadPacket(EventPacket event) {
      if (event.getPacket() instanceof PlayerMoveS2CPacket) {
         event.cancel();
         this.setbackCount++;
      }
   }
}
