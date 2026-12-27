package baritone.api.utils;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;

public final class RayTraceUtils {
   public static HitResult rayTraceTowards(Entity entity, Rotation rotation, double d) {
      return rayTraceTowards(entity, rotation, d, false);
   }

   public static HitResult rayTraceTowards(Entity entity, Rotation rotation, double d, boolean flag) {
      Vec3d vec;
      if (flag) {
         vec = inferSneakingEyePosition(entity);
      } else {
         vec = entity.getEyePosition(1.0F);
      }

      Vec3d vec2 = RotationUtils.calcLookDirectionFromRotation(rotation);
      Vec3d vec3 = vec.add(vec2.x * d, vec2.y * d, vec2.z * d);
      return entity.entityWorld.rayTraceBlocks(vec.x, vec.y, vec.z, vec3.x, vec3.y, vec3.z, false, false, true);
   }

   private RayTraceUtils() {
   }

   public static Vec3d inferSneakingEyePosition(Entity entity) {
      return new Vec3d(entity.x, entity.y + IPlayerContext.eyeHeight(true), entity.z);
   }
}
