package baritone.api.utils;

import com.google.common.collect.ImmutableSet;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88708284;

public class BlockOptionalMetaLookup {
   private final ImmutableSet blockSet;
   private final ImmutableSet blockStateSet;
   private final ImmutableSet stackHashes;
   private final BlockOptionalMeta[] boms;

   public boolean has3(C_15815210 state) {
      return this.blockStateSet.contains(state);
   }

   @Override
   public String toString() {
      return String.format("BlockOptionalMetaLookup{%s}", Arrays.toString((Object[])this.boms));
   }

   public BlockOptionalMetaLookup(List<C_81592558> list) {
      this((BlockOptionalMeta[])list.stream().map(obj -> new BlockOptionalMeta(obj)).toArray(size -> new BlockOptionalMeta[size]));
   }

   public BlockOptionalMetaLookup(C_81592558[] blocks) {
      this(Stream.of(blocks).map(BlockOptionalMeta::new).toArray(BlockOptionalMeta[]::new));
   }

   public BlockOptionalMetaLookup(BlockOptionalMeta[] blockOptionalMetas) {
      this.boms = blockOptionalMetas;
      HashSet set = new HashSet();
      HashSet set2 = new HashSet();
      HashSet set3 = new HashSet();

      for (BlockOptionalMeta blockOptionalMeta : blockOptionalMetas) {
         set.add(blockOptionalMeta.getBlock());
         set2.add(blockOptionalMeta.getBlock().m_52891069());
      }

      this.blockSet = ImmutableSet.copyOf(set);
      this.blockStateSet = ImmutableSet.copyOf(set2);
      this.stackHashes = ImmutableSet.copyOf(set3);
   }

   public BlockOptionalMetaLookup(String[] strings) {
      this(Stream.of(strings).map(BlockOptionalMeta::new).toArray(BlockOptionalMeta[]::new));
   }

   public boolean has(C_88708284 stack) {
      int cachedItemHash = stack.getCachedItemHash();
      return this.stackHashes.contains(cachedItemHash) || this.stackHashes.contains(cachedItemHash - stack.m_30227787());
   }

   public boolean has2(C_81592558 block) {
      return this.blockSet.contains(block);
   }

   public List<BlockOptionalMeta> blocks() {
      return Arrays.asList(this.boms);
   }
}
