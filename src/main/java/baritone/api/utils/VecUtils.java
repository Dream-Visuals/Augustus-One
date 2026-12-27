package baritone.api.utils;

import net.minecraft.block.FireBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class VecUtils {
   public static Vec3d calculateBlockCenter(World world, BlockPos pos) {
      BlockState blockState = world.getBlockState(pos);
      Box selectedBoundingBox = blockState.getBlock().getOutlineShape(world, pos);
      double d = (selectedBoundingBox.minX + selectedBoundingBox.maxX) / 2.0;
      double d2 = (selectedBoundingBox.minY + selectedBoundingBox.maxY) / 2.0;
      double d3 = (selectedBoundingBox.minZ + selectedBoundingBox.maxZ) / 2.0;
      if (blockState.getBlock() instanceof FireBlock) {
         d2 = selectedBoundingBox.minY;
      }

      return new Vec3d(d, d2, d3);
   }

   private VecUtils() {
   }

   public static double entityFlatDistanceToCenter(Entity entity, BlockPos pos) {
      return distanceToCenter(pos, entity.x, pos.getY() + 0.5, entity.z);
   }

   public static double distanceToCenter(BlockPos pos, double d, double d2, double d3) {
      double d4 = pos.getX() + 0.5 - d;
      double d5 = pos.getY() + 0.5 - d2;
      double d6 = pos.getZ() + 0.5 - d3;
      return Math.sqrt(d4 * d4 + d5 * d5 + d6 * d6);
   }

   public static Vec3d getBlockPosCenter(BlockPos pos) {
      return new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
   }

   public static double entityDistanceToCenter(Entity entity, BlockPos pos) {
      return distanceToCenter(pos, entity.x, entity.y, entity.z);
   }
}
