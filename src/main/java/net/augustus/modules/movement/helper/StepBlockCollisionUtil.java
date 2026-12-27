package net.augustus.modules.movement.helper;

import net.augustus.modules.render.blocktrace.TraceBlockPos;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;

public class StepBlockCollisionUtil implements MC {
   public static int calculateStepTransitionCost(TraceBlockPos traceBlockPos, TraceBlockPos traceBlockPos2) {
      C_32594356 blockPos = traceBlockPos.getBlockPos();
      C_32594356 blockPos2 = traceBlockPos2.getBlockPos();
      int n = blockPos2.m_32364273() - blockPos.m_32364273();
      int n2 = blockPos2.m_62825721() - blockPos.m_62825721();
      int n3 = blockPos2.m_23514936() - blockPos.m_23514936();
      if (!blockPos2.equalsXZ(blockPos)
         && isSolidBlock(blockPos2)
         && !isSolidBlock(blockPos2.m_78204897(0, 1, 0))
         && !isSolidBlock(blockPos2.m_78204897(0, 2, 0))) {
         if (n != 0 && n3 != 0) {
            if (!isSolidBlock(blockPos.m_78204897(0, 1, n3)) && !isSolidBlock(blockPos.m_78204897(0, 2, n3))
               || !isSolidBlock(blockPos.m_78204897(n, 1, 0)) && !isSolidBlock(blockPos.m_78204897(n, 2, 0))) {
               if (n2 == -1) {
                  if (!isSolidBlock(blockPos2.m_78204897(0, 3, 0))) {
                     return 14;
                  }
               } else {
                  if (n2 != 1) {
                     byte b = 10;
                     if (n != 0 && n3 != 0) {
                        b = 13;
                     }

                     return b;
                  }

                  if (!isSolidBlock(blockPos.m_78204897(0, 3, 0)) && !isSolidBlock(blockPos.m_78204897(0, 2, 0))) {
                     return 14;
                  }
               }
            }
         } else if (n2 == -1) {
            if (!isSolidBlock(blockPos2.m_78204897(0, 3, 0))) {
               return 14;
            }
         } else {
            if (n2 != 1) {
               byte b2 = 10;
               if (n != 0 && n3 != 0) {
                  b2 = 13;
               }

               return b2;
            }

            if (!isSolidBlock(blockPos.m_78204897(0, 3, 0)) && !isSolidBlock(blockPos.m_78204897(0, 2, 0))) {
               return 14;
            }
         }
      }

      return Integer.MAX_VALUE;
   }

   public static boolean isSolidBlock(C_32594356 pos) {
      C_15815210 blockState = mc.f_26407825.m_77852500(pos);
      return blockState.m_41958956().getCollisionBoundingBox(mc.f_26407825, blockState, pos.m_32364273(), pos.m_62825721(), pos.m_23514936()) != null;
   }
}
