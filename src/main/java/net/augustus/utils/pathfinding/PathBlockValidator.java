package net.augustus.utils.pathfinding;

import net.minecraft.block.AbstractLeavesBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CarpetBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.EndPortalBlock;
import net.minecraft.block.IceBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.chunk.WorldChunk;

public class PathBlockValidator {
   public static boolean canStandAt(
      World world,
      int n,
      int n2,
      int n3,
      BlockState state,
      WorldChunk chunk,
      PathfinderResultRef pathfinderResultRef,
      PathfinderResultRef pathfinderResultRef2,
      int n4,
      int n5,
      int n6,
      boolean flag,
      boolean flag2,
      boolean flag3
   ) {
      boolean isBlockPassable = isBlockPassable(world, n, n2, n3, state, n4, n5, n6, 1.0, flag, flag3);
      if (!isBlockPassable) {
         Block block = state.getBlock();
         if (block instanceof StairsBlock) {
            if (n4 == Integer.MAX_VALUE) {
               return true;
            }

            if (AStarPathFinder.isStandingGroundCached(pathfinderResultRef, pathfinderResultRef2, n4, n5, n6, flag, flag2, world.getBlockState2(n4, n5, n6))) {
               Vec3i directionVec = ((net.minecraft.util.math.Direction)state.get(StairsBlock.FACING)).getNormal();
               int n7 = n - n4;
               int n8 = n2 - n5;
               int n9 = n3 - n6;
               if ((directionVec.getY() == n8 ? (directionVec.getZ() == n9 ? directionVec.getX() - n7 : directionVec.getZ() - n9) : directionVec.getY() - n8)
                  == 0) {
                  isBlockPassable = true;
               }
            }
         }

         if (block instanceof SnowLayerBlock) {
            isBlockPassable = ((Integer)state.get(SnowLayerBlock.LAYERS)) < 5;
         }
      }

      return isBlockPassable && isBlockPassable(world, n, n2 + 1, n3, chunk.getBlockState(n, n2 + 1, n3), n4, n5 + 1, n6, 0.8, flag, flag3);
   }

   public static boolean isFlowingLiquid(BlockState state) {
      return state.getBlock() instanceof LiquidBlock && ((Integer)state.get(LiquidBlock.LEVEL)) != 0;
   }

   public static boolean canPassThroughTwoTall(
      World world, int n, int n2, int n3, BlockState state, int n4, int n5, int n6, boolean flag, boolean flag2, boolean flag3, boolean flag4
   ) {
      boolean isBlockPassable = isBlockPassable(world, n, n2, n3, state, n4, n5, n6, 1.0, flag2, flag3, flag4);
      if (!isBlockPassable) {
         Block block = state.getBlock();
         if (block instanceof StairsBlock) {
            if (n4 == Integer.MAX_VALUE) {
               return true;
            }

            if (flag) {
               Vec3i directionVec = ((net.minecraft.util.math.Direction)state.get(StairsBlock.FACING)).getNormal();
               int n7 = n - n4;
               int n8 = n2 - n5;
               int n9 = n3 - n6;
               if ((directionVec.getY() == n8 ? (directionVec.getZ() == n9 ? directionVec.getX() - n7 : directionVec.getZ() - n9) : directionVec.getY() - n8)
                  == 0) {
                  isBlockPassable = true;
               }
            }
         } else if (block instanceof SnowLayerBlock) {
            isBlockPassable = ((Integer)state.get(SnowLayerBlock.LAYERS)) < 5;
         }
      }

      return isBlockPassable && isBlockPassable(world, n, n2 + 1, n3, world.getBlockState2(n, n2 + 1, n3), n4, n5 + 1, n6, 0.8, flag2, flag3, flag4);
   }

