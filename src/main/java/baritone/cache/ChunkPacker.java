package baritone.cache;

import baritone.api.utils.BlockUtils;
import baritone.pathing.movement.MovementHelper;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;

public final class ChunkPacker {
   private static CachedBlockType getBlockType(BlockState state, WorldChunk chunk, int n, int n2, int n3) {
      Block block = state.getBlock();
      if (block != Blocks.WATER && block != Blocks.FLOWING_WATER) {
         if (!MovementHelper.avoidWalkingInto(block) && !MovementHelper.isBottomSlab(state)) {
            return block != Blocks.AIR && !(block instanceof TallPlantBlock) && !(block instanceof DoublePlantBlock) && !(block instanceof FlowerBlock)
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

   public static CachedChunk pack(WorldChunk chunk) {
      HashMap map = new HashMap();
      BitSet bitSet = new BitSet(131072);

      try {
         WorldChunkSection[] blockStorageArray = chunk.getSections();

         for (int i = 0; i < 16; i++) {
            if (blockStorageArray[i] != null) {
               int n = i << 4;

               for (int j = 0; j < 16; j++) {
                  int n2 = j | n;

                  for (int k = 0; k < 16; k++) {
                     for (int m = 0; m < 16; m++) {
                        int positionIndex = CachedChunk.getPositionIndex(m, n2, k);
                        BlockState blockState = chunk.getBlockState(m, j, k);
                        boolean[] bits = getBlockType(blockState, chunk, m, n2, k).getBits();
                        bitSet.set(positionIndex, bits[0]);
                        bitSet.set(positionIndex + 1, bits[1]);
                        Block block = blockState.getBlock();
                        if (CachedChunk.BLOCKS_TO_KEEP_TRACK_OF.contains(block)) {
                           ((java.util.Collection)map.computeIfAbsent(BlockUtils.blockToString(block), obj -> new ArrayList<>())).add(new BlockPos(m, n2, k));
                        }
                     }
                  }
               }
            }
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

      BlockState[] states = new BlockState[256];

      for (int idx = 0; idx < 16; idx++) {
         label57:
         for (int index = 0; index < 16; index++) {
            for (int i2 = 255; i2 >= 0; i2--) {
               int positionIndex2 = CachedChunk.getPositionIndex(index, i2, idx);
               if (bitSet.get(positionIndex2) || bitSet.get(positionIndex2 + 1)) {
                  states[idx << 4 | index] = chunk.getBlockState(index, i2, idx);
                  continue label57;
               }
            }

            states[idx << 4 | index] = Blocks.AIR.defaultState();
         }
      }

      return new CachedChunk(chunk.chunkX, chunk.chunkZ, bitSet, states, map, System.currentTimeMillis());
   }

   public static BlockState getBlockState(CachedBlockType cachedBlockType, int n) {
      switch (cachedBlockType) {
         case AIR:
            return Blocks.AIR.defaultState();
         case WATER:
            return Blocks.WATER.defaultState();
         case AVOID:
            return Blocks.LAVA.defaultState();
         case SOLID:
            switch (n) {
               case -1:
                  return Blocks.NETHERRACK.defaultState();
               case 0:
               default:
                  return Blocks.STONE.defaultState();
               case 1:
                  return Blocks.END_STONE.defaultState();
            }
         default:
            return null;
      }
   }
}
