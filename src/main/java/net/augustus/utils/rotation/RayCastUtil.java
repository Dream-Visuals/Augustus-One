package net.augustus.utils.rotation;

import com.google.common.base.Predicates;
import java.util.List;
import net.augustus.utils.EntityCollidablePredicate;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.simulation.TrajectoryPredictionUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public class RayCastUtil implements MC {
   public static HitResult rayCastFromPosition(float f, Vec3d vec, float f2, float f3) {
      HitResult hit = null;
      Entity renderViewEntity = mc.getCamera();
      if (renderViewEntity != null && mc.world != null) {
         mc.targetEntity = (Entity)null;
         double blockReachDistance = mc.interactionManager.getReach();
         hit = renderViewEntity.rayTraceCustom(blockReachDistance, f, f2, f3, vec.x, vec.y, vec.z);
         double d = blockReachDistance;
         Vec3d vec2 = vec.add(0.0, renderViewEntity.getEyeHeight(), 0.0);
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
            d = hit.facePos.distanceTo(vec2);
         }

         Vec3d lookCustom2 = renderViewEntity.getLookCustom2(f, f2, f3);
         Vec3d vec3 = vec2.add(lookCustom2.x * blockReachDistance, lookCustom2.y * blockReachDistance, lookCustom2.z * blockReachDistance);
         Entity entity = null;
         Vec3d vec4 = null;
         float f4 = 1.0F;
         List list = mc.world
            .getEntities(
               renderViewEntity,
               renderViewEntity.getShape()
                  .expanded(lookCustom2.x * blockReachDistance, lookCustom2.y * blockReachDistance, lookCustom2.z * blockReachDistance)
                  .grown(f4, f4, f4),
               Predicates.and(EntityFilter.NOT_SPECTATOR, new EntityCollidablePredicate(mc.gameRenderer))
            );
         double d2 = d;

         for (Object obj2 : list) {
            Entity entity2 = (Entity)obj2;
            float collisionBorderSize = entity2.getPickRadius();
            Box box = entity2.getShape().grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            HitResult hit2 = box.clip(vec2, vec3);
            if (box.contains(vec2)) {
               if (d2 >= 0.0) {
                  entity = entity2;
                  vec4 = hit2 == null ? vec2 : hit2.facePos;
                  d2 = 0.0;
               }
            } else if (hit2 != null) {
               double distance = vec2.distanceTo(hit2.facePos);
               if (distance < d2 || d2 == 0.0) {
                  if (entity2 == renderViewEntity.vehicle) {
                     if (d2 == 0.0) {
                        entity = entity2;
                        vec4 = hit2.facePos;
                     }
                  } else {
                     entity = entity2;
                     vec4 = hit2.facePos;
                     d2 = distance;
                  }
               }
            }
         }

         if (entity != null && flag && vec2.distanceTo(vec4) > 3.0) {
            entity = null;
            hit = new HitResult(Type.MISS, vec4, null, new BlockPos(vec4));
         }

         if (entity != null && (d2 < d || hit == null)) {
            hit = new HitResult(entity, vec4);
            if (!(entity instanceof LivingEntity) && entity instanceof ItemFrameEntity) {
            }
         }
      }

      return hit;
   }

   public static HitResult rayCast(float f, float f2, float f3) {
      return rayCastFromPosition(f, new Vec3d(mc.player.x, mc.player.y, mc.player.z), f2, f3);
   }

   public static HitResult rayCastPredicted(int n, Rotation rotation, double d) {
      HitResult hit = null;
      Entity renderViewEntity = mc.getCamera();
      if (renderViewEntity != null && mc.world != null) {
         mc.targetEntity = (Entity)null;
         double blockReachDistance = mc.interactionManager.getReach();
         blockReachDistance = Math.max(blockReachDistance, d);
         hit = renderViewEntity.rayTraceCustom(blockReachDistance, n + 1.0F, rotation.yaw, rotation.pitch);
         double d2 = blockReachDistance;
         double[] doubles = PlayerUtil.predictPlayerPosition(n - 1, mc.player);
         Vec3d vec = new Vec3d(doubles[0], doubles[1] + mc.player.getEyeHeight(), doubles[2]);
         boolean flag = false;
         if (mc.interactionManager.hasExtendedReach()) {
            blockReachDistance = 6.0;
            d2 = 6.0;
         } else {
            if (blockReachDistance > 3.0) {
               flag = true;
            }

            blockReachDistance = blockReachDistance;
         }

         if (hit != null) {
            d2 = hit.facePos.distanceTo(vec);
         }

         blockReachDistance = Math.max(blockReachDistance, d);
         d2 = Math.max(d2, d);
         Vec3d lookCustom2 = renderViewEntity.getLookCustom2(1.0F, rotation.yaw, rotation.pitch);
         Vec3d vec2 = vec.add(lookCustom2.x * blockReachDistance, lookCustom2.y * blockReachDistance, lookCustom2.z * blockReachDistance);
         Entity entity = null;
         Vec3d vec3 = null;
         float f = 1.0F;
         float f2 = renderViewEntity.width / 2.0F;
         Box box = new Box(doubles[0] - f2, doubles[1], doubles[2] - f2, doubles[0] + f2, doubles[1] + renderViewEntity.height, doubles[2] + f2);
         List list = mc.world
            .getEntities(
               renderViewEntity,
               box.expanded(lookCustom2.x * blockReachDistance, lookCustom2.y * blockReachDistance, lookCustom2.z * blockReachDistance).grown(f, f, f),
               Predicates.and(EntityFilter.NOT_SPECTATOR)
            );
         double d3 = d2;
         Object obj2 = null;

         for (int i = 0; i < list.size(); i++) {
            Entity entity2 = (Entity)list.get(i);
            float collisionBorderSize = entity2.getPickRadius();
            float f3 = entity2.width / 2.0F;
            Box entityBoundingBox = renderViewEntity.getShape();
            if (entity2 instanceof LivingEntity) {
               LivingEntity entity3 = (LivingEntity)entity2;
               int n2 = mc.player.ticks + n;
               int ticksExisted = mc.player.ticks;
               Vec3d clampedPosition = TrajectoryPredictionUtil.getClampedPosition(
                  TrajectoryPredictionUtil.predictTargetPositions(mc.player, entity3, ticksExisted, n2, true), 999999
               );
               entityBoundingBox = new Box(
                  clampedPosition.x - f3,
                  clampedPosition.y,
                  clampedPosition.z - f3,
                  clampedPosition.x + f3,
                  clampedPosition.y + renderViewEntity.height,
                  clampedPosition.z + f3
               );
            }

            Box box2 = entityBoundingBox.grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            HitResult hit2 = box2.clip(vec, vec2);
            if (box2.contains(vec)) {
               if (d3 >= 0.0) {
                  entity = entity2;
                  vec3 = hit2 == null ? vec : hit2.facePos;
                  d3 = 0.0;
               }
            } else if (hit2 != null) {
               double distance = vec.distanceTo(hit2.facePos);
               if (distance < d3 || d3 == 0.0) {
                  if (entity2 == renderViewEntity.vehicle) {
                     if (d3 == 0.0) {
                        entity = entity2;
                        vec3 = hit2.facePos;
                     }
                  } else {
                     entity = entity2;
                     vec3 = hit2.facePos;
                     d3 = distance;
                  }
               }
            }
         }

         if (entity != null && flag && vec.distanceTo(vec3) > d) {
            entity = null;
            hit = new HitResult(Type.MISS, vec3, null, new BlockPos(vec3));
         }

         if (entity != null && (d3 < d2 || hit == null)) {
            hit = new HitResult(entity, vec3);
            if (!(entity instanceof LivingEntity) && entity instanceof ItemFrameEntity) {
            }
         }
      }

      return hit;
   }

   public static HitResult rayCastFromPosition(float f, Vec3d vec, Rotation rotation) {
      return rayCastFromPosition(f, vec, rotation.yaw, rotation.pitch);
   }

   public static HitResult rayCast(float f, Rotation rotation) {
      return rayCastFromPosition(f, new Vec3d(mc.player.x, mc.player.y, mc.player.z), rotation.yaw, rotation.pitch);
   }
}
