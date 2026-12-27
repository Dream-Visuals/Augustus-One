package net.augustus.utils.rotation;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class EntityBoundsUtil {
   public static Box getEntityBoundingBox(Entity entity, boolean flag) {
      return getEntityBoundingBoxAt(entity, entity.getInterpolatedPos(1.0F), flag);
   }

   public static double getShortestAngleDistance(double d, double d2) {
      double d3 = Math.abs(d - d2);
      return Math.min(d3, 360.0 - d3);
   }

   public static double getSignedAngleDifference(double d, double d2) {
      double shortestAngleDistance = getShortestAngleDistance(d, d2);
      double d3 = wrapAngle180(d + shortestAngleDistance);
      double d4 = wrapAngle180(d - shortestAngleDistance);
      if (getShortestAngleDistance(d3, d2) > getShortestAngleDistance(d4, d2)) {
         shortestAngleDistance = -shortestAngleDistance;
      }

      return shortestAngleDistance;
   }

   public static Box createBoundingBox(Vec3d vec, float f, float f2, float f3) {
      if (vec == null) {
         return null;
      }

      f2 /= 2.0F;
      return new Box(vec.x - f2 - f, vec.y - f, vec.z - f2 - f, vec.x + f2 + f, vec.y + f3 + f, vec.z + f2 + f);
   }

   public static double wrapAngle180(double d) {
      d %= 360.0;
      if (d >= 180.0) {
         d -= 360.0;
      }

      if (d < -180.0) {
         d += 360.0;
      }

      return d;
   }

   public static Box getEntityBoundingBoxAt(Entity entity, Vec3d vec, boolean flag) {
      float f = flag ? entity.getPickRadius() : 0.0F;
      float height = entity.height;
      return createBoundingBox(vec, f, entity.width, height);
   }

   public static double getShortestSignedAngleDelta(double d, double d2) {
      double shortestAngularDistance = HitboxAngleUtil.getShortestAngularDistance(d, d2);
      double d4 = MathHelper.wrapDegrees(d + shortestAngularDistance);
      double d5 = MathHelper.wrapDegrees(d - shortestAngularDistance);
      if (HitboxAngleUtil.getShortestAngularDistance(d4, d2) > HitboxAngleUtil.getShortestAngularDistance(d5, d2)) {
         shortestAngularDistance = -shortestAngularDistance;
      }

      return shortestAngularDistance;
   }

   public static Box createPlayerBoundingBox(Vec3d vec, boolean flag) {
      float f = flag ? 0.1F : 0.0F;
      float f2 = 1.8F;
      return createBoundingBox(vec, f, 0.6F, f2);
   }
}
