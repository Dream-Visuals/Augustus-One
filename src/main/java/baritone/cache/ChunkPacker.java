package baritone.cache;

import baritone.api.utils.BlockUtils;
import baritone.pathing.movement.MovementHelper;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_21700931;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_58157882;
import net.minecraft.unmapped.C_65583979;
import net.minecraft.unmapped.C_81592558;

public final class ChunkPacker {
   private static CachedBlockType getBlockType(C_15815210 state, C_14917579 chunk, int n, int n2, int n3) {
      C_81592558 block = state.m_41958956();
      if (block != C_53524147.f_21368115 && block != C_53524147.f_05793737) {
         if (!MovementHelper.avoidWalkingInto(block) && !MovementHelper.isBottomSlab(state)) {
            return block != C_53524147.f_11276734 && !(block instanceof C_21700931) && !(block instanceof C_65583979) && !(block instanceof C_58157882)
               ? CachedBlockType.SOLID
               : CachedBlockType.AIR;
         } else {
            return CachedBlockType.AVOID;
         }
      } else if (MovementHelper.possiblyFlowing(state)) {
         return CachedBlockType.AVOID;
      } else if ((n == 15 || !MovementHelper.possiblyFlowing(chunk.getBlockState(n + 1, n2, n3)))
         && (n == 0 || !MovementHelper.possiblyFlowing(chunk.getBlockState(n - 1, n2, n3)))
         && (n3 == 15 || !MovementHelper.possiblyFlowing(chunk.getBlockState(n, n2, n3 + 1)))
         && (n3 == 0 || !MovementHelper.possiblyFlowing(chunk.getBlockState(n, n2, n3 - 1)))) {
         return n != 0 && n != 15 && n3 != 0 && n3 != 15 ? CachedBlockType.WATER : CachedBlockType.AVOID;
      } else {
         return CachedBlockType.AVOID;
      }
   }

   private ChunkPacker() {
   }

   public static CachedChunk pack(C_14917579 chunk) {
      HashMap<String, java.util.List<C_32594356>> map = new HashMap();
      BitSet bitSet = new BitSet(131072);

      try {
         C_56057114[] blockStorageArray = chunk.m_38475086();

         for (int i = 0; i < 16; i++) {
            if (blockStorageArray[i] != null) {
               int n = i << 4;

               for (int j = 0; j < 16; j++) {
                  int n2 = j | n;

                  for (int k = 0; k < 16; k++) {
                     for (int m = 0; m < 16; m++) {
                        int positionIndex = CachedChunk.getPositionIndex(m, n2, k);
                        C_15815210 blockState = chunk.getBlockState(m, j, k);
                        boolean[] bits = getBlockType(blockState, chunk, m, n2, k).getBits();
                        bitSet.set(positionIndex, bits[0]);
                        bitSet.set(positionIndex + 1, bits[1]);
                        C_81592558 block = blockState.m_41958956();
                        if (CachedChunk.BLOCKS_TO_KEEP_TRACK_OF.contains(block)) {
                           map.computeIfAbsent(BlockUtils.blockToString(block), obj -> new ArrayList<>()).add(new C_32594356(m, n2, k));
                        }
                     }
                  }
               }
            }
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

      C_15815210[] states = new C_15815210[256];

      for (int idx = 0; idx < 16; idx++) {
         column:
         for (int index = 0; index < 16; index++) {
            for (int i2 = 255; i2 >= 0; i2--) {
               int positionIndex2 = CachedChunk.getPositionIndex(index, i2, idx);
               if (bitSet.get(positionIndex2) || bitSet.get(positionIndex2 + 1)) {
                  states[idx << 4 | index] = chunk.getBlockState(index, i2, idx);
                  continue column;
               }
            }

            states[idx << 4 | index] = C_53524147.f_11276734.m_52891069();
         }
      }

      return new CachedChunk(chunk.f_61945954, chunk.f_46577147, bitSet, states, map, System.currentTimeMillis());
   }

   public static C_15815210 getBlockState(CachedBlockType cachedBlockType, int n) {
      switch (cachedBlockType) {
         case AIR:
            return C_53524147.f_11276734.m_52891069();
         case WATER:
            return C_53524147.f_21368115.m_52891069();
         case AVOID:
            return C_53524147.f_01150505.m_52891069();
         case SOLID:
            switch (n) {
               case -1:
                  return C_53524147.f_27272123.m_52891069();
               case 0:
               default:
                  return C_53524147.f_55862445.m_52891069();
               case 1:
                  return C_53524147.f_97447241.m_52891069();
            }
         default:
            return null;
      }
   }
}
