package net.augustus.utils.rotation;

import com.google.common.base.Predicates;
import java.util.List;
import net.augustus.utils.EntityCollidablePredicate;
import net.augustus.utils.interfaces.MC;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public class RayTraceUtil implements MC {
   public static HitResult rayTraceEntity(float f, Rotation rotation, double d, double d2) {
      return rayTrace(f, rotation.yaw, rotation.pitch, d, 4.5, d2);
   }

   public static boolean canSeeEntity(Entity entity, float f, float f2, float f3, double d) {
      Vec3d positionEyes = mc.player.getEyePosition(f);
      float collisionBorderSize = entity.getPickRadius();
      double d2 = MathHelper.clamp(positionEyes.x, entity.getShape().minX - collisionBorderSize, entity.getShape().maxX + collisionBorderSize);
      double d3 = MathHelper.clamp(positionEyes.y, entity.getShape().minY - collisionBorderSize, entity.getShape().maxY + collisionBorderSize);
      double d4 = MathHelper.clamp(positionEyes.z, entity.getShape().minZ - collisionBorderSize, entity.getShape().maxZ + collisionBorderSize);
      double d5 = d2 - mc.player.x;
      double d6 = d3 - (mc.player.y + mc.player.getEyeHeight());
      double d7 = d4 - mc.player.z;
      float f4 = (float)(MathHelper.fastAtan2(d7, d5) * 180.0 / Math.PI - 90.0);
      float f5 = (float)(-(MathHelper.fastAtan2(d6, MathHelper.sqrt(d5 * d5 + d7 * d7)) * 180.0 / Math.PI));
      float f6 = RotationUtil.updateAngle(f2, f4, 180.0F);
      float f7 = RotationUtil.updateAngle(f3, f5, 180.0F);
      HitResult hit = rayTrace(1.0F, f6, f7, d, 6.0, 0.0);
      return hit != null && hit.type == Type.ENTITY && hit.entity.getNetworkId() == entity.getNetworkId();
   }

   public static HitResult rayTraceBlock(BlockPos pos, float f, float f2, double d) {
      Vec3d vectorForRotation = mc.player.getRotationVector(f2, f);
      Vec3d positionEyes = mc.player.getEyePosition(1.0F);
      Vec3d vec = positionEyes.add(vectorForRotation.x * d, vectorForRotation.y * d, vectorForRotation.z * d);
      Block block = mc.world.getBlockState(pos).getBlock();
      Box box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + block.getMaxX(), pos.getY() + block.getMaxY(), pos.getZ() + block.getMaxZ())
         .contract(0.025, 0.025, 0.025);
      double d2 = MathHelper.clamp(positionEyes.x, box.minX, box.maxX);
      double d3 = MathHelper.clamp(positionEyes.y, box.minY, box.maxY);
      double d4 = MathHelper.clamp(positionEyes.z, box.minZ, box.maxZ);
      HitResult hit = box.clip(new Vec3d(d2, d3, d4), vec);
      if (hit != null) {
         hit.setBlockPos(pos);
      }

      return hit;
   }

   public static HitResult rayTraceEntity(float f, float f2, float f3, double d, double d2) {
      return rayTrace(f, f2, f3, d, 4.5, d2);
   }

   public static HitResult rayTraceCurrentLook(float f) {
      HitResult hit = null;
      Entity renderViewEntity = mc.getCamera();
      if (renderViewEntity != null && mc.world != null) {
         double blockReachDistance = mc.interactionManager.getReach();
         hit = renderViewEntity.rayTrace(blockReachDistance, f);
         double d = blockReachDistance;
         Vec3d positionEyes = renderViewEntity.getEyePosition(f);
         boolean flag = false;
         if (mc.interactionManager.hasExtendedReach()) {
            blockReachDistance = 6.0;
            d = 6.0;
         } else {
            if (blockReachDistance > 3.0) {
               flag = true;
            }

            blockReachDistance = blockReachDistance;
         }

         if (hit != null) {
            d = hit.facePos.distanceTo(positionEyes);
         }

         Vec3d look = renderViewEntity.getRotationVector(f);
         Vec3d vec = positionEyes.add(look.x * blockReachDistance, look.y * blockReachDistance, look.z * blockReachDistance);
         Entity entity = null;
         Vec3d vec2 = null;
         float f2 = 1.0F;
         List list = mc.world
            .getEntities(
               renderViewEntity,
               renderViewEntity.getShape().expanded(look.x * blockReachDistance, look.y * blockReachDistance, look.z * blockReachDistance).grown(f2, f2, f2),
               Predicates.and(EntityFilter.NOT_SPECTATOR, new EntityCollidablePredicate(mc.gameRenderer))
            );
         double d2 = d;
         Object obj = null;

         for (int i = 0; i < list.size(); i++) {
            Entity entity2 = (Entity)list.get(i);
            float collisionBorderSize = entity2.getPickRadius();
            Box box = entity2.getShape().grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            HitResult hit2 = box.clip(positionEyes, vec);
            if (box.contains(positionEyes)) {
               if (d2 >= 0.0) {
                  entity = entity2;
                  vec2 = hit2 == null ? positionEyes : hit2.facePos;
                  d2 = 0.0;
               }
            } else if (hit2 != null) {
               double distance = positionEyes.distanceTo(hit2.facePos);
               if (distance < d2 || d2 == 0.0) {
                  if (entity2 == renderViewEntity.vehicle) {
                     if (d2 == 0.0) {
                        entity = entity2;
                        vec2 = hit2.facePos;
                     }
                  } else {
                     entity = entity2;
                     vec2 = hit2.facePos;
                     d2 = distance;
                  }
               }
            }
         }

         if (entity != null && flag && positionEyes.distanceTo(vec2) > 3.0) {
            entity = null;
            hit = new HitResult(Type.MISS, vec2, null, new BlockPos(vec2));
         }

         if (entity != null && (d2 < d || hit == null)) {
            hit = new HitResult(entity, vec2);
            if (!(entity instanceof LivingEntity) && entity instanceof ItemFrameEntity) {
            }
         }
      }

      return hit;
   }

   public static HitResult rayTrace(float f, float f2, float f3, double d, double d2, double d3, boolean flag) {
      return rayTraceCustom(f, f2, f3, d, d2, d3, flag, mc.player.x, mc.player.y, mc.player.z, (Box)null, (LivingEntity)null);
   }

   public static HitResult rayTraceDefaultReach(float f, float f2, float f3) {
      return rayTrace(f, f2, f3, 3.0, mc.interactionManager.getReach(), 0.0);
   }

   public static HitResult rayTraceCustom(
      float f, float f2, float f3, double d, double d2, double d3, boolean flag, double d4, double d5, double d6, Box box, LivingEntity entity
   ) {
      HitResult hit = null;
      Entity renderViewEntity = mc.getCamera();
      if (renderViewEntity != null && mc.world != null) {
         double d7 = Math.max(d2, d);
         if (!flag) {
            hit = renderViewEntity.rayTraceCustom(d7, f, f2, f3, d4, d5, d6);
         }

         double d8 = d7;
         double d9 = f == 1.0F ? d4 : renderViewEntity.lastX + (renderViewEntity.x - renderViewEntity.lastX) * f;
         double d10 = f == 1.0F
            ? d5 + renderViewEntity.getEyeHeight()
            : renderViewEntity.lastY + (renderViewEntity.y - renderViewEntity.lastY) * f + renderViewEntity.getEyeHeight();
         double d11 = f == 1.0F ? d6 : renderViewEntity.lastZ + (renderViewEntity.z - renderViewEntity.lastZ) * f;
         boolean flag2 = false;
         if (mc.interactionManager.hasExtendedReach()) {
            d7 = 6.0;
            d8 = 6.0;
         } else {
            if (d7 > 3.0) {
               flag2 = true;
            }

            d7 = d7;
         }

         if (hit != null) {
            d8 = hit.facePos.distanceTo(d9, d10, d11);
         }

         d7 = Math.max(d7, d);
         float f4 = f2;
         float f5 = f3;
         if (f != 1.0F && f != 2.0F) {
            f5 = renderViewEntity.lastPitch + (renderViewEntity.pitch - renderViewEntity.lastPitch) * f;
            f4 = renderViewEntity.lastYaw + (renderViewEntity.yaw - renderViewEntity.lastYaw) * f;
         }

         float f6 = MathHelper.cos(-f4 * (float) (Math.PI / 180.0) - (float) Math.PI);
         float f7 = MathHelper.sin(-f4 * (float) (Math.PI / 180.0) - (float) Math.PI);
         float f8 = -MathHelper.cos(-f5 * (float) (Math.PI / 180.0));
         float f9 = MathHelper.sin(-f5 * (float) (Math.PI / 180.0));
         double d12 = f7 * f8;
         double d13 = f9;
         double d14 = f6 * f8;
         double d15 = d9 + d12 * d7;
         double d16 = d10 + d13 * d7;
         double d17 = d11 + d14 * d7;
         Entity entity2 = null;
         Vec3d vec = null;
         float f10 = 1.0F;
         List list = mc.world
            .getEntities(
               renderViewEntity,
               renderViewEntity.getShape().expanded(d12 * d7, d13 * d7, d14 * d7).grown(f10, f10, f10),
               Predicates.and(EntityFilter.NOT_SPECTATOR, new EntityCollidablePredicate(mc.gameRenderer))
            );
         if (entity != null && !list.contains(entity)) {
            list.add(entity);
         }

         double d18 = d8;

         for (int i = 0; i < list.size(); i++) {
            Entity entity3 = (Entity)list.get(i);
            float f11 = (float)(entity3.getPickRadius() + d3);
            Box box2;
            if (entity3 == entity) {
               box2 = box;
            } else {
               box2 = entity3.getShape().grown(f11, f11, f11);
            }

            HitResult hit2 = box2.calculateInterceptFast(d9, d10, d11, d15, d16, d17);
            if (box2.isVecInside(d9, d10, d11)) {
               if (d18 >= 0.0) {
                  entity2 = entity3;
                  vec = hit2 == null ? new Vec3d(d9, d10, d11) : hit2.facePos;
                  d18 = 0.0;
               }
            } else if (hit2 != null) {
               double distance = hit2.facePos.distanceTo(d9, d10, d11);
               if (distance < d18 || d18 == 0.0) {
                  if (entity3 == renderViewEntity.vehicle) {
                     if (d18 == 0.0) {
                        entity2 = entity3;
                        vec = hit2.facePos;
                     }
                  } else {
                     entity2 = entity3;
                     vec = hit2.facePos;
                     d18 = distance;
                  }
               }
            }
         }

         if (entity2 != null && flag2 && vec.distanceTo(d9, d10, d11) > d) {
            entity2 = null;
            hit = new HitResult(Type.MISS, vec, null, new BlockPos(vec), true);
         }

         if (entity2 != null && (d18 < d8 || hit == null)) {
            hit = new HitResult(entity2, vec);
         }
      }

      return hit;
   }

   public static HitResult rayTraceServerPositions() {
      HitResult hit = null;
      Entity renderViewEntity = mc.getCamera();
      if (renderViewEntity != null && mc.world != null) {
         double blockReachDistance = mc.interactionManager.getReach();
         hit = renderViewEntity.rayTrace(blockReachDistance, 1.0F);
         double d = blockReachDistance;
         Vec3d positionEyes = renderViewEntity.getEyePosition(1.0F);
         boolean flag = false;
         if (mc.interactionManager.hasExtendedReach()) {
            blockReachDistance = 6.0;
            d = 6.0;
         } else {
            if (blockReachDistance > 3.0) {
               flag = true;
            }

            blockReachDistance = blockReachDistance;
         }

         if (hit != null) {
            d = hit.facePos.distanceTo(positionEyes);
         }

         Vec3d look = renderViewEntity.getRotationVector(1.0F);
         Vec3d vec = positionEyes.add(look.x * blockReachDistance, look.y * blockReachDistance, look.z * blockReachDistance);
         Entity entity = null;
         Vec3d vec2 = null;
         float f = 1.0F;
         List list = mc.world
            .getEntities(
               renderViewEntity,
               renderViewEntity.getShape().expanded(look.x * blockReachDistance, look.y * blockReachDistance, look.z * blockReachDistance).grown(f, f, f),
               Predicates.and(EntityFilter.NOT_SPECTATOR, new EntityCollidablePredicate(mc.gameRenderer))
            );
         double d2 = d;
         Object obj = null;

         for (int i = 0; i < list.size(); i++) {
            Entity entity2 = (Entity)list.get(i);
            float collisionBorderSize = entity2.getPickRadius();
            Box box = entity2.getShape().grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            if (entity2 instanceof LivingEntity && ((LivingEntity)entity2).interpolatedServerPos != null) {
               LivingEntity entity3 = (LivingEntity)entity2;
               float f2 = entity2.width / 2.0F;
               box = new Box(
                     entity3.interpolatedServerPos.x - f2,
                     entity3.interpolatedServerPos.y,
                     entity3.interpolatedServerPos.z - f2,
                     entity3.interpolatedServerPos.x + f2,
                     entity3.interpolatedServerPos.y + entity3.height,
                     entity3.interpolatedServerPos.z + f2
                  )
                  .grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            }

            HitResult hit2 = box.clip(positionEyes, vec);
            if (box.contains(positionEyes)) {
               if (d2 >= 0.0) {
                  entity = entity2;
                  vec2 = hit2 == null ? positionEyes : hit2.facePos;
                  d2 = 0.0;
               }
            } else if (hit2 != null) {
               double distance = positionEyes.distanceTo(hit2.facePos);
               if (distance < d2 || d2 == 0.0) {
                  if (entity2 == renderViewEntity.vehicle) {
                     if (d2 == 0.0) {
                        entity = entity2;
                        vec2 = hit2.facePos;
                     }
                  } else {
                     entity = entity2;
                     vec2 = hit2.facePos;
                     d2 = distance;
                  }
               }
            }
         }

         if (entity != null && flag && positionEyes.distanceTo(vec2) > 3.0) {
            entity = null;
            hit = new HitResult(Type.MISS, vec2, null, new BlockPos(vec2));
         }

         if (entity != null && (d2 < d || hit == null)) {
            hit = new HitResult(entity, vec2);
            if (!(entity instanceof LivingEntity) && entity instanceof ItemFrameEntity) {
            }
         }
      }

      return hit;
   }

   public static HitResult rayTrace(float f, Rotation rotation, double d, double d2, double d3) {
      return rayTrace(f, rotation.yaw, rotation.pitch, d, d2, d3);
   }

   public static HitResult rayTrace(float f, float f2, float f3, double d, double d2, double d3) {
      return rayTrace(f, f2, f3, d, d2, d3, false);
   }

   public static HitResult rayTraceSingleBox(float f, float f2, double d, double d2, double d3, double d4, Box box, LivingEntity entity) {
      HitResult hit = null;
      Entity renderViewEntity = mc.getCamera();
      if (renderViewEntity != null && mc.world != null) {
         double d5 = 6.0;
         d5 = Math.max(d5, d);
         double d6 = d5;
         double d7 = d3 + renderViewEntity.getEyeHeight();
         boolean flag = false;
         if (mc.interactionManager.hasExtendedReach()) {
            d5 = 6.0;
            d6 = 6.0;
         } else if (d5 > 3.0) {
            flag = true;
         }

         d5 = Math.max(d5, d);
         float f3 = MathHelper.cos(-f * (float) (Math.PI / 180.0) - (float) Math.PI);
         float f4 = MathHelper.sin(-f * (float) (Math.PI / 180.0) - (float) Math.PI);
         float f5 = -MathHelper.cos(-f2 * (float) (Math.PI / 180.0));
         float f6 = MathHelper.sin(-f2 * (float) (Math.PI / 180.0));
         double d8 = f4 * f5;
         double d9 = f6;
         double d10 = f3 * f5;
         double d11 = d2 + d8 * d5;
         double d12 = d7 + d9 * d5;
         double d13 = d4 + d10 * d5;
         LivingEntity entity2 = null;
         Vec3d vec = null;
         HitResult hit2 = box.calculateInterceptFast(d2, d7, d4, d11, d12, d13);
         if (box.isVecInside(d2, d7, d4)) {
            if (d6 >= 0.0) {
               entity2 = entity;
               vec = hit2 == null ? new Vec3d(d2, d7, d4) : hit2.facePos;
               double var40 = 0.0;
            }
         } else if (hit2 != null && (hit2.facePos.distanceTo(d2, d7, d4) < d6 || d6 == 0.0)) {
            if (entity == renderViewEntity.vehicle) {
               if (d6 == 0.0) {
                  entity2 = entity;
                  vec = hit2.facePos;
               }
            } else {
               entity2 = entity;
               vec = hit2.facePos;
            }
         }

         if (entity2 != null && flag && vec.distanceTo(d2, d7, d4) > d) {
            entity2 = null;
            hit = new HitResult(Type.MISS, vec, null, new BlockPos(vec), true);
         }

         if (entity2 != null) {
            hit = new HitResult(entity2, vec);
         }
      }

      return hit == null ? new HitResult(Type.MISS, Vec3d.ZERO, Direction.NORTH, null) : hit;
   }
}
