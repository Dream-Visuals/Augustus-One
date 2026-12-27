package net.augustus.modules.render.helper;

import net.minecraft.unmapped.C_28786548;

public final class ChunkAnimationEntry {
   public long startTimeMs;
   public C_28786548 slideDirection;

   public ChunkAnimationEntry(long l, C_28786548 facing) {
      this.startTimeMs = l;
      this.slideDirection = facing;
   }
}
