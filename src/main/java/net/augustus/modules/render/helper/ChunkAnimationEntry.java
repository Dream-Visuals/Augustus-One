package net.augustus.modules.render.helper;

import net.minecraft.util.math.Direction;

public final class ChunkAnimationEntry {
   public long startTimeMs;
   public Direction slideDirection;

   public ChunkAnimationEntry(long l, Direction facing) {
      this.startTimeMs = l;
      this.slideDirection = facing;
   }
}
