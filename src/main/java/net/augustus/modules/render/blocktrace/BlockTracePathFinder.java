package net.augustus.modules.render.blocktrace;

import java.util.HashMap;
import java.util.PriorityQueue;
import net.augustus.utils.interfaces.MC;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_75957563;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_94584382;

public class BlockTracePathFinder {
   public static BlockTraceNode findPath(TraceBlockPos traceBlockPos, TraceBlockPos traceBlockPos2, int n) {
      HashMap map = new HashMap();
      PriorityQueue priorityQueue = new PriorityQueue();
      BlockTraceNode blockTraceNode = new BlockTraceNode(
         traceBlockPos,
         0.0F,
         (float)Math.sqrt(
            new C_94584382(
                  traceBlockPos.getBlockPos().m_32364273() + 0.5,
                  traceBlockPos.getBlockPos().m_62825721() + 0.5,
                  traceBlockPos.getBlockPos().m_23514936() + 0.5
               )
               .m_74339345(
                  new C_94584382(
                     traceBlockPos2.getBlockPos().m_32364273() + 0.5,
                     traceBlockPos2.getBlockPos().m_62825721() + 0.5,
                     traceBlockPos2.getBlockPos().m_23514936() + 0.5
                  )
               )
         ),
         null,
         n
      );
      map.put(traceBlockPos.getBlockPos(), blockTraceNode);
      priorityQueue.add(blockTraceNode);

      for (int i = 0; !priorityQueue.isEmpty(); i++) {
         BlockTraceNode blockTraceNode2 = (BlockTraceNode)priorityQueue.poll();
         if (blockTraceNode2.getTraceBlockPos().getBlockPos().equalsPos(traceBlockPos2.getBlockPos())) {
            return blockTraceNode2;
         }

         for (TraceBlockPos traceBlockPos4 : blockTraceNode2.getNeighbors()) {
            C_81592558 block = Minecraft.m_20213497().f_26407825.m_77852500(traceBlockPos4.getBlockPos()).m_41958956();
            float f = block.equals(C_53524147.f_00815087)
               ? 100000.0F
               : (
                  block instanceof C_75957563
                     ? 0.0F
                     : (
                        block.m_80029306() == C_89604096.f_74758574
                           ? 1.0E-7F
                           : 1.0F - block.m_04780401(MC.mc.f_28396371, MC.mc.f_26407825, traceBlockPos4.getBlockPos())
                     )
               );
            if (f != 2.1474836E9F) {
               float f2 = blockTraceNode2.getGCost() + f;
               BlockTraceNode blockTraceNode3 = (BlockTraceNode)map.get(traceBlockPos4.getBlockPos());
               if (blockTraceNode3 == null) {
                  float f3 = (float)Math.sqrt(
                     new C_94584382(
                           traceBlockPos4.getBlockPos().m_32364273() + 0.5,
                           traceBlockPos4.getBlockPos().m_62825721() + 0.5,
                           traceBlockPos4.getBlockPos().m_23514936() + 0.5
                        )
                        .m_74339345(
                           new C_94584382(
                              traceBlockPos2.getBlockPos().m_32364273() + 0.5,
                              traceBlockPos2.getBlockPos().m_62825721() + 0.5,
                              traceBlockPos2.getBlockPos().m_23514936() + 0.5
                           )
                        )
                  );
                  blockTraceNode3 = new BlockTraceNode(traceBlockPos4, f2, f3, blockTraceNode2, n);
                  map.put(traceBlockPos4.getBlockPos(), blockTraceNode3);
                  priorityQueue.add(blockTraceNode3);
               } else if (f2 < blockTraceNode3.getGCost()) {
                  blockTraceNode3.setGCost(f2);
                  blockTraceNode3.setBlockTraceNode(blockTraceNode2);
                  priorityQueue.remove(blockTraceNode3);
                  priorityQueue.add(blockTraceNode3);
               }
            }
         }

         if (i > 5000) {
            return null;
         }
      }

      System.err.println("No Way Found");
      return null;
   }
}
