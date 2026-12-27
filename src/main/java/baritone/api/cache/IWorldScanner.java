package baritone.api.cache;

import baritone.api.utils.BlockOptionalMetaLookup;
import baritone.api.utils.IPlayerContext;
import baritone.utils.ChunkPos;
import java.util.List;
import net.minecraft.block.Block;

public interface IWorldScanner {
   default List scanChunk2(IPlayerContext playerContext, List list, ChunkPos chunkPos, int n, int n2) {
      return this.scanChunk(playerContext, new BlockOptionalMetaLookup(list), chunkPos, n, n2);
   }

   int repack(IPlayerContext var1);

   default List scanChunkRadius2(IPlayerContext playerContext, List list, int n, int n2, int n3) {
      return this.scanChunkRadius(playerContext, new BlockOptionalMetaLookup((Block[])list.toArray(new Block[0])), n, n2, n3);
   }

   List scanChunk(IPlayerContext var1, BlockOptionalMetaLookup var2, ChunkPos var3, int var4, int var5);

   List scanChunkRadius(IPlayerContext var1, BlockOptionalMetaLookup var2, int var3, int var4, int var5);

   int repack(IPlayerContext var1, int var2);
}
