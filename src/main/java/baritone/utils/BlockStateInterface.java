package baritone.utils;

import baritone.Baritone;
import baritone.api.utils.IPlayerContext;
import baritone.cache.CachedRegion;
import baritone.cache.WorldData;
import baritone.utils.pathing.BetterWorldBorder;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_30731159;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_32594356.C_55814880;

public class BlockStateInterface {
   private final Long2ObjectMap loadedChunks;
   private final WorldData worldData;
   public final C_55814880 isPassableBlockPos;
   public final C_46108969 access;
   public final BetterWorldBorder worldBorder;
   private C_14917579 prev = null;
   private CachedRegion prevCached = null;
   private final boolean useTheRealWorld;
   private static final C_15815210 AIR = C_53524147.f_11276734.m_52891069();

   public static C_81592558 getBlock(IPlayerContext playerContext, C_32594356 pos) {
      return get(playerContext, pos).m_41958956();
   }

   public C_15815210 get0(C_32594356 pos) {
      return this.get0(pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
   }

   public C_15815210 get0(int n, int n2, int n3) {
      if (n2 >= 0 && n2 < 256) {
         if (this.useTheRealWorld) {
            C_14917579 prev2 = this.prev;
            if (prev2 != null && prev2.f_61945954 == n >> 4 && prev2.f_46577147 == n3 >> 4) {
               return prev2.getBlockState(n, n2, n3);
            }

            C_14917579 chunk = (C_14917579)this.loadedChunks.get(ChunkPos.asLong(n >> 4, n3 >> 4));
            if (chunk != null && chunk.m_78175674()) {
               this.prev = chunk;
               return chunk.getBlockState(n, n2, n3);
            }
         }

         CachedRegion prevCached2 = this.prevCached;
         if (prevCached2 == null || prevCached2.getX() != n >> 9 || prevCached2.getZ() != n3 >> 9) {
            if (this.worldData == null) {
               return AIR;
            }

            CachedRegion region2 = this.worldData.cache.getRegion2(n >> 9, n3 >> 9);
            if (region2 == null) {
               return AIR;
            }

            this.prevCached = region2;
            prevCached2 = region2;
         }

         C_15815210 block = prevCached2.getBlock(n & 511, n2, n3 & 511);
         return block == null ? AIR : block;
      } else {
         return AIR;
      }
   }

   public static C_15815210 get(IPlayerContext playerContext, C_32594356 pos) {
      return new BlockStateInterface(playerContext).get0(pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
   }

   public boolean isLoaded(int n, int n2) {
      C_14917579 prev2 = this.prev;
      if (prev2 != null && prev2.f_61945954 == n >> 4 && prev2.f_46577147 == n2 >> 4) {
         return true;
      } else {
         prev2 = (C_14917579)this.loadedChunks.get(ChunkPos.asLong(n >> 4, n2 >> 4));
         if (prev2 != null && prev2.m_78175674()) {
            this.prev = prev2;
            return true;
         } else {
            CachedRegion prevCached2 = this.prevCached;
            if (prevCached2 != null && prevCached2.getX() == n >> 9 && prevCached2.getZ() == n2 >> 9) {
               return prevCached2.isCached(n & 511, n2 & 511);
            } else if (this.worldData == null) {
               return false;
            } else {
               prevCached2 = this.worldData.cache.getRegion2(n >> 9, n2 >> 9);
               if (prevCached2 == null) {
                  return false;
               } else {
                  this.prevCached = prevCached2;
                  return prevCached2.isCached(n & 511, n2 & 511);
               }
            }
         }
      }
   }

   public BlockStateInterface(IPlayerContext playerContext, boolean flag) {
      C_64041439 world = playerContext.world();
      this.worldBorder = new BetterWorldBorder(world.m_03846112());
      this.worldData = (WorldData)playerContext.worldData();
      Long2ObjectOpenHashMap long2ObjectOpenHashMap = new Long2ObjectOpenHashMap();

      for (long l : ((C_30731159)world.m_42764957()).f_83617896.getKeys()) {
         long2ObjectOpenHashMap.put(l, ((C_30731159)world.m_42764957()).f_83617896.m_92517267(l));
      }

      if (flag) {
         this.loadedChunks = new Long2ObjectOpenHashMap(long2ObjectOpenHashMap);
      } else {
         this.loadedChunks = long2ObjectOpenHashMap;
      }

      this.useTheRealWorld = !(Boolean)Baritone.settings().pathThroughCachedOnly.value;
      if (!playerContext.getMc().m_33616981()) {
         throw new IllegalStateException();
      } else {
         this.isPassableBlockPos = new C_55814880();
         this.access = new BlockStateInterfaceAccessWrapper(this, world);
      }
   }

   public boolean worldContainsLoadedChunk(int n, int n2) {
      return this.loadedChunks.containsKey(ChunkPos.asLong(n >> 4, n2 >> 4));
   }

   public BlockStateInterface(IPlayerContext playerContext) {
      this(playerContext, false);
   }
}
