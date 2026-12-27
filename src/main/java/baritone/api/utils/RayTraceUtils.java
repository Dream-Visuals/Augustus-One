package baritone.api.utils;

import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_94584382;

public final class RayTraceUtils {
   public static C_24654288 rayTraceTowards(C_42232651 entity, Rotation rotation, double d) {
      return rayTraceTowards(entity, rotation, d, false);
   }

   public static C_24654288 rayTraceTowards(C_42232651 entity, Rotation rotation, double d, boolean flag) {
      C_94584382 vec;
      if (flag) {
         vec = inferSneakingEyePosition(entity);
      } else {
         vec = entity.m_53162711(1.0F);
      }

      C_94584382 vec2 = RotationUtils.calcLookDirectionFromRotation(rotation);
      C_94584382 vec3 = vec.m_88858529(vec2.f_96140729 * d, vec2.f_95060918 * d, vec2.f_88390642 * d);
      return entity.f_94306729
         .rayTraceBlocks(vec.f_96140729, vec.f_95060918, vec.f_88390642, vec3.f_96140729, vec3.f_95060918, vec3.f_88390642, false, false, true);
   }

   private RayTraceUtils() {
   }

   public static C_94584382 inferSneakingEyePosition(C_42232651 entity) {
      return new C_94584382(entity.f_78826675, entity.f_31030949 + IPlayerContext.eyeHeight(true), entity.f_97691941);
   }
}
