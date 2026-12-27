package net.augustus.utils.rotation;

import net.minecraft.block.Block;
import net.minecraft.block.SlabBlock;

public class FullBlockRaytraceFilter {
   public static final FullBlockRaytraceFilter INSTANCE = new FullBlockRaytraceFilter();
   private boolean active = false;

   public void enable() {
      this.active = true;
   }

   public boolean isBlockRaytraceable(Block block) {
      if (!this.active) {
         return true;
      } else {
         return block instanceof SlabBlock
            ? false
            : block.getMinX() == 0.0
               && block.getMinY() == 0.0
               && block.getMinZ() == 0.0
               && block.getMaxX() == 1.0
               && block.getMaxY() == 1.0
               && block.getMaxZ() == 1.0;
      }
   }

   private FullBlockRaytraceFilter() {
   }

   public void disable() {
      this.active = false;
   }
}
