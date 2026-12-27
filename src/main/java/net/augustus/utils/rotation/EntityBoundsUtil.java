package net.augustus.utils.rotation;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

public class EntityBoundsUtil {
   public static C_82690114 getEntityBoundingBox(C_42232651 entity, boolean flag) {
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

   public static C_82690114 createBoundingBox(C_94584382 vec, float f, float f2, float f3) {
      if (vec == null) {
         return null;
      } else {
         f2 /= 2.0F;
         return new C_82690114(
            vec.f_96140729 - f2 - f, vec.f_95060918 - f, vec.f_88390642 - f2 - f, vec.f_96140729 + f2 + f, vec.f_95060918 + f3 + f, vec.f_88390642 + f2 + f
         );
      }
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

   public static C_82690114 getEntityBoundingBoxAt(C_42232651 entity, C_94584382 vec, boolean flag) {
      float f = flag ? entity.m_27118460() : 0.0F;
      float height = entity.f_80245663;
      return createBoundingBox(vec, f, entity.f_89295741, height);
   }

   public static double getShortestSignedAngleDelta(double d, double d2) {
      double shortestAngularDistance = HitboxAngleUtil.getShortestAngularDistance(d, d2);
      double d4 = C_45510667.m_26112402(d + shortestAngularDistance);
      double d5 = C_45510667.m_26112402(d - shortestAngularDistance);
      if (HitboxAngleUtil.getShortestAngularDistance(d4, d2) > HitboxAngleUtil.getShortestAngularDistance(d5, d2)) {
         shortestAngularDistance = -shortestAngularDistance;
      }

      return shortestAngularDistance;
   }

   public static C_82690114 createPlayerBoundingBox(C_94584382 vec, boolean flag) {
      float f = flag ? 0.1F : 0.0F;
      float f2 = 1.8F;
      return createBoundingBox(vec, f, 0.6F, f2);
   }
}
