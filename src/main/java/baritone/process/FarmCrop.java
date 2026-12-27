package baritone.process;

import baritone.Baritone;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CactusBlock;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.block.SugarCaneBlock;
import net.minecraft.block.WheatBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public enum FarmCrop {
   WHEAT((WheatBlock)Blocks.WHEAT),
   CARROTS((WheatBlock)Blocks.CARROTS),
   POTATOES((WheatBlock)Blocks.POTATOES),
   PUMPKIN(Blocks.PUMPKIN, obj -> true),
   MELON(Blocks.MELON_BLOCK, obj -> true),
   NETHERWART(Blocks.NETHER_WART, obj -> ((Integer)((BlockState)obj).get(NetherWartBlock.AGE)) >= 3),
   COCOA(Blocks.COCOA, obj -> ((Integer)((BlockState)obj).get(CocoaBlock.AGE)) >= 2),
   SUGARCANE(Blocks.REEDS, null) {
      @Override
      public boolean readyToHarvest(World world, BlockPos pos, BlockState state) {
         return (Boolean)Baritone.settings().replantCrops.value ? world.getBlockState(pos.down()).getBlock() instanceof SugarCaneBlock : true;
      }
   },
   CACTUS(Blocks.CACTUS, null) {
      @Override
      public boolean readyToHarvest(World world, BlockPos pos, BlockState state) {
         return (Boolean)Baritone.settings().replantCrops.value ? world.getBlockState(pos.down()).getBlock() instanceof CactusBlock : true;
      }
   };

   public final Block block;
   public final Predicate readyToHarvest;

   FarmCrop(Block block2, Predicate predicate) {
      this.block = block2;
      this.readyToHarvest = predicate;
   }

   FarmCrop(WheatBlock blockCrops) {
      this(blockCrops, obj -> ((Integer)((BlockState)obj).get(WheatBlock.AGE)) >= 7);
   }

   public boolean readyToHarvest(World world, BlockPos pos, BlockState state) {
      return this.readyToHarvest.test(state);
   }
}
