package net.augustus.utils.rotation;

import net.minecraft.unmapped.C_60248056;
import net.minecraft.unmapped.C_81592558;

public class FullBlockRaytraceFilter {
   public static final FullBlockRaytraceFilter INSTANCE = new FullBlockRaytraceFilter();
   private boolean active = false;

   public void enable() {
      this.active = true;
   }

   public boolean isBlockRaytraceable(C_81592558 block) {
      if (!this.active) {
         return true;
      } else {
         return block instanceof C_60248056
            ? false
            : block.m_48635736() == 0.0
               && block.m_87001552() == 0.0
               && block.m_31019677() == 0.0
               && block.m_00876361() == 1.0
               && block.m_34246495() == 1.0
               && block.m_61749209() == 1.0;
      }
   }

   private FullBlockRaytraceFilter() {
   }

   public void disable() {
      this.active = false;
   }
}
