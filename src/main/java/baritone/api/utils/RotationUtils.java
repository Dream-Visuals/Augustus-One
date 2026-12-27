package baritone.api.utils;

import baritone.api.BaritoneAPI;
import java.util.Optional;
import net.minecraft.block.FireBlock;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public final class RotationUtils {
   public static final double DEG_TO_RAD = Math.PI / 180.0;
   public static final float DEG_TO_RAD_F = (float) (Math.PI / 180.0);
   public static final double RAD_TO_DEG = 180.0 / Math.PI;
   public static final float RAD_TO_DEG_F = (float) (180.0 / Math.PI);
   private static final Vec3d[] BLOCK_SIDE_MULTIPLIERS = new Vec3d[]{
      new Vec3d(0.5, 0.0, 0.5),
      new Vec3d(0.5, 1.0, 0.5),
      new Vec3d(0.5, 0.5, 0.0),
      new Vec3d(0.5, 0.5, 1.0),
      new Vec3d(0.0, 0.5, 0.5),
      new Vec3d(1.0, 0.5, 0.5)
   };

   private static Rotation calcRotationFromVec3d(Vec3d vec, Vec3d vec2) {
      double[] doubles = new double[]{vec.x - vec2.x, vec.y - vec2.y, vec.z - vec2.z};
      double d = MathHelper.fastAtan2(doubles[0], -doubles[2]);
      double d2 = Math.sqrt(doubles[0] * doubles[0] + doubles[2] * doubles[2]);
      double d3 = MathHelper.fastAtan2(doubles[1], d2);
      return new Rotation((float)(d * (180.0 / Math.PI)), (float)(d3 * (180.0 / Math.PI)));
   }

   public static Rotation wrapAnglesToRelative(Rotation rotation, Rotation rotation2) {
      return rotation.yawIsReallyClose(rotation2)
         ? new Rotation(rotation.getYaw(), rotation2.getPitch())
         : rotation2.subtract(rotation).normalize().add(rotation);
   }

   @Deprecated
   public static Optional reachable(LocalClientPlayerEntity player, BlockPos pos, double d) {
      return reachable(player, pos, d, false);
   }

   @Deprecated
   public static Optional reachableCenter2(Entity entity, BlockPos pos, double d, boolean flag) {
      return reachableOffset(entity, pos, VecUtils.calculateBlockCenter(entity.entityWorld, pos), d, flag);
   }

   private RotationUtils() {
   }

   @Deprecated
   public static Optional reachable(LocalClientPlayerEntity player, BlockPos pos, double d, boolean flag) {
      return reachable2(BaritoneAPI.getProvider().getBaritoneForPlayer(player).getPlayerContext(), pos, d, flag);
   }

   public static Vec3d calcLookDirectionFromRotation(Rotation rotation) {
      float f = MathHelper.cos(-rotation.getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f2 = MathHelper.sin(-rotation.getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f3 = -MathHelper.cos(-rotation.getPitch() * (float) (Math.PI / 180.0));
      float f4 = MathHelper.sin(-rotation.getPitch() * (float) (Math.PI / 180.0));
      return new Vec3d(f2 * f3, f4, f * f3);
   }

   public static Optional reachable3(IPlayerContext playerContext, BlockPos pos, double d) {
      return reachable2(playerContext, pos, d, false);
   }

   @Deprecated
   public static Optional reachableOffset(Entity entity, BlockPos pos, Vec3d vec, double d, boolean flag) {
      Rotation rotation = calcRotationFromVec3d(
         flag ? RayTraceUtils.inferSneakingEyePosition(entity) : entity.getEyePosition(1.0F), vec, new Rotation(entity.yaw, entity.pitch)
      );
      HitResult hit = RayTraceUtils.rayTraceTowards(entity, rotation, d, flag);
      if (hit != null && hit.type == Type.BLOCK) {
         if (hit.getPos().equals(pos)) {
            return Optional.of(rotation);
         }

         if (entity.entityWorld.getBlockState(pos).getBlock() instanceof FireBlock && hit.getPos().equals(pos.down())) {
            return Optional.of(rotation);
         }
      }

      return Optional.empty();
   }

   @Deprecated
   public static Vec3d calcVec3dFromRotationOld(Rotation rotation) {
      return calcLookDirectionFromRotation(rotation);
   }

   public static Optional reachableCenter(IPlayerContext playerContext, BlockPos pos, double d, boolean flag) {
      return reachableOffset2(playerContext, pos, VecUtils.calculateBlockCenter(playerContext.world(), pos), d, flag);
   }

   public static Optional reachable2(IPlayerContext playerContext, BlockPos pos, double d, boolean flag) {
      Optional optional = reachableCenter(playerContext, pos, d, flag);
      if (optional.isPresent()) {
         return optional;
      }

      Box selectedBoundingBox = playerContext.world().getBlockState(pos).getBlock().getOutlineShape(playerContext.world(), pos);

      for (Vec3d vec : BLOCK_SIDE_MULTIPLIERS) {
         double d2 = (selectedBoundingBox.minX - pos.getX()) * vec.x + (selectedBoundingBox.maxX - pos.getX()) * (1.0 - vec.x);
         double d3 = (selectedBoundingBox.minY - pos.getY()) * vec.y + (selectedBoundingBox.maxY - pos.getY()) * (1.0 - vec.y);
         double d4 = (selectedBoundingBox.minZ - pos.getZ()) * vec.z + (selectedBoundingBox.maxZ - pos.getZ()) * (1.0 - vec.z);
         optional = reachableOffset2(playerContext, pos, new Vec3d(pos).add(d2, d3, d4), d, flag);
         if (optional.isPresent()) {
            return optional;
         }
      }

      return Optional.empty();
   }

   public static Optional reachable2(IPlayerContext playerContext, BlockPos pos, boolean flag) {
      return reachable2(playerContext, pos, playerContext.playerController().getBlockReachDistance(), flag);
   }

   public static Rotation calcRotationFromCoords(BlockPos pos, BlockPos pos2) {
      return calcRotationFromVec3d(new Vec3d(pos), new Vec3d(pos2));
   }

   public static Optional reachable(IPlayerContext playerContext, BlockPos pos) {
      return reachable2(playerContext, pos, false);
   }

   public static Optional reachableOffset2(IPlayerContext playerContext, BlockPos pos, Vec3d vec, double d, boolean flag) {
      Rotation rotation = calcRotationFromVec3d(
         flag ? RayTraceUtils.inferSneakingEyePosition(playerContext.player()) : playerContext.player().getEyePosition(1.0F),
         vec,
         playerContext.playerRotations()
      );
      Rotation rotation2 = BaritoneAPI.getProvider().getBaritoneForPlayer(playerContext.player()).getLookBehavior().getAimProcessor().peekRotation(rotation);
      HitResult hit = RayTraceUtils.rayTraceTowards(playerContext.player(), rotation2, d, flag);
      if (hit != null && hit.type == Type.BLOCK) {
         if (hit.getPos().equals(pos)) {
            return Optional.of(rotation);
         }

         if (playerContext.world().getBlockState(pos).getBlock() instanceof FireBlock && hit.getPos().equals(pos.down())) {
            return Optional.of(rotation);
         }
      }

      return Optional.empty();
   }

   public static Rotation calcRotationFromVec3d(Vec3d vec, Vec3d vec2, Rotation rotation) {
      return wrapAnglesToRelative(rotation, calcRotationFromVec3d(vec, vec2));
   }
}
