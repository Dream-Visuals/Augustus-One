package net.augustus.modules.modes.fly;

import net.augustus.ClientManagers;
import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.CobwebBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class GroundCollisionFlyMode extends FlyMode {
   public double collisionFloorY = 0.0;

   public GroundCollisionFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.collisionFloorY = mc.player.y - 0.5;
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
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      Block block = event.getBlock();
      if ((
            block instanceof AirBlock
               || block instanceof LiquidBlock && this.fly.onWater.getValue()
               || block instanceof CobwebBlock && this.fly.onWeb.getValue()
         )
         && event.getBlockPos().getY() < this.collisionFloorY) {
         BlockPos blockPos = event.getBlockPos();
         Box box = new Box(
            blockPos.getX(),
            blockPos.getY(),
            blockPos.getZ(),
            blockPos.getX() + 1,
            blockPos.getY() + ClientManagers.moduleManager.fly.collisionY.getValue(),
            blockPos.getZ() + 1
         );
         event.setBoundingBox(box);
      }
   }
}
