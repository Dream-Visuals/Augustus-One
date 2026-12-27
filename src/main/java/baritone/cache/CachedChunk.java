package baritone.cache;

import baritone.api.utils.BlockUtils;
import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_81592558;

public final class CachedChunk {
   public static final ImmutableSet<C_81592558> BLOCKS_TO_KEEP_TRACK_OF = ImmutableSet.of(
      C_53524147.f_17806193,
      C_53524147.f_45360289,
      C_53524147.f_20528538,
      C_53524147.f_44006784,
      C_53524147.f_51466771,
      C_53524147.f_28383203,
      new C_81592558[]{
         C_53524147.f_11987800,
         C_53524147.f_59963875,
         C_53524147.f_00206270,
         C_53524147.f_01692748,
         C_53524147.f_70574719,
         C_53524147.f_22202424,
         C_53524147.f_07130137,
         C_53524147.f_81688932,
         C_53524147.f_30578792,
         C_53524147.f_61541155,
         C_53524147.f_61406304,
         C_53524147.f_51068321,
         C_53524147.f_04109562,
         C_53524147.f_87574582,
         C_53524147.f_05879042,
         C_53524147.f_97410861,
         C_53524147.f_43394770,
         C_53524147.f_35584655,
         C_53524147.f_86891379,
         C_53524147.f_45012908,
         C_53524147.f_72030004,
         C_53524147.f_29789050,
         C_53524147.f_30632547
      }
   );
   public static final int BITS_PER_CHUNK = 131072;
   public static final int BYTES_PER_CHUNK = 16384;
   public final int x;
   public final int z;
   private final BitSet data;
   private final Int2ObjectOpenHashMap specialBlockLookup;
   private final C_15815210[] topBlocks;
   private final int[] heightMap;
   private final Map<String, List<C_32594356>> specialBlocks;
   public final long timestamp;

   public final byte[] toByteArray() {
      return this.data.toByteArray();
   }

   public final C_15815210 getBlock(int n, int n2, int n3, int n4) {
      int positionIndex = getPositionIndex(n, n2, n3);
      CachedBlockType blockType = this.getBlockType(positionIndex);
      int n5 = n3 << 4 | n;
      if (this.heightMap[n5] == n2 && blockType != CachedBlockType.AVOID) {
         return this.topBlocks[n5];
      } else {
         if (this.specialBlockLookup != null) {
            String str = (String)this.specialBlockLookup.get(positionIndex);
            if (str != null) {
               return BlockUtils.stringToBlockRequired(str).m_52891069();
            }
         }

         if (blockType == CachedBlockType.SOLID) {
            if (n2 == 127 && n4 == -1) {
               return C_53524147.f_00815087.m_52891069();
            }

            if (n2 < 5 && n4 == 0) {
               return C_53524147.f_17954586.m_52891069();
            }
         }

         return ChunkPacker.getBlockState(blockType, n4);
      }
   }

   public final C_15815210[] getTopBlocks() {
      return this.topBlocks;
   }

   private final void populateSpecialBlockLookup() {
      for (Entry<String, List<C_32594356>> entry : this.specialBlocks.entrySet()) {
         for (C_32594356 pos : entry.getValue()) {
            this.specialBlockLookup.put(getPositionIndex(pos.m_32364273(), pos.m_62825721(), pos.m_23514936()), entry.getKey());
         }
      }
   }

   public final ArrayList getLocationsOf(String str) {
      if (this.specialBlocks.get(str) == null) {
         return null;
      } else {
         ArrayList list = new ArrayList();

         for (C_32594356 pos : this.specialBlocks.get(str)) {
            list.add(new C_32594356(pos.m_32364273() + this.x * 16, pos.m_62825721(), pos.m_23514936() + this.z * 16));
         }

         return list;
      }
   }

   public static int getPositionIndex(int n, int n2, int n3) {
      return n << 1 | n3 << 5 | n2 << 9;
   }

   private void calculateHeightMap() {
      for (int i = 0; i < 16; i++) {
         for (int j = 0; j < 16; j++) {
            int n = i << 4 | j;
            this.heightMap[n] = 0;

            for (int k = 256; k >= 0; k--) {
               int positionIndex = getPositionIndex(j, k, i);
               if (this.data.get(positionIndex) || this.data.get(positionIndex + 1)) {
                  this.heightMap[n] = k;
                  break;
               }
            }
         }
      }
   }

   public final Map<String, List<C_32594356>> getSpecialBlocks() {
      return this.specialBlocks;
   }

   public CachedChunk(int n, int n2, BitSet bitSet, C_15815210[] states, Map<String, List<C_32594356>> map, long l) {
      validate(bitSet);
      this.x = n;
      this.z = n2;
      this.data = bitSet;
      this.topBlocks = states;
      this.heightMap = new int[256];
      this.specialBlocks = map;
      this.timestamp = l;
      if (map.isEmpty()) {
         this.specialBlockLookup = null;
      } else {
         this.specialBlockLookup = new Int2ObjectOpenHashMap();
         this.populateSpecialBlockLookup();
      }

      this.calculateHeightMap();
   }

   private static void validate(BitSet bitSet) {
      if (bitSet.size() > 131072) {
         throw new IllegalArgumentException("BitSet of invalid length provided");
      }
   }

   private CachedBlockType getBlockType(int n) {
      return CachedBlockType.getByBits(this.data.get(n), this.data.get(n + 1));
   }
}