   public static boolean isBlockPassable(
      World world, int n, int n2, int n3, BlockState state, int n4, int n5, int n6, double d, boolean flag, boolean flag2, boolean flag3
   ) {
      Block block = state.getBlock();
      if (block == Blocks.AIR) {
         return true;
      }

      if (d == 0.8 && block instanceof CarpetBlock) {
         return false;
      }

      if (!(block instanceof TrapdoorBlock) && !(block instanceof DoorBlock)) {
         if (block == Blocks.WEB) {
            return !flag3;
         } else if (block == Blocks.FIRE || block == Blocks.TRIPWIRE || block == Blocks.COCOA || block instanceof EndPortalBlock || block instanceof SkullBlock
            )
          {
            return false;
         } else if (flag3 && block instanceof LiquidBlock) {
            return false;
         } else if (block == Blocks.LADDER) {
            Vec3i directionVec = ((net.minecraft.util.math.Direction)state.get(LadderBlock.FACING)).getNormal();
            return Math.signum(directionVec.getX()) != Math.signum(n - n4) || Math.signum(directionVec.getZ()) != Math.signum(n3 - n6);
         } else {
            return block.isPassable(world, n, n2, n3) || block.getMaterial() == Material.LAVA;
         }
      } else {
         if (flag2) {
            return false;
         }

         if (n4 == Integer.MAX_VALUE) {
            return true;
         }

         Box collisionBoundingBox = state.getBlock().getCollisionBoundingBox(world, state, n, n2, n3);
         Box box = new Box(n4 + 0.5 - 0.3, n5 + d == 1.0 ? 0.0626F : 0.0, n6 + 0.5 - 0.3, n4 + 0.5 + 0.3, n5 + d, n6 + 0.5 + 0.3);
         return collisionBoundingBox.intersectX(box, (n - n4) * 2) == (n - n4) * 2 && collisionBoundingBox.intersectZ(box, (n3 - n6) * 2) == (n3 - n6) * 2;
      }
   }

   public static boolean isStandableBlock(WorldView world, int n, int n2, int n3, boolean flag, boolean flag2, BlockState state) {
      Block block = state.getBlock();
      if (block == Blocks.AIR) {
         return false;
      }

      if (block.isSolid()) {
         return true;
      }

      if (block == Blocks.LADDER) {
         return true;
      }

      if (block == Blocks.FARMLAND) {
         return true;
      }

      if (block == Blocks.ENDER_CHEST || block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST) {
         return true;
      }

      if (block instanceof TrapdoorBlock) {
         return !((Boolean)state.get(TrapdoorBlock.OPEN));
      }

      if (!isWater(block)) {
         if (block.getMaterial() == Material.GLASS || block == Blocks.TNT || block.getMaterial() == Material.ICE || block == Blocks.CACTUS) {
            return true;
         } else if (block instanceof AbstractLeavesBlock) {
            return true;
         } else if (block instanceof SlabBlock) {
            return true;
         } else {
            return block instanceof IceBlock ? true : block instanceof StairsBlock;
         }
      } else {
         Block block2 = world.getBlockState2(n, n2 + 1, n3).getBlock();
         if (block2 == Blocks.LILY_PAD || block2 == Blocks.CARPET) {
            return true;
         } else if (flag2) {
            return isWater(block2);
         } else {
            return !hasAdjacentFlowingLiquid(n, n2, n3, state, world) && block != Blocks.FLOWING_WATER ? isWater(block2) ^ flag : isWater(block2) && !flag;
         }
      }
   }

   public static boolean isBlockPassable(World world, int n, int n2, int n3, BlockState state, int n4, int n5, int n6, double d, boolean flag, boolean flag2) {
      return isBlockPassable(world, n, n2, n3, state, n4, n5, n6, d, flag, flag2, false);
   }

   public static boolean isLiquidAt(World world, BlockPos pos) {
      return world.getBlockState(pos) instanceof LiquidBlock;
   }

   public static boolean isLava(Block block) {
      return block == Blocks.FLOWING_LAVA || block == Blocks.LAVA;
   }

   public static boolean isStandableBlock(WorldView world, int n, int n2, int n3, boolean flag, boolean flag2) {
      return isStandableBlock(world, n, n2, n3, flag, flag2, world.getBlockState2(n, n2, n3));
   }

   public static boolean isWater(Block block) {
      return block == Blocks.FLOWING_WATER || block == Blocks.WATER;
   }

   public static boolean hasAdjacentFlowingLiquid(int n, int n2, int n3, BlockState state, WorldView world) {
      if (!(state.getBlock() instanceof LiquidBlock)) {
         return false;
      } else {
         return ((Integer)state.get(LiquidBlock.LEVEL)) != 0
            ? true
            : isFlowingLiquid(world.getBlockState2(n + 1, n2, n3))
               || isFlowingLiquid(world.getBlockState2(n - 1, n2, n3))
               || isFlowingLiquid(world.getBlockState2(n, n2, n3 + 1))
               || isFlowingLiquid(world.getBlockState2(n, n2, n3 - 1));
      }
   }

   public static boolean canPassThroughCorner(
      World world, int n, int n2, int n3, int n4, int n5, int n6, boolean flag, boolean flag2, boolean flag3, boolean flag4
   ) {
      return canPassThroughTwoTall(world, n, n2, n3, world.getBlockState2(n, n2, n3), n4, n5, n6, flag, flag2, flag3, flag4);
   }
}
