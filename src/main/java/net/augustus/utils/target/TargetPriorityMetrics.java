package net.augustus.utils.target;

import net.augustus.Augustus;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;

public class TargetPriorityMetrics implements MC {
   public static double ultimateTargetScore(C_42232651 entity, Rotation rotation, C_42232651 entity2, double d, boolean flag) {
      if (entity instanceof C_74425583) {
         float pitch = rotation.pitch;
         float yaw = rotation.yaw;
         if (RayTraceUtil.canSeeEntity(entity, 1.0F, yaw, pitch, d)) {
            double distanceToEntity = mc.f_28396371.m_22973163(entity);
            return ((C_74425583)entity).f_51635995 * 6 + distanceToEntity;
         }
      }

      return entity instanceof C_74425583 && flag && entity2 != null && entity.m_27036738() == entity2.m_27036738() ? 1000.0 : 1000000.0;
   }

   public static double singleTargetScore(C_42232651 entity, C_42232651 entity2) {
      if (!(entity instanceof C_74425583)) {
         return 1000000.0;
      } else {
         return entity2 != null && entity.m_27036738() == entity2.m_27036738()
            ? -1.0
            : Math.abs(
               RotationUtil.getAngleDiffToPos(
                  entity.f_78826675,
                  entity.f_31030949,
                  entity.f_97691941,
                  Augustus.getInstance().getYawPitchHelper().realYaw,
                  Augustus.getInstance().getYawPitchHelper().realPitch
               )[0]
            );
      }
   }

   public static double healthScore(C_42232651 entity) {
      return entity instanceof C_74425583 ? ((C_74425583)entity).getCurrentHealth() : 1000000.0;
   }

   public static double distanceScore(C_42232651 entity) {
      return mc.f_28396371.m_22973163(entity);
   }

   public static double shortAimSwitchScore(C_42232651 entity, Rotation rotation, double d) {
      if (entity instanceof C_74425583) {
         float pitch = rotation.pitch;
         float[] floats = RotationUtil.getAngleDiffToEntityNearestPoint(entity, rotation.yaw, pitch);
         float pitch2 = rotation.pitch;
         float yaw2 = rotation.yaw;
         return RayTraceUtil.canSeeEntity(entity, 1.0F, yaw2, pitch2, d)
            ? ((C_74425583)entity).f_51635995 * 1000 + Math.sqrt(floats[0] * floats[0] + floats[1] * floats[1])
            : 11000.0 + Math.sqrt(floats[0] * floats[0] + floats[1] * floats[1]);
      } else {
         return 100000.0;
      }
   }

   public static double shortAimScore(C_42232651 entity, Rotation rotation, double d) {
      if (entity instanceof C_74425583) {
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

   public static double fovScore(C_42232651 entity) {
      return entity instanceof C_74425583
         ? Math.abs(
            RotationUtil.getAngleDiffToPos(
               entity.f_78826675,
               entity.f_31030949,
               entity.f_97691941,
               Augustus.getInstance().getYawPitchHelper().realYaw,
               Augustus.getInstance().getYawPitchHelper().realPitch
            )[0]
         )
         : 1000000.0;
   }
}
