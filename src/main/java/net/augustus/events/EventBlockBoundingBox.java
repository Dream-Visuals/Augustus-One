package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.BlockBoundingBoxListener;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;

public class EventBlockBoundingBox extends AbstractEvent<BlockBoundingBoxListener> {
   public static final int ID = 3;
   private C_32594356 blockPos;
   private C_81592558 block;
   private C_82690114 boundingBox;

   public C_82690114 getBoundingBox() {
      return this.boundingBox;
   }

   public void setBlock(C_81592558 block2) {
      this.block = block2;
   }

   public void setBlockPos(C_32594356 pos) {
      this.blockPos = pos;
   }

   public EventBlockBoundingBox(C_82690114 box, C_81592558 block2, C_32594356 pos) {
      this.boundingBox = box;
      this.block = block2;
      this.blockPos = pos;
   }

   public C_32594356 getBlockPos() {
      return this.blockPos;
   }

   private void reset(C_82690114 box, C_81592558 block2, C_32594356 pos) {
      this.boundingBox = box;
      this.block = block2;
      this.blockPos = pos;
   }

   public EventBlockBoundingBox() {
   }

   public void setBoundingBox(C_82690114 box) {
      this.boundingBox = box;
   }

   public void call(BlockBoundingBoxListener listener) {
      listener.onBlockBoundingBox(this);
   }

   public C_81592558 getBlock() {
      return this.block;
   }
}
