package baritone.api.utils;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32290952;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

public final class VecUtils {
   public static C_94584382 calculateBlockCenter(C_64041439 world, C_32594356 pos) {
      C_15815210 blockState = world.m_77852500(pos);
      C_82690114 selectedBoundingBox = blockState.m_41958956().m_25332652(world, pos);
      double d = (selectedBoundingBox.f_87518512 + selectedBoundingBox.f_89130367) / 2.0;
      double d2 = (selectedBoundingBox.f_80314167 + selectedBoundingBox.f_98553650) / 2.0;
      double d3 = (selectedBoundingBox.f_85940458 + selectedBoundingBox.f_24562106) / 2.0;
      if (blockState.m_41958956() instanceof C_32290952) {
         d2 = selectedBoundingBox.f_80314167;
      }

      return new C_94584382(d, d2, d3);
   }

   private VecUtils() {
   }

   public static double entityFlatDistanceToCenter(C_42232651 entity, C_32594356 pos) {
      return distanceToCenter(pos, entity.f_78826675, pos.m_62825721() + 0.5, entity.f_97691941);
   }

   public static double distanceToCenter(C_32594356 pos, double d, double d2, double d3) {
      double d4 = pos.m_32364273() + 0.5 - d;
      double d5 = pos.m_62825721() + 0.5 - d2;
      double d6 = pos.m_23514936() + 0.5 - d3;
      return Math.sqrt(d4 * d4 + d5 * d5 + d6 * d6);
   }

   public static C_94584382 getBlockPosCenter(C_32594356 pos) {
      return new C_94584382(pos.m_32364273() + 0.5, pos.m_62825721() + 0.5, pos.m_23514936() + 0.5);
   }

   public static double entityDistanceToCenter(C_42232651 entity, C_32594356 pos) {
      return distanceToCenter(pos, entity.f_78826675, entity.f_31030949, entity.f_97691941);
   }
}
