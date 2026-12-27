package net.augustus.modules.render.blocktrace;

import net.minecraft.unmapped.C_32594356;

public class TraceBlockPos {
   private final C_32594356 blockPos;

   public TraceBlockPos(C_32594356 pos) {
      this.blockPos = pos;
   }

   public C_32594356 getBlockPos() {
      return this.blockPos;
   }
}
