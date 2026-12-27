package net.augustus.utils.target;

import net.augustus.Augustus;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;

public class TargetPriorityMetrics implements MC {
   public static double ultimateTargetScore(Entity entity, Rotation rotation, Entity entity2, double d, boolean flag) {
      if (entity instanceof LivingEntity) {
         float pitch = rotation.pitch;
         float yaw = rotation.yaw;
         if (RayTraceUtil.canSeeEntity(entity, 1.0F, yaw, pitch, d)) {
            double distanceToEntity = mc.player.distanceTo(entity);
            return ((LivingEntity)entity).damagedTimer * 6 + distanceToEntity;
         }
      }

      return entity instanceof LivingEntity && flag && entity2 != null && entity.getNetworkId() == entity2.getNetworkId() ? 1000.0 : 1000000.0;
   }

   public static double singleTargetScore(Entity entity, Entity entity2) {
      if (entity instanceof LivingEntity) {
         return entity2 != null && entity.getNetworkId() == entity2.getNetworkId()
            ? -1.0
            : Math.abs(
               RotationUtil.getAngleDiffToPos(
                  entity.x, entity.y, entity.z, Augustus.getInstance().getYawPitchHelper().realYaw, Augustus.getInstance().getYawPitchHelper().realPitch
               )[0]
            );
      } else {
         return 1000000.0;
      }
   }

   public static double healthScore(Entity entity) {
      return entity instanceof LivingEntity ? ((LivingEntity)entity).getCurrentHealth() : 1000000.0;
   }

   public static double distanceScore(Entity entity) {
      return mc.player.distanceTo(entity);
   }

   public static double shortAimSwitchScore(Entity entity, Rotation rotation, double d) {
      if (entity instanceof LivingEntity) {
         float pitch = rotation.pitch;
         float[] floats = RotationUtil.getAngleDiffToEntityNearestPoint(entity, rotation.yaw, pitch);
         float pitch2 = rotation.pitch;
         float yaw2 = rotation.yaw;
         return RayTraceUtil.canSeeEntity(entity, 1.0F, yaw2, pitch2, d)
            ? ((LivingEntity)entity).damagedTimer * 1000 + Math.sqrt(floats[0] * floats[0] + floats[1] * floats[1])
            : 11000.0 + Math.sqrt(floats[0] * floats[0] + floats[1] * floats[1]);
      } else {
         return 100000.0;
      }
   }

   public static double shortAimScore(Entity entity, Rotation rotation, double d) {
      if (entity instanceof LivingEntity) {
         float pitch = rotation.pitch;
         float[] floats = RotationUtil.getAngleDiffToEntityNearestPoint(entity, rotation.yaw, pitch);
         float pitch2 = rotation.pitch;
         float yaw2 = rotation.yaw;
         return RayTraceUtil.canSeeEntity(entity, 1.0F, yaw2, pitch2, d)
            ? Math.sqrt(floats[0] * floats[0] + floats[1] * floats[1])
            : 11000.0 + Math.sqrt(floats[0] * floats[0] + floats[1] * floats[1]);
      } else {
         return 1000000.0;
      }
   }

   public static double fovScore(Entity entity) {
      return entity instanceof LivingEntity
         ? Math.abs(
            RotationUtil.getAngleDiffToPos(
               entity.x, entity.y, entity.z, Augustus.getInstance().getYawPitchHelper().realYaw, Augustus.getInstance().getYawPitchHelper().realPitch
            )[0]
         )
         : 1000000.0;
   }
}
