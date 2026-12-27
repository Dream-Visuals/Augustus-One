package net.augustus.utils.simulation;

import java.util.ArrayList;
import java.util.List;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.interfaces.MC;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.block.Block;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.SlimeBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class EntityMovementPredictor implements MC {
   public static ArrayList predictTrajectoryFromSnapshot(
      LivingEntity entity, EntityMotionSnapshot entityMotionSnapshot, int n, double d, double d2, double d3, boolean flag
   ) {
      if (hasInvalidPositionHistory(entity)) {
         ArrayList list = new ArrayList();
         list.add(new Vec3d(entity.x, entity.y, entity.z));
         return list;
      } else {
         int[] ints = estimateStrafeForwardFromSnapshot(entity, entityMotionSnapshot);
         return simulateTrajectoryFromSnapshot(entity, entityMotionSnapshot, ints[0], ints[1], n, false, d, d2, d3, flag);
      }
   }

   private static double[] simulateStateFromServerPos(LivingEntity entity, int n, int n2, int n3) {
      double realPosX = entity.realPosX;
      double realPosY = entity.realPosY;
      double realPosZ = entity.realPosZ;
      double d = MathHelper.clamp((entity.realPosX - entity.predictedPosX) / 2.0, -10.0, 10.0);
      double d2 = MathHelper.clamp((entity.realPosY - entity.predictedPosY) / 2.0, -10.0, 10.0);
      double d3 = MathHelper.clamp((entity.realPosZ - entity.predictedPosZ) / 2.0, -10.0, 10.0);
      double prevPosX = entity.lastX;
      double prevPosY = entity.lastY;
      double prevPosZ = entity.lastZ;
      boolean onGround = entity.onGround;
      float f = n2;
      float f2 = n;
      float f3 = entity.width / 2.0F;
      Box box = new Box(realPosX - f3, realPosY, realPosZ - f3, realPosX + f3, realPosY + entity.height, realPosZ + f3);
      Box box2 = new Box(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
      boolean isCollidedHorizontally = entity.collidingHorizontally;
      boolean isCollidedVertically = entity.collidingVertically;
      float f4 = 0.91F;
      if (onGround) {
         f4 = entity.entityWorld.getBlockState(realPosX, realPosY - 1.0, realPosZ).getBlock().slipperiness * 0.91F;
      }

      if (entity.entityWorld.isClient
         && (
            !entity.entityWorld.isChunkLoaded(new BlockPos((int)realPosX, 0, (int)realPosZ))
               || !entity.entityWorld.getChunk(new BlockPos((int)realPosX, 0, (int)realPosZ)).isLoaded()
         )) {
         if (realPosY > 0.0) {
            d2 = -0.1;
         } else {
            d2 = 0.0;
         }
      } else {
         d2 -= 0.08;
      }

      d2 *= 0.98F;
      d *= f4;
      d3 *= f4;

      for (int i = 0; i < n3; i++) {
         f = n2;
         f2 = n;
         if (entity instanceof PlayerEntity && ((PlayerEntity)entity).hasItemInUse() && !entity.isRiding()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d) < motionZeroThreshold) {
            d = 0.0;
         }

         if (Math.abs(d2) < motionZeroThreshold) {
            d2 = 0.0;
         }

         if (Math.abs(d3) < motionZeroThreshold) {
            d3 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f5 = 0.91F;
         if (onGround) {
            f5 = entity.entityWorld
                  .getBlockState(new BlockPos(MathHelper.floor(realPosX), MathHelper.floor(realPosY) - 1, MathHelper.floor(realPosZ)))
                  .getBlock()
                  .slipperiness
               * 0.91F;
         }

         float f6 = 0.16277136F / (f5 * f5 * f5);
         float f7;
         if (onGround) {
            f7 = (float)(mc.player.getBaseMoveSpeed() * f6);
         } else {
            f7 = entity.speedInAir;
         }

         float f8 = f * f + f2 * f2;
         if (f8 >= 1.0E-4F) {
            f8 = MathHelper.sqrt(f8);
            if (f8 < 1.0F) {
               f8 = 1.0F;
            }

            f8 = f7 / f8;
            f *= f8;
            f2 *= f8;
            float f9 = MathHelper.sin(entity.headYaw * (float) Math.PI / 180.0F);
            float f10 = MathHelper.cos(entity.headYaw * (float) Math.PI / 180.0F);
            d += f * f10 - f2 * f9;
            d3 += f2 * f10 + f * f9;
         }

         f5 = 0.91F;
         if (onGround) {
            f5 = mc.world.getBlockState(new BlockPos(MathHelper.floor(realPosX), MathHelper.floor(realPosY) - 1, MathHelper.floor(realPosZ))).getBlock().slipperiness
               * 0.91F;
         }

         double d4 = d;
         double d5 = d2;
         double d6 = d3;
         double d7 = d;
         double d8 = d3;
         boolean isSneaking = entity.isSneaking();
         if (entity.onGround && isSneaking) {
            double d9 = 0.05;

            while (d4 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d4, -1.0, 0.0)).isEmpty()) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
            }

            for (; d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d4, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }
         }

         List list = mc.world.getCollidingBoundingBoxesCapped(entity, box2.expanded(d4, d2, d6));
         Box box3 = box2;

         for (Box box4 : (Iterable<Box>)(Iterable)list) {
            d5 = box4.intersectY(box2, d5);
         }

         box2 = box2.moved(0.0, d5, 0.0);
         boolean flag2 = onGround || d2 != d5 && d2 < 0.0;

         for (Box box5 : (Iterable<Box>)(Iterable)list) {
            d4 = box5.intersectX(box2, d4);
         }

         box2 = box2.moved(d4, 0.0, 0.0);

         for (Box box6 : (Iterable<Box>)(Iterable)list) {
            d6 = box6.intersectZ(box2, d6);
         }

         box2 = box2.moved(0.0, 0.0, d6);
         if (entity.stepHeight > 0.0F && flag2 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            Box box7 = box2;
            d5 = entity.stepHeight;
            List list2 = mc.world.getCollidingBoundingBoxesCapped(entity, box3.expanded(d7, d5, d8));
            Box box8 = box3.expanded(d7, 0.0, d8);
            double d13 = d5;

            for (Box box9 : (Iterable<Box>)(Iterable)list2) {
               d13 = box9.intersectY(box8, d13);
            }

            Box box10 = box3.moved(0.0, d13, 0.0);
            double d14 = d7;

            for (Box box11 : (Iterable<Box>)(Iterable)list2) {
               d14 = box11.intersectX(box10, d14);
            }

            box10 = box10.moved(d14, 0.0, 0.0);
            double d15 = d8;

            for (Box box12 : (Iterable<Box>)(Iterable)list2) {
               d15 = box12.intersectZ(box10, d15);
            }

            box10 = box10.moved(0.0, 0.0, d15);
            Box box13 = box3;
            double d16 = d5;

            for (Box box14 : (Iterable<Box>)(Iterable)list2) {
               d16 = box14.intersectY(box13, d16);
            }

            box13 = box13.moved(0.0, d16, 0.0);
            double d17 = d7;

            for (Box box15 : (Iterable<Box>)(Iterable)list2) {
               d17 = box15.intersectX(box13, d17);
            }

            box13 = box13.moved(d17, 0.0, 0.0);
            double d18 = d8;

            for (Box box16 : (Iterable<Box>)(Iterable)list2) {
               d18 = box16.intersectZ(box13, d18);
            }

            box13 = box13.moved(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box2 = box10;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box2 = box13;
            }

            for (Box box17 : (Iterable<Box>)(Iterable)list2) {
               d5 = box17.intersectY(box2, d5);
            }

            box2 = box2.moved(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box2 = box7;
            }
         }

         realPosX = (box2.minX + box2.maxX) / 2.0;
         realPosY = box2.minY;
         realPosZ = (box2.minZ + box2.maxZ) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = d2 != d5;
         onGround = isCollidedVertically && d2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var102 = false;
         }

         int n4 = MathHelper.floor(realPosX);
         int n5 = MathHelper.floor(realPosY - 0.2F);
         int n6 = MathHelper.floor(realPosZ);
         BlockPos pos = new BlockPos(n4, n5, n6);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d7 != d4) {
            d = 0.0;
         }

         if (d8 != d6) {
            d3 = 0.0;
         }

         if (d2 != d5) {
            if (block instanceof SlimeBlock) {
               if (entity.isSneaking()) {
                  d2 = 0.0;
               } else if (d2 < 0.0) {
                  d2 = -d2;
               }
            } else {
               d2 = 0.0;
            }
         }

         if (entity.entityWorld.isClient
            && (
               !entity.entityWorld.isChunkLoaded(new BlockPos((int)realPosX, 0, (int)realPosZ))
                  || !entity.entityWorld.getChunk(new BlockPos((int)realPosX, 0, (int)realPosZ)).isLoaded()
            )) {
            if (realPosY > 0.0) {
               d2 = -0.1;
            } else {
               d2 = 0.0;
            }
         } else {
            d2 -= 0.08;
         }

         d2 *= 0.98F;
         d *= f5;
         d3 *= f5;
      }

      return new double[]{realPosX, realPosY, realPosZ, prevPosX, prevPosY, prevPosZ, d, d2, d3, onGround ? 1.0 : 0.0, isCollidedHorizontally ? 1.0 : 0.0};
   }

   public static Vec3d predictConstantHorizontalPosition(LivingEntity entity, int n) {
      if (hasInvalidPositionHistory(entity)) {
         return new Vec3d(entity.x, entity.y, entity.z);
      }

      int[] ints = estimateStrafeForwardFromHistory(entity);
      return simulateConstantHorizontalFromHistory(entity, ints[0], ints[1], n, false);
   }

   public static int[] estimateStrafeForwardFromHistory(LivingEntity entity) {
      if (hasInvalidPositionHistory(entity)) {
         return new int[]{0, 0};
      }

      double d = 1000.0;
      int[] ints = new int[2];

      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            double d2 = simulateFromHistory(entity, i, j, 1, true).squareDistanceTo(entity.x, entity.y, entity.z);
            if (d > d2) {
               d = d2;
               ints = new int[]{i, j};
            }

            if (d2 < 0.01 && i == 0 && j == 0) {
               ints = new int[2];
               d = 0.0;
            }
         }
      }

      return ints;
   }

   public static double[] predictFullState(LivingEntity entity, int n) {
      if (hasInvalidPositionHistory(entity)) {
         return new double[]{
            entity.x,
            entity.y,
            entity.z,
            entity.lastX,
            entity.lastY,
            entity.lastZ,
            entity.velocityX,
            entity.velocityY,
            entity.velocityZ,
            entity.onGround ? 1.0 : 0.0,
            entity.collidingHorizontally ? 1.0 : 0.0
         };
      }

      int[] ints = estimateStrafeForwardFromServerPos(entity);
      return simulateStateFromServerPos(entity, ints[0], ints[1], n);
   }

   public static ArrayList predictTrajectoryFromClientPos(LivingEntity entity, int n) {
      if (hasInvalidPositionHistory(entity)) {
         return new ArrayList();
      }

      int[] ints = estimateStrafeForwardFromServerPos(entity);
      return simulateTrajectoryFromClientPos(entity, ints[0], ints[1], n);
   }

   private static Vec3d simulateFromSnapshot(LivingEntity entity, EntityMotionSnapshot entityMotionSnapshot, int n, int n2, int n3, boolean flag) {
      Vec3d vec = flag ? entityMotionSnapshot.prevPos : entityMotionSnapshot.currentPos;
      Vec3d vec2 = flag ? entityMotionSnapshot.prevPrevPos : entityMotionSnapshot.prevPos;
      double xCoord = vec.x;
      double yCoord = vec.y;
      double zCoord = vec.z;
      double d = vec.x - vec2.x;
      double d2 = vec.y - vec2.y;
      double d3 = vec.z - vec2.z;
      boolean onGround = entityMotionSnapshot.onGround;
      float f = n2;
      float f2 = n;
      float f3 = entity.width / 2.0F;
      Box box = new Box(xCoord - f3, yCoord, zCoord - f3, xCoord + f3, yCoord + entity.height, zCoord + f3);
      Box box2 = new Box(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
      boolean isCollidedHorizontally = entity.collidingHorizontally;
      boolean isCollidedVertically = entity.collidingVertically;
      entity.isSprinting();

      for (int i = 0; i < n3; i++) {
         d = vec.x - vec2.x;
         d3 = vec.z - vec2.z;
         f = n2;
         f2 = n;
         if (entity instanceof PlayerEntity && ((PlayerEntity)entity).hasItemInUse() && !entity.isRiding()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d) < motionZeroThreshold) {
            d = 0.0;
         }

         if (Math.abs(d2) < motionZeroThreshold) {
            d2 = 0.0;
         }

         if (Math.abs(d3) < motionZeroThreshold) {
            d3 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f4 = 0.91F;
         if (onGround) {
            f4 = entity.entityWorld.getBlockState(new BlockPos(MathHelper.floor(xCoord), MathHelper.floor(yCoord) - 1, MathHelper.floor(zCoord))).getBlock().slipperiness
               * 0.91F;
         }

         float f5 = 0.16277136F / (f4 * f4 * f4);
         if (onGround) {
            float f7 = entity.getSpeed() * f5;
         } else {
            float var88 = entity.speedInAir;
         }

         float f7 = f * f + f2 * f2;
         f4 = 0.91F;
         if (onGround) {
            f4 = mc.world.getBlockState(new BlockPos(MathHelper.floor(xCoord), MathHelper.floor(yCoord) - 1, MathHelper.floor(zCoord))).getBlock().slipperiness
               * 0.91F;
         }

         double d4 = d;
         double d5 = d2;
         double d6 = d3;
         double d7 = d;
         double d8 = d3;
         if (d > 100.0 || d2 > 100.0 || d3 > 100.0) {
            return new Vec3d(xCoord, yCoord, zCoord);
         }

         boolean sneaking = entityMotionSnapshot.sneaking;
         if (entityMotionSnapshot.onGround && sneaking) {
            double d9 = 0.05;

            while (d4 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d4, -1.0, 0.0)).isEmpty()) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
            }

            for (; d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d4, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }
         }

         List list = mc.world.getCollidingBoundingBoxesCapped(entity, box2.expanded(d4, d2, d6));
         Box box3 = box2;

         for (Box box4 : (Iterable<Box>)(Iterable)list) {
            d5 = box4.intersectY(box2, d5);
         }

         box2 = box2.moved(0.0, d5, 0.0);
         boolean flag3 = onGround || d2 != d5 && d2 < 0.0;

         for (Box box5 : (Iterable<Box>)(Iterable)list) {
            d4 = box5.intersectX(box2, d4);
         }

         box2 = box2.moved(d4, 0.0, 0.0);

         for (Box box6 : (Iterable<Box>)(Iterable)list) {
            d6 = box6.intersectZ(box2, d6);
         }

         box2 = box2.moved(0.0, 0.0, d6);
         if (entity.stepHeight > 0.0F && flag3 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            Box box7 = box2;
            d5 = entity.stepHeight;
            List list2 = mc.world.getCollidingBoundingBoxesCapped(entity, box3.expanded(d7, d5, d8));
            Box box8 = box3.expanded(d7, 0.0, d8);
            double d13 = d5;

            for (Box box9 : (Iterable<Box>)(Iterable)list2) {
               d13 = box9.intersectY(box8, d13);
            }

            Box box10 = box3.moved(0.0, d13, 0.0);
            double d14 = d7;

            for (Box box11 : (Iterable<Box>)(Iterable)list2) {
               d14 = box11.intersectX(box10, d14);
            }

            box10 = box10.moved(d14, 0.0, 0.0);
            double d15 = d8;

            for (Box box12 : (Iterable<Box>)(Iterable)list2) {
               d15 = box12.intersectZ(box10, d15);
            }

            box10 = box10.moved(0.0, 0.0, d15);
            Box box13 = box3;
            double d16 = d5;

            for (Box box14 : (Iterable<Box>)(Iterable)list2) {
               d16 = box14.intersectY(box13, d16);
            }

            box13 = box13.moved(0.0, d16, 0.0);
            double d17 = d7;

            for (Box box15 : (Iterable<Box>)(Iterable)list2) {
               d17 = box15.intersectX(box13, d17);
            }

            box13 = box13.moved(d17, 0.0, 0.0);
            double d18 = d8;

            for (Box box16 : (Iterable<Box>)(Iterable)list2) {
               d18 = box16.intersectZ(box13, d18);
            }

            box13 = box13.moved(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box2 = box10;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box2 = box13;
            }

            for (Box box17 : (Iterable<Box>)(Iterable)list2) {
               d5 = box17.intersectY(box2, d5);
            }

            box2 = box2.moved(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box2 = box7;
            }
         }

         xCoord = (box2.minX + box2.maxX) / 2.0;
         yCoord = box2.minY;
         zCoord = (box2.minZ + box2.maxZ) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = d2 != d5;
         onGround = isCollidedVertically && d2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var96 = false;
         }

         int n4 = MathHelper.floor(xCoord);
         int n5 = MathHelper.floor(yCoord - 0.2F);
         int n6 = MathHelper.floor(zCoord);
         BlockPos pos = new BlockPos(n4, n5, n6);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d7 != d4) {
            d = 0.0;
         }

         if (d8 != d6) {
            d3 = 0.0;
         }

         if (d2 != d5) {
            if (block instanceof SlimeBlock) {
               if (entity.isSneaking()) {
                  d2 = 0.0;
               } else if (d2 < 0.0) {
                  d2 = -d2;
               }
            } else {
               d2 = 0.0;
            }
         }

         if (entity.entityWorld.isClient
            && (
               !entity.entityWorld.isChunkLoaded(new BlockPos((int)xCoord, 0, (int)zCoord))
                  || !entity.entityWorld.getChunk(new BlockPos((int)xCoord, 0, (int)zCoord)).isLoaded()
            )) {
            if (yCoord > 0.0) {
               d2 = -0.1;
            } else {
               d2 = 0.0;
            }
         } else {
            d2 -= 0.08;
         }

         d2 *= 0.98F;
         d *= f4;
         d3 *= f4;
      }

      return new Vec3d(xCoord, yCoord, zCoord);
   }

   public static int[] estimateStrafeForwardFromServerPos(LivingEntity entity) {
      if (hasInvalidPositionHistory(entity)) {
         return new int[]{0, 0};
      }

      double d = 1000.0;
      int[] ints = new int[2];

      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            double d2 = simulateFromPrevServerPos(entity, i, j, 2).squareDistanceTo(entity.realPosX, entity.realPosY, entity.realPosZ);
            if (d > d2) {
               d = d2;
               ints = new int[]{i, j};
            }

            if (d2 < 0.01 && i == 0 && j == 0) {
               ints = new int[2];
               d = 0.0;
            }
         }
      }

      return ints;
   }

   public static Vec3d predictPositionFromSnapshot(LivingEntity entity, EntityMotionSnapshot entityMotionSnapshot, int n) {
      if (hasInvalidPositionHistory(entity)) {
         return new Vec3d(entity.x, entity.y, entity.z);
      }

      int[] ints = estimateStrafeForwardFromSnapshot(entity, entityMotionSnapshot);
      return simulateFromSnapshot(entity, entityMotionSnapshot, ints[0], ints[1], n, false);
   }

   public static Vec3d predictPositionFromServerPos(LivingEntity entity, int n) {
      if (hasInvalidPositionHistory(entity)) {
         return new Vec3d(entity.x, entity.y, entity.z);
      }

      int[] ints = estimateStrafeForwardFromServerPos(entity);
      double[] doubles = simulateStateFromServerPos(entity, ints[0], ints[1], n);
      return new Vec3d(doubles[0], doubles[1], doubles[2]);
   }

   private static Vec3d simulateFromHistory(LivingEntity entity, int n, int n2, int n3, boolean flag) {
      int n4 = flag ? 1 : 0;
      Vec3d fromEnd = (Vec3d)entity.positionHistory.getFromEnd(n4);
      int n5 = 1 + n4;
      Vec3d fromEnd2 = (Vec3d)entity.positionHistory.getFromEnd(n5);
      double xCoord = fromEnd.x;
      double yCoord = fromEnd.y;
      double zCoord = fromEnd.z;
      double d = fromEnd.x - fromEnd2.x;
      double d2 = fromEnd.y - fromEnd2.y;
      double d3 = fromEnd.z - fromEnd2.z;
      boolean onGround = entity.onGround;
      float f = n2;
      float f2 = n;
      float f3 = entity.width / 2.0F;
      Box box = new Box(xCoord - f3, yCoord, zCoord - f3, xCoord + f3, yCoord + entity.height, zCoord + f3);
      Box box2 = new Box(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
      boolean isCollidedHorizontally = entity.collidingHorizontally;
      boolean isCollidedVertically = entity.collidingVertically;
      entity.isSprinting();

      for (int i = 0; i < n3; i++) {
         f = n2;
         f2 = n;
         if (entity instanceof PlayerEntity && ((PlayerEntity)entity).hasItemInUse() && !entity.isRiding()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d) < motionZeroThreshold) {
            d = 0.0;
         }

         if (Math.abs(d2) < motionZeroThreshold) {
            d2 = 0.0;
         }

         if (Math.abs(d3) < motionZeroThreshold) {
            d3 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f4 = 0.91F;
         if (onGround) {
            f4 = entity.entityWorld.getBlockState(new BlockPos(MathHelper.floor(xCoord), MathHelper.floor(yCoord) - 1, MathHelper.floor(zCoord))).getBlock().slipperiness
               * 0.91F;
         }

         float f5 = 0.16277136F / (f4 * f4 * f4);
         float f6;
         if (onGround) {
            f6 = entity.getSpeed() * f5;
         } else {
            f6 = entity.speedInAir;
         }

         float f7 = f * f + f2 * f2;
         if (f7 >= 1.0E-4F) {
            f7 = MathHelper.sqrt(f7);
            if (f7 < 1.0F) {
               f7 = 1.0F;
            }

            f7 = f6 / f7;
            f *= f7;
            f2 *= f7;
            float f8 = MathHelper.sin(entity.lastHeadYaw * (float) Math.PI / 180.0F);
            float f9 = MathHelper.cos(entity.lastHeadYaw * (float) Math.PI / 180.0F);
            d += f * f9 - f2 * f8;
            d3 += f2 * f9 + f * f8;
         }

         f4 = 0.91F;
         if (onGround) {
            f4 = mc.world.getBlockState(new BlockPos(MathHelper.floor(xCoord), MathHelper.floor(yCoord) - 1, MathHelper.floor(zCoord))).getBlock().slipperiness
               * 0.91F;
         }

         double d4 = d;
         double d5 = d2;
         double d6 = d3;
         double d7 = d;
         double d8 = d3;
         if (d > 100.0 || d2 > 100.0 || d3 > 100.0) {
            return new Vec3d(xCoord, yCoord, zCoord);
         }

         boolean isSneaking = entity.isSneaking();
         if (entity.onGround && isSneaking) {
            double d9 = 0.05;

            while (d4 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d4, -1.0, 0.0)).isEmpty()) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
            }

            for (; d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d4, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }
         }

         List list = mc.world.getCollidingBoundingBoxesCapped(entity, box2.expanded(d4, d2, d6));
         Box box3 = box2;

         for (Box box4 : (Iterable<Box>)(Iterable)list) {
            d5 = box4.intersectY(box2, d5);
         }

         box2 = box2.moved(0.0, d5, 0.0);
         boolean flag3 = onGround || d2 != d5 && d2 < 0.0;

         for (Box box5 : (Iterable<Box>)(Iterable)list) {
            d4 = box5.intersectX(box2, d4);
         }

         box2 = box2.moved(d4, 0.0, 0.0);

         for (Box box6 : (Iterable<Box>)(Iterable)list) {
            d6 = box6.intersectZ(box2, d6);
         }

         box2 = box2.moved(0.0, 0.0, d6);
         if (entity.stepHeight > 0.0F && flag3 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            Box box7 = box2;
            d5 = entity.stepHeight;
            List list2 = mc.world.getCollidingBoundingBoxesCapped(entity, box3.expanded(d7, d5, d8));
            Box box8 = box3.expanded(d7, 0.0, d8);
            double d13 = d5;

            for (Box box9 : (Iterable<Box>)(Iterable)list2) {
               d13 = box9.intersectY(box8, d13);
            }

            Box box10 = box3.moved(0.0, d13, 0.0);
            double d14 = d7;

            for (Box box11 : (Iterable<Box>)(Iterable)list2) {
               d14 = box11.intersectX(box10, d14);
            }

            box10 = box10.moved(d14, 0.0, 0.0);
            double d15 = d8;

            for (Box box12 : (Iterable<Box>)(Iterable)list2) {
               d15 = box12.intersectZ(box10, d15);
            }

            box10 = box10.moved(0.0, 0.0, d15);
            Box box13 = box3;
            double d16 = d5;

            for (Box box14 : (Iterable<Box>)(Iterable)list2) {
               d16 = box14.intersectY(box13, d16);
            }

            box13 = box13.moved(0.0, d16, 0.0);
            double d17 = d7;

            for (Box box15 : (Iterable<Box>)(Iterable)list2) {
               d17 = box15.intersectX(box13, d17);
            }

            box13 = box13.moved(d17, 0.0, 0.0);
            double d18 = d8;

            for (Box box16 : (Iterable<Box>)(Iterable)list2) {
               d18 = box16.intersectZ(box13, d18);
            }

            box13 = box13.moved(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box2 = box10;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box2 = box13;
            }

            for (Box box17 : (Iterable<Box>)(Iterable)list2) {
               d5 = box17.intersectY(box2, d5);
            }

            box2 = box2.moved(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box2 = box7;
            }
         }

         xCoord = (box2.minX + box2.maxX) / 2.0;
         yCoord = box2.minY;
         zCoord = (box2.minZ + box2.maxZ) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = d2 != d5;
         onGround = isCollidedVertically && d2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var97 = false;
         }

         int n6 = MathHelper.floor(xCoord);
         int n7 = MathHelper.floor(yCoord - 0.2F);
         int n8 = MathHelper.floor(zCoord);
         BlockPos pos = new BlockPos(n6, n7, n8);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d7 != d4) {
            d = 0.0;
         }

         if (d8 != d6) {
            d3 = 0.0;
         }

         if (d2 != d5) {
            if (block instanceof SlimeBlock) {
               if (entity.isSneaking()) {
                  d2 = 0.0;
               } else if (d2 < 0.0) {
                  d2 = -d2;
               }
            } else {
               d2 = 0.0;
            }
         }

         if (entity.entityWorld.isClient
            && (
               !entity.entityWorld.isChunkLoaded(new BlockPos((int)xCoord, 0, (int)zCoord))
                  || !entity.entityWorld.getChunk(new BlockPos((int)xCoord, 0, (int)zCoord)).isLoaded()
            )) {
            if (yCoord > 0.0) {
               d2 = -0.1;
            } else {
               d2 = 0.0;
            }
         } else {
            d2 -= 0.08;
         }

         d2 *= 0.98F;
         d *= f4;
         d3 *= f4;
      }

      return new Vec3d(xCoord, yCoord, zCoord);
   }

   private static Vec3d simulateConstantHorizontalFromHistory(LivingEntity entity, int n, int n2, int n3, boolean flag) {
      int n4 = flag ? 1 : 0;
      Vec3d fromEnd = (Vec3d)entity.positionHistory.getFromEnd(n4);
      int n5 = 1 + n4;
      Vec3d fromEnd2 = (Vec3d)entity.positionHistory.getFromEnd(n5);
      double xCoord = fromEnd.x;
      double yCoord = fromEnd.y;
      double zCoord = fromEnd.z;
      double d = fromEnd.x - fromEnd2.x;
      double d2 = fromEnd.y - fromEnd2.y;
      double d3 = fromEnd.z - fromEnd2.z;
      boolean onGround = entity.onGround;
      float f = n2;
      float f2 = n;
      float f3 = entity.width / 2.0F;
      Box box = new Box(xCoord - f3, yCoord, zCoord - f3, xCoord + f3, yCoord + entity.height, zCoord + f3);
      Box box2 = new Box(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
      boolean isCollidedHorizontally = entity.collidingHorizontally;
      boolean isCollidedVertically = entity.collidingVertically;
      entity.isSprinting();

      for (int i = 0; i < n3; i++) {
         d = fromEnd.x - fromEnd2.x;
         d3 = fromEnd.z - fromEnd2.z;
         f = n2;
         f2 = n;
         if (entity instanceof PlayerEntity && ((PlayerEntity)entity).hasItemInUse() && !entity.isRiding()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d) < motionZeroThreshold) {
            d = 0.0;
         }

         if (Math.abs(d2) < motionZeroThreshold) {
            d2 = 0.0;
         }

         if (Math.abs(d3) < motionZeroThreshold) {
            d3 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f4 = 0.91F;
         if (onGround) {
            f4 = entity.entityWorld.getBlockState(new BlockPos(MathHelper.floor(xCoord), MathHelper.floor(yCoord) - 1, MathHelper.floor(zCoord))).getBlock().slipperiness
               * 0.91F;
         }

         float f5 = 0.16277136F / (f4 * f4 * f4);
         float f6;
         if (onGround) {
            f6 = entity.getSpeed() * f5;
         } else {
            f6 = entity.speedInAir;
         }

         float f7 = f * f + f2 * f2;
         if (f7 >= 1.0E-4F) {
            f7 = MathHelper.sqrt(f7);
            if (f7 < 1.0F) {
               f7 = 1.0F;
            }

            f7 = f6 / f7;
            f *= f7;
            f2 *= f7;
            float f8 = MathHelper.sin(entity.lastHeadYaw * (float) Math.PI / 180.0F);
            float f9 = MathHelper.cos(entity.lastHeadYaw * (float) Math.PI / 180.0F);
            d += f * f9 - f2 * f8;
            d3 += f2 * f9 + f * f8;
         }

         f4 = 0.91F;
         if (onGround) {
            f4 = mc.world.getBlockState(new BlockPos(MathHelper.floor(xCoord), MathHelper.floor(yCoord) - 1, MathHelper.floor(zCoord))).getBlock().slipperiness
               * 0.91F;
         }

         double d4 = d;
         double d5 = d2;
         double d6 = d3;
         double d7 = d;
         double d8 = d3;
         if (d > 100.0 || d2 > 100.0 || d3 > 100.0) {
            return new Vec3d(xCoord, yCoord, zCoord);
         }

         boolean isSneaking = entity.isSneaking();
         if (entity.onGround && isSneaking) {
            double d9 = 0.05;

            while (d4 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d4, -1.0, 0.0)).isEmpty()) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
            }

            for (; d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d4, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }
         }

         List list = mc.world.getCollidingBoundingBoxesCapped(entity, box2.expanded(d4, d2, d6));
         Box box3 = box2;

         for (Box box4 : (Iterable<Box>)(Iterable)list) {
            d5 = box4.intersectY(box2, d5);
         }

         box2 = box2.moved(0.0, d5, 0.0);
         boolean flag3 = onGround || d2 != d5 && d2 < 0.0;

         for (Box box5 : (Iterable<Box>)(Iterable)list) {
            d4 = box5.intersectX(box2, d4);
         }

         box2 = box2.moved(d4, 0.0, 0.0);

         for (Box box6 : (Iterable<Box>)(Iterable)list) {
            d6 = box6.intersectZ(box2, d6);
         }

         box2 = box2.moved(0.0, 0.0, d6);
         if (entity.stepHeight > 0.0F && flag3 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            Box box7 = box2;
            d5 = entity.stepHeight;
            List list2 = mc.world.getCollidingBoundingBoxesCapped(entity, box3.expanded(d7, d5, d8));
            Box box8 = box3.expanded(d7, 0.0, d8);
            double d13 = d5;

            for (Box box9 : (Iterable<Box>)(Iterable)list2) {
               d13 = box9.intersectY(box8, d13);
            }

            Box box10 = box3.moved(0.0, d13, 0.0);
            double d14 = d7;

            for (Box box11 : (Iterable<Box>)(Iterable)list2) {
               d14 = box11.intersectX(box10, d14);
            }

            box10 = box10.moved(d14, 0.0, 0.0);
            double d15 = d8;

            for (Box box12 : (Iterable<Box>)(Iterable)list2) {
               d15 = box12.intersectZ(box10, d15);
            }

            box10 = box10.moved(0.0, 0.0, d15);
            Box box13 = box3;
            double d16 = d5;

            for (Box box14 : (Iterable<Box>)(Iterable)list2) {
               d16 = box14.intersectY(box13, d16);
            }

            box13 = box13.moved(0.0, d16, 0.0);
            double d17 = d7;

            for (Box box15 : (Iterable<Box>)(Iterable)list2) {
               d17 = box15.intersectX(box13, d17);
            }

            box13 = box13.moved(d17, 0.0, 0.0);
            double d18 = d8;

            for (Box box16 : (Iterable<Box>)(Iterable)list2) {
               d18 = box16.intersectZ(box13, d18);
            }

            box13 = box13.moved(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box2 = box10;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box2 = box13;
            }

            for (Box box17 : (Iterable<Box>)(Iterable)list2) {
               d5 = box17.intersectY(box2, d5);
            }

            box2 = box2.moved(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box2 = box7;
            }
         }

         xCoord = (box2.minX + box2.maxX) / 2.0;
         yCoord = box2.minY;
         zCoord = (box2.minZ + box2.maxZ) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = d2 != d5;
         onGround = isCollidedVertically && d2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var101 = false;
         }

         int n6 = MathHelper.floor(xCoord);
         int n7 = MathHelper.floor(yCoord - 0.2F);
         int n8 = MathHelper.floor(zCoord);
         BlockPos pos = new BlockPos(n6, n7, n8);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d7 != d4) {
            d = 0.0;
         }

         if (d8 != d6) {
            d3 = 0.0;
         }

         if (d2 != d5) {
            if (block instanceof SlimeBlock) {
               if (entity.isSneaking()) {
                  d2 = 0.0;
               } else if (d2 < 0.0) {
                  d2 = -d2;
               }
            } else {
               d2 = 0.0;
            }
         }

         if (entity.entityWorld.isClient
            && (
               !entity.entityWorld.isChunkLoaded(new BlockPos((int)xCoord, 0, (int)zCoord))
                  || !entity.entityWorld.getChunk(new BlockPos((int)xCoord, 0, (int)zCoord)).isLoaded()
            )) {
            if (yCoord > 0.0) {
               d2 = -0.1;
            } else {
               d2 = 0.0;
            }
         } else {
            d2 -= 0.08;
         }

         d2 *= 0.98F;
         d *= f4;
         d3 *= f4;
      }

      return new Vec3d(xCoord, yCoord, zCoord);
   }

   public static Vec3d predictPositionFromHistory(LivingEntity entity, int n) {
      if (hasInvalidPositionHistory(entity)) {
         return new Vec3d(entity.x, entity.y, entity.z);
      }

      int[] ints = estimateStrafeForwardFromHistory(entity);
      return simulateFromHistory(entity, ints[0], ints[1], n, false);
   }

   public static boolean hasInvalidPositionHistory(LivingEntity entity) {
      return entity == null
         || entity.trackedPosX == Double.MAX_VALUE
         || entity.trackedPosY == Double.MAX_VALUE
         || entity.trackedPosZ == Double.MAX_VALUE
         || entity.realPosX == Double.MAX_VALUE
         || entity.realPosY == Double.MAX_VALUE
         || entity.realPosZ == Double.MAX_VALUE
         || entity.predictedPosX == Double.MAX_VALUE
         || entity.predictedPosY == Double.MAX_VALUE
         || entity.predictedPosZ == Double.MAX_VALUE;
   }

   public static Vec3d extrapolateLinearHorizontal(LivingEntity entity, int n) {
      if (entity == null) {
         return new Vec3d(0.0, 0.0, 0.0);
      }

      double[] doubles = MoveUtil.calculateMotion(0.15, 0.0F, 1.0F, entity.yaw);
      double d2 = entity.x + (entity.x - entity.prevX);
      double d3 = entity.z + (entity.z - entity.prevZ);

      for (int i = 0; i < n; i++) {
         d2 += doubles[0];
         d3 += doubles[1];
      }

      return new Vec3d(d2, entity.y, d3);
   }

   public static ArrayList predictTrajectoryFromServerPos(LivingEntity entity, int n) {
      if (hasInvalidPositionHistory(entity)) {
         return new ArrayList();
      }

      int[] ints = estimateStrafeForwardFromServerPos(entity);
      return simulateTrajectoryFromServerPos(entity, ints[0], ints[1], n);
   }

   public static int[] estimateStrafeForwardFromSnapshot(LivingEntity entity, EntityMotionSnapshot entityMotionSnapshot) {
      if (hasInvalidPositionHistory(entity)) {
         return new int[]{0, 0};
      }

      double d = 1000.0;
      int[] ints = new int[2];

      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            double d2 = simulateFromSnapshot(entity, entityMotionSnapshot, i, j, 1, true).squaredDistanceTo(entityMotionSnapshot.currentPos);
            if (d > d2) {
               d = d2;
               ints = new int[]{i, j};
            }

            if (d2 < 0.01 && i == 0 && j == 0) {
               ints = new int[2];
               d = 0.0;
            }
         }
      }

      return ints;
   }

   private static ArrayList simulateTrajectoryFromClientPos(LivingEntity entity, int n, int n2, int n3) {
      ArrayList list = new ArrayList();
      double posX = entity.x;
      double posY = entity.y;
      double posZ = entity.z;
      double lastTickPosX = entity.prevX;
      double lastTickPosY = entity.prevY;
      double lastTickPosZ = entity.prevZ;
      double d = posX - lastTickPosX;
      double d2 = posY - lastTickPosY;
      double d3 = posZ - lastTickPosZ;
      boolean onGround = entity.onGround;
      float f = n2;
      float f2 = n;
      float f3 = entity.width / 2.0F;
      Box box = new Box(posX - f3, posY, posZ - f3, posX + f3, posY + entity.height, posZ + f3);
      Box box2 = new Box(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
      boolean isCollidedHorizontally = entity.collidingHorizontally;
      boolean isCollidedVertically = entity.collidingVertically;
      float f4 = 0.91F;
      if (onGround) {
         f4 = entity.entityWorld.getBlockState(new BlockPos(MathHelper.floor(posX), MathHelper.floor(posY) - 1, MathHelper.floor(posZ))).getBlock().slipperiness
            * 0.91F;
      }

      if (entity.entityWorld.isClient
         && (
            !entity.entityWorld.isChunkLoaded(new BlockPos((int)posX, 0, (int)posZ))
               || !entity.entityWorld.getChunk(new BlockPos((int)posX, 0, (int)posZ)).isLoaded()
         )) {
         if (posY > 0.0) {
            d2 = -0.1;
         } else {
            d2 = 0.0;
         }
      } else {
         d2 -= 0.08;
      }

      d2 *= 0.98F;
      d *= f4;
      d3 *= f4;

      for (int i = 0; i < n3; i++) {
         d = posX - lastTickPosX;
         d3 = posZ - lastTickPosZ;
         f = n2;
         f2 = n;
         if (entity instanceof PlayerEntity && ((PlayerEntity)entity).hasItemInUse() && !entity.isRiding()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d) < motionZeroThreshold) {
            d = 0.0;
         }

         if (Math.abs(d2) < motionZeroThreshold) {
            d2 = 0.0;
         }

         if (Math.abs(d3) < motionZeroThreshold) {
            d3 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f5 = 0.91F;
         if (onGround) {
            f5 = entity.entityWorld.getBlockState(new BlockPos(MathHelper.floor(posX), MathHelper.floor(posY) - 1, MathHelper.floor(posZ))).getBlock().slipperiness
               * 0.91F;
         }

         float f6 = 0.16277136F / (f5 * f5 * f5);
         float f7;
         if (onGround) {
            f7 = (float)(mc.player.getBaseMoveSpeed() * f6);
         } else {
            f7 = entity.speedInAir;
         }

         float f8 = f * f + f2 * f2;
         if (f8 >= 1.0E-4F) {
            f8 = MathHelper.sqrt(f8);
            if (f8 < 1.0F) {
               f8 = 1.0F;
            }

            f8 = f7 / f8;
            f *= f8;
            f2 *= f8;
            float f9 = MathHelper.sin(entity.headYaw * (float) Math.PI / 180.0F);
            float f10 = MathHelper.cos(entity.headYaw * (float) Math.PI / 180.0F);
            d += f * f10 - f2 * f9;
            d3 += f2 * f10 + f * f9;
         }

         f5 = 0.91F;
         if (onGround) {
            f5 = mc.world.getBlockState(new BlockPos(MathHelper.floor(posX), MathHelper.floor(posY) - 1, MathHelper.floor(posZ))).getBlock().slipperiness
               * 0.91F;
         }

         if (d > 10.0 || d2 > 10.0 || d3 > 10.0) {
            return list;
         }

         double d4 = d;
         double d5 = d2;
         double d6 = d3;
         double d7 = d;
         double d8 = d3;
         boolean isSneaking = entity.isSneaking();
         if (entity.onGround && isSneaking) {
            double d9 = 0.05;

            while (d4 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d4, -1.0, 0.0)).isEmpty()) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
            }

            for (; d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d4, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }
         }

         List list2 = mc.world.getCollidingBoundingBoxesCapped(entity, box2.expanded(d4, d2, d6));
         Box box3 = box2;

         for (Box box4 : (Iterable<Box>)(Iterable)list2) {
            d5 = box4.intersectY(box2, d5);
         }

         box2 = box2.moved(0.0, d5, 0.0);
         boolean flag2 = onGround || d2 != d5 && d2 < 0.0;

         for (Box box5 : (Iterable<Box>)(Iterable)list2) {
            d4 = box5.intersectX(box2, d4);
         }

         box2 = box2.moved(d4, 0.0, 0.0);

         for (Box box6 : (Iterable<Box>)(Iterable)list2) {
            d6 = box6.intersectZ(box2, d6);
         }

         box2 = box2.moved(0.0, 0.0, d6);
         if (entity.stepHeight > 0.0F && flag2 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            Box box7 = box2;
            d5 = entity.stepHeight;
            List list3 = mc.world.getCollidingBoundingBoxesCapped(entity, box3.expanded(d7, d5, d8));
            Box box8 = box3.expanded(d7, 0.0, d8);
            double d13 = d5;

            for (Box box9 : (Iterable<Box>)(Iterable)list3) {
               d13 = box9.intersectY(box8, d13);
            }

            Box box10 = box3.moved(0.0, d13, 0.0);
            double d14 = d7;

            for (Box box11 : (Iterable<Box>)(Iterable)list3) {
               d14 = box11.intersectX(box10, d14);
            }

            box10 = box10.moved(d14, 0.0, 0.0);
            double d15 = d8;

            for (Box box12 : (Iterable<Box>)(Iterable)list3) {
               d15 = box12.intersectZ(box10, d15);
            }

            box10 = box10.moved(0.0, 0.0, d15);
            Box box13 = box3;
            double d16 = d5;

            for (Box box14 : (Iterable<Box>)(Iterable)list3) {
               d16 = box14.intersectY(box13, d16);
            }

            box13 = box13.moved(0.0, d16, 0.0);
            double d17 = d7;

            for (Box box15 : (Iterable<Box>)(Iterable)list3) {
               d17 = box15.intersectX(box13, d17);
            }

            box13 = box13.moved(d17, 0.0, 0.0);
            double d18 = d8;

            for (Box box16 : (Iterable<Box>)(Iterable)list3) {
               d18 = box16.intersectZ(box13, d18);
            }

            box13 = box13.moved(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box2 = box10;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box2 = box13;
            }

            for (Box box17 : (Iterable<Box>)(Iterable)list3) {
               d5 = box17.intersectY(box2, d5);
            }

            box2 = box2.moved(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box2 = box7;
            }
         }

         posX = (box2.minX + box2.maxX) / 2.0;
         posY = box2.minY;
         posZ = (box2.minZ + box2.maxZ) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = d2 != d5;
         onGround = isCollidedVertically && d2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var108 = false;
         }

         int n4 = MathHelper.floor(posX);
         int n5 = MathHelper.floor(posY - 0.2F);
         int n6 = MathHelper.floor(posZ);
         BlockPos pos = new BlockPos(n4, n5, n6);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d7 != d4) {
            d = 0.0;
         }

         if (d8 != d6) {
            d3 = 0.0;
         }

         if (d2 != d5) {
            if (block instanceof SlimeBlock) {
               if (entity.isSneaking()) {
                  d2 = 0.0;
               } else if (d2 < 0.0) {
                  d2 = -d2;
               }
            } else {
               d2 = 0.0;
            }
         }

         if (entity.entityWorld.isClient
            && (
               !entity.entityWorld.isChunkLoaded(new BlockPos((int)posX, 0, (int)posZ))
                  || !entity.entityWorld.getChunk(new BlockPos((int)posX, 0, (int)posZ)).isLoaded()
            )) {
            if (posY > 0.0) {
               d2 = -0.1;
            } else {
               d2 = 0.0;
            }
         } else {
            d2 -= 0.08;
         }

         d2 *= 0.98F;
         d *= f5;
         d3 *= f5;
         list.add(new Vec3d(posX, posY, posZ));
      }

      return list;
   }

   private static ArrayList simulateTrajectoryFromSnapshot(
      LivingEntity entity, EntityMotionSnapshot entityMotionSnapshot, int n, int n2, int n3, boolean flag, double d, double d2, double d3, boolean flag2
   ) {
      Vec3d vec = flag ? entityMotionSnapshot.prevPos : entityMotionSnapshot.currentPos;
      Vec3d vec2 = flag ? entityMotionSnapshot.prevPrevPos : entityMotionSnapshot.prevPos;
      double xCoord = vec.x;
      double yCoord = vec.y;
      double zCoord = vec.z;
      if (flag2) {
         xCoord = entity.realServerPosX / 32.0;
         yCoord = entity.realServerPosY / 32.0;
         zCoord = entity.realServerPosZ / 32.0;
      }

      double d4 = vec.x - vec2.x;
      double d5 = d2;
      double d6 = vec.z - vec2.z;
      boolean onGround = entityMotionSnapshot.onGround;
      float f = n2;
      float f2 = n;
      float f3 = entity.width / 2.0F;
      Box box = new Box(xCoord - f3, yCoord, zCoord - f3, xCoord + f3, yCoord + entity.height, zCoord + f3);
      Box box2 = new Box(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
      boolean isCollidedHorizontally = entity.collidingHorizontally;
      boolean isCollidedVertically = entity.collidingVertically;
      entity.isSprinting();
      ArrayList list = new ArrayList();

      for (int i = 0; i < n3; i++) {
         d4 = d;
         d6 = d3;
         f = n2;
         f2 = n;
         if (entity instanceof PlayerEntity && ((PlayerEntity)entity).hasItemInUse() && !entity.isRiding()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d) < motionZeroThreshold) {
            d4 = 0.0;
         }

         if (Math.abs(d5) < motionZeroThreshold) {
            d5 = 0.0;
         }

         if (Math.abs(d3) < motionZeroThreshold) {
            d6 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f4 = 0.91F;
         if (onGround) {
            f4 = entity.entityWorld.getBlockState(new BlockPos(MathHelper.floor(xCoord), MathHelper.floor(yCoord) - 1, MathHelper.floor(zCoord))).getBlock().slipperiness
               * 0.91F;
         }

         float f5 = 0.16277136F / (f4 * f4 * f4);
         if (onGround) {
            float f7 = entity.getSpeed() * f5;
         } else {
            float var96 = entity.speedInAir;
         }

         float f7 = f * f + f2 * f2;
         f4 = 0.91F;
         if (onGround) {
            f4 = mc.world.getBlockState(new BlockPos(MathHelper.floor(xCoord), MathHelper.floor(yCoord) - 1, MathHelper.floor(zCoord))).getBlock().slipperiness
               * 0.91F;
         }

         double d7 = d4;
         double d8 = d5;
         double d9 = d6;
         double d10 = d4;
         double d11 = d6;
         if (Math.abs(d4) > 100.0 || Math.abs(d5) > 100.0 || Math.abs(d6) > 100.0) {
            list.add(new Vec3d(xCoord, yCoord, zCoord));
            break;
         }

         boolean sneaking = entityMotionSnapshot.sneaking;
         if (entityMotionSnapshot.onGround && sneaking) {
            double d12 = 0.05;

            while (d7 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d7, -1.0, 0.0)).isEmpty()) {
               if (d7 < d12 && d7 >= -d12) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d12;
               } else {
                  d7 += d12;
               }

               d10 = d7;
            }

            for (; d9 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(0.0, -1.0, d9)).isEmpty(); d11 = d9) {
               if (d9 < d12 && d9 >= -d12) {
                  d9 = 0.0;
               } else if (d9 > 0.0) {
                  d9 -= d12;
               } else {
                  d9 += d12;
               }
            }

            for (; d7 != 0.0 && d9 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d7, -1.0, d9)).isEmpty(); d11 = d9) {
               if (d7 < d12 && d7 >= -d12) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d12;
               } else {
                  d7 += d12;
               }

               d10 = d7;
               if (d9 < d12 && d9 >= -d12) {
                  d9 = 0.0;
               } else if (d9 > 0.0) {
                  d9 -= d12;
               } else {
                  d9 += d12;
               }
            }
         }

         List list2 = mc.world.getCollidingBoundingBoxesCapped(entity, box2.expanded(d7, d5, d9));
         Box box3 = box2;

         for (Box box4 : (Iterable<Box>)(Iterable)list2) {
            d8 = box4.intersectY(box2, d8);
         }

         box2 = box2.moved(0.0, d8, 0.0);
         boolean flag4 = onGround || d5 != d8 && d5 < 0.0;

         for (Box box5 : (Iterable<Box>)(Iterable)list2) {
            d7 = box5.intersectX(box2, d7);
         }

         box2 = box2.moved(d7, 0.0, 0.0);

         for (Box box6 : (Iterable<Box>)(Iterable)list2) {
            d9 = box6.intersectZ(box2, d9);
         }

         box2 = box2.moved(0.0, 0.0, d9);
         if (entity.stepHeight > 0.0F && flag4 && (d10 != d7 || d11 != d9)) {
            double d13 = d7;
            double d14 = d8;
            double d15 = d9;
            Box box7 = box2;
            d8 = entity.stepHeight;
            List list3 = mc.world.getCollidingBoundingBoxesCapped(entity, box3.expanded(d10, d8, d11));
            Box box8 = box3.expanded(d10, 0.0, d11);
            double d16 = d8;

            for (Box box9 : (Iterable<Box>)(Iterable)list3) {
               d16 = box9.intersectY(box8, d16);
            }

            Box box10 = box3.moved(0.0, d16, 0.0);
            double d17 = d10;

            for (Box box11 : (Iterable<Box>)(Iterable)list3) {
               d17 = box11.intersectX(box10, d17);
            }

            box10 = box10.moved(d17, 0.0, 0.0);
            double d18 = d11;

            for (Box box12 : (Iterable<Box>)(Iterable)list3) {
               d18 = box12.intersectZ(box10, d18);
            }

            box10 = box10.moved(0.0, 0.0, d18);
            Box box13 = box3;
            double d19 = d8;

            for (Box box14 : (Iterable<Box>)(Iterable)list3) {
               d19 = box14.intersectY(box13, d19);
            }

            box13 = box13.moved(0.0, d19, 0.0);
            double d20 = d10;

            for (Box box15 : (Iterable<Box>)(Iterable)list3) {
               d20 = box15.intersectX(box13, d20);
            }

            box13 = box13.moved(d20, 0.0, 0.0);
            double d21 = d11;

            for (Box box16 : (Iterable<Box>)(Iterable)list3) {
               d21 = box16.intersectZ(box13, d21);
            }

            box13 = box13.moved(0.0, 0.0, d21);
            if (d17 * d17 + d18 * d18 > d20 * d20 + d21 * d21) {
               d7 = d17;
               d9 = d18;
               d8 = -d16;
               box2 = box10;
            } else {
               d7 = d20;
               d9 = d21;
               d8 = -d19;
               box2 = box13;
            }

            for (Box box17 : (Iterable<Box>)(Iterable)list3) {
               d8 = box17.intersectY(box2, d8);
            }

            box2 = box2.moved(0.0, d8, 0.0);
            if (d13 * d13 + d15 * d15 >= d7 * d7 + d9 * d9) {
               d7 = d13;
               d8 = d14;
               d9 = d15;
               box2 = box7;
            }
         }

         xCoord = (box2.minX + box2.maxX) / 2.0;
         yCoord = box2.minY;
         zCoord = (box2.minZ + box2.maxZ) / 2.0;
         isCollidedHorizontally = d10 != d7 || d11 != d9;
         isCollidedVertically = d5 != d8;
         onGround = isCollidedVertically && d5 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var104 = false;
         }

         int n4 = MathHelper.floor(xCoord);
         int n5 = MathHelper.floor(yCoord - 0.2F);
         int n6 = MathHelper.floor(zCoord);
         BlockPos pos = new BlockPos(n4, n5, n6);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d10 != d7) {
            d4 = 0.0;
         }

         if (d11 != d9) {
            d6 = 0.0;
         }

         if (d5 != d8) {
            if (block instanceof SlimeBlock) {
               if (entity.isSneaking()) {
                  d5 = 0.0;
               } else if (d5 < 0.0) {
                  d5 = -d5;
               }
            } else {
               d5 = 0.0;
            }
         }

         if (entity.entityWorld.isClient
            && (
               !entity.entityWorld.isChunkLoaded(new BlockPos((int)xCoord, 0, (int)zCoord))
                  || !entity.entityWorld.getChunk(new BlockPos((int)xCoord, 0, (int)zCoord)).isLoaded()
            )) {
            if (yCoord > 0.0) {
               d5 = -0.1;
            } else {
               d5 = 0.0;
            }
         } else {
            d5 -= 0.08;
         }

         d5 *= 0.98F;
         d4 *= f4;
         d6 *= f4;
         list.add(new Vec3d(xCoord, yCoord, zCoord));
      }

      return list;
   }

   public static boolean isOnGroundAtBox(LocalClientPlayerEntity player, Box box) {
      for (Box box2 : (Iterable<Box>)(Iterable)mc.world.getCollidingBoundingBoxesCapped(player, box)) {
         if (box2.intersectY(box, -0.078) != -0.078) {
            return true;
         }
      }

      return false;
   }

   public static ArrayList predictTrajectoryFromSnapshot(LivingEntity entity, EntityMotionSnapshot entityMotionSnapshot, int n, double d, double d2, double d3) {
      return predictTrajectoryFromSnapshot(entity, entityMotionSnapshot, n, d, d2, d3, false);
   }

   private static ArrayList simulateTrajectoryFromServerPos(LivingEntity entity, int n, int n2, int n3) {
      ArrayList list = new ArrayList();
      double d = entity.lastKnownX / 32.0;
      double d2 = entity.lastKnownY / 32.0;
      double d3 = entity.lastKnownZ / 32.0;
      double d4 = (entity.realPosX - entity.predictedPosX) / 2.0;
      double d5 = (entity.realPosY - entity.predictedPosY) / 2.0;
      double d6 = (entity.realPosZ - entity.predictedPosZ) / 2.0;
      boolean onGround = entity.onGround;
      float f = n2;
      float f2 = n;
      float f3 = entity.width / 2.0F;
      Box box = new Box(d - f3, d2, d3 - f3, d + f3, d2 + entity.height, d3 + f3);
      Box box2 = new Box(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
      boolean isCollidedHorizontally = entity.collidingHorizontally;
      boolean isCollidedVertically = entity.collidingVertically;
      float f4 = 0.91F;
      if (onGround) {
         f4 = entity.entityWorld.getBlockState(new BlockPos(MathHelper.floor(d), MathHelper.floor(d2) - 1, MathHelper.floor(d3))).getBlock().slipperiness
            * 0.91F;
      }

      if (entity.entityWorld.isClient
         && (!entity.entityWorld.isChunkLoaded(new BlockPos((int)d, 0, (int)d3)) || !entity.entityWorld.getChunk(new BlockPos((int)d, 0, (int)d3)).isLoaded())) {
         if (d2 > 0.0) {
            d5 = -0.1;
         } else {
            d5 = 0.0;
         }
      } else {
         d5 -= 0.08;
      }

      d5 *= 0.98F;
      d4 *= f4;
      d6 *= f4;

      for (int i = 0; i < n3; i++) {
         f = n2;
         f2 = n;
         if (entity instanceof PlayerEntity && ((PlayerEntity)entity).hasItemInUse() && !entity.isRiding()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d4) < motionZeroThreshold) {
            d4 = 0.0;
         }

         if (Math.abs(d5) < motionZeroThreshold) {
            d5 = 0.0;
         }

         if (Math.abs(d6) < motionZeroThreshold) {
            d6 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f5 = 0.91F;
         if (onGround) {
            f5 = entity.entityWorld.getBlockState(new BlockPos(MathHelper.floor(d), MathHelper.floor(d2) - 1, MathHelper.floor(d3))).getBlock().slipperiness
               * 0.91F;
         }

         float f6 = 0.16277136F / (f5 * f5 * f5);
         float f7;
         if (onGround) {
            f7 = (float)(mc.player.getBaseMoveSpeed() * f6);
         } else {
            f7 = entity.speedInAir;
         }

         float f8 = f * f + f2 * f2;
         if (f8 >= 1.0E-4F) {
            f8 = MathHelper.sqrt(f8);
            if (f8 < 1.0F) {
               f8 = 1.0F;
            }

            f8 = f7 / f8;
            f *= f8;
            f2 *= f8;
            float f9 = MathHelper.sin(entity.headYaw * (float) Math.PI / 180.0F);
            float f10 = MathHelper.cos(entity.headYaw * (float) Math.PI / 180.0F);
            d4 += f * f10 - f2 * f9;
            d6 += f2 * f10 + f * f9;
         }

         f5 = 0.91F;
         if (onGround) {
            f5 = mc.world.getBlockState(new BlockPos(MathHelper.floor(d), MathHelper.floor(d2) - 1, MathHelper.floor(d3))).getBlock().slipperiness * 0.91F;
         }

         if (d4 > 10.0 || d5 > 10.0 || d6 > 10.0) {
            return list;
         }

         double d7 = d4;
         double d8 = d5;
         double d9 = d6;
         double d10 = d4;
         double d11 = d6;
         boolean isSneaking = entity.isSneaking();
         if (entity.onGround && isSneaking) {
            double d12 = 0.05;

            while (d7 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d7, -1.0, 0.0)).isEmpty()) {
               if (d7 < d12 && d7 >= -d12) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d12;
               } else {
                  d7 += d12;
               }

               d10 = d7;
            }

            for (; d9 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(0.0, -1.0, d9)).isEmpty(); d11 = d9) {
               if (d9 < d12 && d9 >= -d12) {
                  d9 = 0.0;
               } else if (d9 > 0.0) {
                  d9 -= d12;
               } else {
                  d9 += d12;
               }
            }

            for (; d7 != 0.0 && d9 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d7, -1.0, d9)).isEmpty(); d11 = d9) {
               if (d7 < d12 && d7 >= -d12) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d12;
               } else {
                  d7 += d12;
               }

               d10 = d7;
               if (d9 < d12 && d9 >= -d12) {
                  d9 = 0.0;
               } else if (d9 > 0.0) {
                  d9 -= d12;
               } else {
                  d9 += d12;
               }
            }
         }

         List list2 = mc.world.getCollidingBoundingBoxesCapped(entity, box2.expanded(d7, d5, d9));
         Box box3 = box2;

         for (Box box4 : (Iterable<Box>)(Iterable)list2) {
            d8 = box4.intersectY(box2, d8);
         }

         box2 = box2.moved(0.0, d8, 0.0);
         boolean flag2 = onGround || d5 != d8 && d5 < 0.0;

         for (Box box5 : (Iterable<Box>)(Iterable)list2) {
            d7 = box5.intersectX(box2, d7);
         }

         box2 = box2.moved(d7, 0.0, 0.0);

         for (Box box6 : (Iterable<Box>)(Iterable)list2) {
            d9 = box6.intersectZ(box2, d9);
         }

         box2 = box2.moved(0.0, 0.0, d9);
         if (entity.stepHeight > 0.0F && flag2 && (d10 != d7 || d11 != d9)) {
            double d13 = d7;
            double d14 = d8;
            double d15 = d9;
            Box box7 = box2;
            d8 = entity.stepHeight;
            List list3 = mc.world.getCollidingBoundingBoxesCapped(entity, box3.expanded(d10, d8, d11));
            Box box8 = box3.expanded(d10, 0.0, d11);
            double d16 = d8;

            for (Box box9 : (Iterable<Box>)(Iterable)list3) {
               d16 = box9.intersectY(box8, d16);
            }

            Box box10 = box3.moved(0.0, d16, 0.0);
            double d17 = d10;

            for (Box box11 : (Iterable<Box>)(Iterable)list3) {
               d17 = box11.intersectX(box10, d17);
            }

            box10 = box10.moved(d17, 0.0, 0.0);
            double d18 = d11;

            for (Box box12 : (Iterable<Box>)(Iterable)list3) {
               d18 = box12.intersectZ(box10, d18);
            }

            box10 = box10.moved(0.0, 0.0, d18);
            Box box13 = box3;
            double d19 = d8;

            for (Box box14 : (Iterable<Box>)(Iterable)list3) {
               d19 = box14.intersectY(box13, d19);
            }

            box13 = box13.moved(0.0, d19, 0.0);
            double d20 = d10;

            for (Box box15 : (Iterable<Box>)(Iterable)list3) {
               d20 = box15.intersectX(box13, d20);
            }

            box13 = box13.moved(d20, 0.0, 0.0);
            double d21 = d11;

            for (Box box16 : (Iterable<Box>)(Iterable)list3) {
               d21 = box16.intersectZ(box13, d21);
            }

            box13 = box13.moved(0.0, 0.0, d21);
            if (d17 * d17 + d18 * d18 > d20 * d20 + d21 * d21) {
               d7 = d17;
               d9 = d18;
               d8 = -d16;
               box2 = box10;
            } else {
               d7 = d20;
               d9 = d21;
               d8 = -d19;
               box2 = box13;
            }

            for (Box box17 : (Iterable<Box>)(Iterable)list3) {
               d8 = box17.intersectY(box2, d8);
            }

            box2 = box2.moved(0.0, d8, 0.0);
            if (d13 * d13 + d15 * d15 >= d7 * d7 + d9 * d9) {
               d7 = d13;
               d8 = d14;
               d9 = d15;
               box2 = box7;
            }
         }

         d = (box2.minX + box2.maxX) / 2.0;
         d2 = box2.minY;
         d3 = (box2.minZ + box2.maxZ) / 2.0;
         isCollidedHorizontally = d10 != d7 || d11 != d9;
         isCollidedVertically = d5 != d8;
         onGround = isCollidedVertically && d5 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var98 = false;
         }

         int n4 = MathHelper.floor(d);
         int n5 = MathHelper.floor(d2 - 0.2F);
         int n6 = MathHelper.floor(d3);
         BlockPos pos = new BlockPos(n4, n5, n6);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d10 != d7) {
            d4 = 0.0;
         }

         if (d11 != d9) {
            d6 = 0.0;
         }

         if (d5 != d8) {
            if (block instanceof SlimeBlock) {
               if (entity.isSneaking()) {
                  d5 = 0.0;
               } else if (d5 < 0.0) {
                  d5 = -d5;
               }
            } else {
               d5 = 0.0;
            }
         }

         if (entity.entityWorld.isClient
            && (
               !entity.entityWorld.isChunkLoaded(new BlockPos((int)d, 0, (int)d3)) || !entity.entityWorld.getChunk(new BlockPos((int)d, 0, (int)d3)).isLoaded()
            )) {
            if (d2 > 0.0) {
               d5 = -0.1;
            } else {
               d5 = 0.0;
            }
         } else {
            d5 -= 0.08;
         }

         d5 *= 0.98F;
         d4 *= f5;
         d6 *= f5;
         list.add(new Vec3d(d, d2, d3));
      }

      return list;
   }

   private static Vec3d simulateFromPrevServerPos(LivingEntity entity, int n, int n2, int n3) {
      double predictedPosX = entity.predictedPosX;
      double predictedPosY = entity.predictedPosY;
      double predictedPosZ = entity.predictedPosZ;
      double d = MathHelper.clamp((entity.predictedPosX - entity.trackedPosX) / 2.0, -10.0, 10.0);
      double d2 = MathHelper.clamp((entity.predictedPosY - entity.trackedPosY) / 2.0, -10.0, 10.0);
      double d3 = MathHelper.clamp((entity.predictedPosZ - entity.trackedPosZ) / 2.0, -10.0, 10.0);
      boolean onGround = entity.onGround;
      float f = n2;
      float f2 = n;
      float f3 = entity.width / 2.0F;
      Box box = new Box(predictedPosX - f3, predictedPosY, predictedPosZ - f3, predictedPosX + f3, predictedPosY + entity.height, predictedPosZ + f3);
      Box box2 = new Box(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
      boolean isCollidedHorizontally = entity.collidingHorizontally;
      boolean isCollidedVertically = entity.collidingVertically;
      entity.isSprinting();

      for (int i = 0; i < n3; i++) {
         f = n2;
         f2 = n;
         if (entity instanceof PlayerEntity && ((PlayerEntity)entity).hasItemInUse() && !entity.isRiding()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d) < motionZeroThreshold) {
            d = 0.0;
         }

         if (Math.abs(d2) < motionZeroThreshold) {
            d2 = 0.0;
         }

         if (Math.abs(d3) < motionZeroThreshold) {
            d3 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f4 = 0.91F;
         if (onGround) {
            f4 = entity.entityWorld
                  .getBlockState(new BlockPos(MathHelper.floor(predictedPosX), MathHelper.floor(predictedPosY) - 1, MathHelper.floor(predictedPosZ)))
                  .getBlock()
                  .slipperiness
               * 0.91F;
         }

         float f5 = 0.16277136F / (f4 * f4 * f4);
         float f6;
         if (onGround) {
            f6 = entity.getSpeed() * f5;
         } else {
            f6 = entity.speedInAir;
         }

         float f7 = f * f + f2 * f2;
         if (f7 >= 1.0E-4F) {
            f7 = MathHelper.sqrt(f7);
            if (f7 < 1.0F) {
               f7 = 1.0F;
            }

            f7 = f6 / f7;
            f *= f7;
            f2 *= f7;
            float f8 = MathHelper.sin(entity.lastHeadYaw * (float) Math.PI / 180.0F);
            float f9 = MathHelper.cos(entity.lastHeadYaw * (float) Math.PI / 180.0F);
            d += f * f9 - f2 * f8;
            d3 += f2 * f9 + f * f8;
         }

         f4 = 0.91F;
         if (onGround) {
            f4 = mc.world
                  .getBlockState(new BlockPos(MathHelper.floor(predictedPosX), MathHelper.floor(predictedPosY) - 1, MathHelper.floor(predictedPosZ)))
                  .getBlock()
                  .slipperiness
               * 0.91F;
         }

         double d4 = d;
         double d5 = d2;
         double d6 = d3;
         double d7 = d;
         double d8 = d3;
         if (d > 100.0 || d2 > 100.0 || d3 > 100.0) {
            return new Vec3d(predictedPosX, predictedPosY, predictedPosZ);
         }

         boolean isSneaking = entity.isSneaking();
         if (entity.onGround && isSneaking) {
            double d9 = 0.05;

            while (d4 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d4, -1.0, 0.0)).isEmpty()) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
            }

            for (; d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(entity, box2.moved(d4, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }
         }

         List list = mc.world.getCollidingBoundingBoxesCapped(entity, box2.expanded(d4, d2, d6));
         Box box3 = box2;

         for (Box box4 : (Iterable<Box>)(Iterable)list) {
            d5 = box4.intersectY(box2, d5);
         }

         box2 = box2.moved(0.0, d5, 0.0);
         boolean flag2 = onGround || d2 != d5 && d2 < 0.0;

         for (Box box5 : (Iterable<Box>)(Iterable)list) {
            d4 = box5.intersectX(box2, d4);
         }

         box2 = box2.moved(d4, 0.0, 0.0);

         for (Box box6 : (Iterable<Box>)(Iterable)list) {
            d6 = box6.intersectZ(box2, d6);
         }

         box2 = box2.moved(0.0, 0.0, d6);
         if (entity.stepHeight > 0.0F && flag2 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            Box box7 = box2;
            d5 = entity.stepHeight;
            List list2 = mc.world.getCollidingBoundingBoxesCapped(entity, box3.expanded(d7, d5, d8));
            Box box8 = box3.expanded(d7, 0.0, d8);
            double d13 = d5;

            for (Box box9 : (Iterable<Box>)(Iterable)list2) {
               d13 = box9.intersectY(box8, d13);
            }

            Box box10 = box3.moved(0.0, d13, 0.0);
            double d14 = d7;

            for (Box box11 : (Iterable<Box>)(Iterable)list2) {
               d14 = box11.intersectX(box10, d14);
            }

            box10 = box10.moved(d14, 0.0, 0.0);
            double d15 = d8;

            for (Box box12 : (Iterable<Box>)(Iterable)list2) {
               d15 = box12.intersectZ(box10, d15);
            }

            box10 = box10.moved(0.0, 0.0, d15);
            Box box13 = box3;
            double d16 = d5;

            for (Box box14 : (Iterable<Box>)(Iterable)list2) {
               d16 = box14.intersectY(box13, d16);
            }

            box13 = box13.moved(0.0, d16, 0.0);
            double d17 = d7;

            for (Box box15 : (Iterable<Box>)(Iterable)list2) {
               d17 = box15.intersectX(box13, d17);
            }

            box13 = box13.moved(d17, 0.0, 0.0);
            double d18 = d8;

            for (Box box16 : (Iterable<Box>)(Iterable)list2) {
               d18 = box16.intersectZ(box13, d18);
            }

            box13 = box13.moved(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box2 = box10;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box2 = box13;
            }

            for (Box box17 : (Iterable<Box>)(Iterable)list2) {
               d5 = box17.intersectY(box2, d5);
            }

            box2 = box2.moved(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box2 = box7;
            }
         }

         predictedPosX = (box2.minX + box2.maxX) / 2.0;
         predictedPosY = box2.minY;
         predictedPosZ = (box2.minZ + box2.maxZ) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = d2 != d5;
         onGround = isCollidedVertically && d2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var92 = false;
         }

         int n4 = MathHelper.floor(predictedPosX);
         int n5 = MathHelper.floor(predictedPosY - 0.2F);
         int n6 = MathHelper.floor(predictedPosZ);
         BlockPos pos = new BlockPos(n4, n5, n6);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d7 != d4) {
            d = 0.0;
         }

         if (d8 != d6) {
            d3 = 0.0;
         }

         if (d2 != d5) {
            if (block instanceof SlimeBlock) {
               if (entity.isSneaking()) {
                  d2 = 0.0;
               } else if (d2 < 0.0) {
                  d2 = -d2;
               }
            } else {
               d2 = 0.0;
            }
         }

         if (entity.entityWorld.isClient
            && (
               !entity.entityWorld.isChunkLoaded(new BlockPos((int)predictedPosX, 0, (int)predictedPosZ))
                  || !entity.entityWorld.getChunk(new BlockPos((int)predictedPosX, 0, (int)predictedPosZ)).isLoaded()
            )) {
            if (predictedPosY > 0.0) {
               d2 = -0.1;
            } else {
               d2 = 0.0;
            }
         } else {
            d2 -= 0.08;
         }

         d2 *= 0.98F;
         d *= f4;
         d3 *= f4;
      }

      return new Vec3d(predictedPosX, predictedPosY, predictedPosZ);
   }
}
