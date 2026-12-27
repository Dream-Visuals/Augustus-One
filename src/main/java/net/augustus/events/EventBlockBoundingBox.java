package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.BlockBoundingBoxListener;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class EventBlockBoundingBox extends AbstractEvent<BlockBoundingBoxListener> {
   public static final int ID = 3;
   private BlockPos blockPos;
   private Block block;
   private Box boundingBox;

   public Box getBoundingBox() {
      return this.boundingBox;
   }

   public void setBlock(Block block2) {
      this.block = block2;
   }

   public void setBlockPos(BlockPos pos) {
      this.blockPos = pos;
   }

   public EventBlockBoundingBox(Box box, Block block2, BlockPos pos) {
      this.boundingBox = box;
      this.block = block2;
      this.blockPos = pos;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   private void reset(Box box, Block block2, BlockPos pos) {
      this.boundingBox = box;
      this.block = block2;
      this.blockPos = pos;
   }

   public EventBlockBoundingBox() {
   }

   public void setBoundingBox(Box box) {
      this.boundingBox = box;
   }

   public void call(BlockBoundingBoxListener listener) {
      listener.onBlockBoundingBox(this);
   }

   public Block getBlock() {
      return this.block;
   }
}
