package net.augustus.modules.world.scaffold;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class BlockPlacementData {
   private BlockPos blockPos;
   private double score;
   private Direction facing;
   private Vec3d hitVec;

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public void setHitVec(Vec3d vec) {
      this.hitVec = vec;
   }

   public BlockPlacementData(BlockPos pos, Direction facing2, Vec3d vec) {
      this.blockPos = pos;
      this.facing = facing2;
      this.hitVec = vec;
   }

   public Direction getFacing() {
      return this.facing;
   }

   public void setFacing(Direction facing2) {
      this.facing = facing2;
   }

   public Vec3d getHitVec() {
      return this.hitVec;
   }

   public BlockPlacementData(BlockPos pos, Direction facing2, Vec3d vec, double d) {
      this.blockPos = pos;
      this.facing = facing2;
      this.hitVec = vec;
      this.score = d;
   }

   public double getScore() {
      return this.score;
   }

   public void setBlockPos(BlockPos pos) {
      this.blockPos = pos;
   }
}
