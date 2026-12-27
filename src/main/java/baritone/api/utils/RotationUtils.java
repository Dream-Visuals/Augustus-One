package baritone.api.utils;

import baritone.api.BaritoneAPI;
import java.util.Optional;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_32290952;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;

public final class RotationUtils {
   public static final double DEG_TO_RAD = Math.PI / 180.0;
   public static final float DEG_TO_RAD_F = (float) (Math.PI / 180.0);
   public static final double RAD_TO_DEG = 180.0 / Math.PI;
   public static final float RAD_TO_DEG_F = (float) (180.0 / Math.PI);
   private static final C_94584382[] BLOCK_SIDE_MULTIPLIERS = new C_94584382[]{
      new C_94584382(0.5, 0.0, 0.5),
      new C_94584382(0.5, 1.0, 0.5),
      new C_94584382(0.5, 0.5, 0.0),
      new C_94584382(0.5, 0.5, 1.0),
      new C_94584382(0.0, 0.5, 0.5),
      new C_94584382(1.0, 0.5, 0.5)
   };

   private static Rotation calcRotationFromVec3d(C_94584382 vec, C_94584382 vec2) {
      double[] doubles = new double[]{vec.f_96140729 - vec2.f_96140729, vec.f_95060918 - vec2.f_95060918, vec.f_88390642 - vec2.f_88390642};
      double d = C_45510667.m_25598974(doubles[0], -doubles[2]);
      double d2 = Math.sqrt(doubles[0] * doubles[0] + doubles[2] * doubles[2]);
      double d3 = C_45510667.m_25598974(doubles[1], d2);
      return new Rotation((float)(d * (180.0 / Math.PI)), (float)(d3 * (180.0 / Math.PI)));
   }

   public static Rotation wrapAnglesToRelative(Rotation rotation, Rotation rotation2) {
      return rotation.yawIsReallyClose(rotation2)
         ? new Rotation(rotation.getYaw(), rotation2.getPitch())
         : rotation2.subtract(rotation).normalize().add(rotation);
   }

   @Deprecated
   public static Optional reachable(C_57778754 player, C_32594356 pos, double d) {
      return reachable(player, pos, d, false);
   }

   @Deprecated
   public static Optional reachableCenter2(C_42232651 entity, C_32594356 pos, double d, boolean flag) {
      return reachableOffset(entity, pos, VecUtils.calculateBlockCenter(entity.f_94306729, pos), d, flag);
   }

   private RotationUtils() {
   }

   @Deprecated
   public static Optional reachable(C_57778754 player, C_32594356 pos, double d, boolean flag) {
      return reachable2(BaritoneAPI.getProvider().getBaritoneForPlayer(player).getPlayerContext(), pos, d, flag);
   }

   public static C_94584382 calcLookDirectionFromRotation(Rotation rotation) {
      float f = C_45510667.m_64246150(-rotation.getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f2 = C_45510667.m_61414107(-rotation.getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f3 = -C_45510667.m_64246150(-rotation.getPitch() * (float) (Math.PI / 180.0));
      float f4 = C_45510667.m_61414107(-rotation.getPitch() * (float) (Math.PI / 180.0));
      return new C_94584382(f2 * f3, f4, f * f3);
   }

   public static Optional reachable3(IPlayerContext playerContext, C_32594356 pos, double d) {
      return reachable2(playerContext, pos, d, false);
   }

   @Deprecated
   public static Optional reachableOffset(C_42232651 entity, C_32594356 pos, C_94584382 vec, double d, boolean flag) {
      Rotation rotation = calcRotationFromVec3d(
         flag ? RayTraceUtils.inferSneakingEyePosition(entity) : entity.m_53162711(1.0F), vec, new Rotation(entity.f_80130373, entity.f_03549461)
      );
      C_24654288 hit = RayTraceUtils.rayTraceTowards(entity, rotation, d, flag);
      if (hit != null && hit.f_92820457 == C_25850426.f_13890456) {
         if (hit.m_76126067().equals(pos)) {
            return Optional.of(rotation);
         }

         if (entity.f_94306729.m_77852500(pos).m_41958956() instanceof C_32290952 && hit.m_76126067().equals(pos.m_23145905())) {
            return Optional.of(rotation);
         }
      }

      return Optional.empty();
   }

   @Deprecated
   public static C_94584382 calcVec3dFromRotationOld(Rotation rotation) {
      return calcLookDirectionFromRotation(rotation);
   }

   public static Optional reachableCenter(IPlayerContext playerContext, C_32594356 pos, double d, boolean flag) {
      return reachableOffset2(playerContext, pos, VecUtils.calculateBlockCenter(playerContext.world(), pos), d, flag);
   }

   public static Optional reachable2(IPlayerContext playerContext, C_32594356 pos, double d, boolean flag) {
      Optional optional = reachableCenter(playerContext, pos, d, flag);
      if (optional.isPresent()) {
         return optional;
      } else {
         C_82690114 selectedBoundingBox = playerContext.world().m_77852500(pos).m_41958956().m_25332652(playerContext.world(), pos);

         for (C_94584382 vec : BLOCK_SIDE_MULTIPLIERS) {
            double d2 = (selectedBoundingBox.f_87518512 - pos.m_32364273()) * vec.f_96140729
               + (selectedBoundingBox.f_89130367 - pos.m_32364273()) * (1.0 - vec.f_96140729);
            double d3 = (selectedBoundingBox.f_80314167 - pos.m_62825721()) * vec.f_95060918
               + (selectedBoundingBox.f_98553650 - pos.m_62825721()) * (1.0 - vec.f_95060918);
            double d4 = (selectedBoundingBox.f_85940458 - pos.m_23514936()) * vec.f_88390642
               + (selectedBoundingBox.f_24562106 - pos.m_23514936()) * (1.0 - vec.f_88390642);
            optional = reachableOffset2(playerContext, pos, new C_94584382(pos).m_88858529(d2, d3, d4), d, flag);
            if (optional.isPresent()) {
               return optional;
            }
         }

         return Optional.empty();
      }
   }

   public static Optional reachable2(IPlayerContext playerContext, C_32594356 pos, boolean flag) {
      return reachable2(playerContext, pos, playerContext.playerController().getBlockReachDistance(), flag);
   }

   public static Rotation calcRotationFromCoords(C_32594356 pos, C_32594356 pos2) {
      return calcRotationFromVec3d(new C_94584382(pos), new C_94584382(pos2));
   }

   public static Optional reachable(IPlayerContext playerContext, C_32594356 pos) {
      return reachable2(playerContext, pos, false);
   }

   public static Optional reachableOffset2(IPlayerContext playerContext, C_32594356 pos, C_94584382 vec, double d, boolean flag) {
      Rotation rotation = calcRotationFromVec3d(
         flag ? RayTraceUtils.inferSneakingEyePosition(playerContext.player()) : playerContext.player().m_53162711(1.0F), vec, playerContext.playerRotations()
      );
      Rotation rotation2 = BaritoneAPI.getProvider().getBaritoneForPlayer(playerContext.player()).getLookBehavior().getAimProcessor().peekRotation(rotation);
      C_24654288 hit = RayTraceUtils.rayTraceTowards(playerContext.player(), rotation2, d, flag);
      if (hit != null && hit.f_92820457 == C_25850426.f_13890456) {
         if (hit.m_76126067().equals(pos)) {
            return Optional.of(rotation);
         }

         if (playerContext.world().m_77852500(pos).m_41958956() instanceof C_32290952 && hit.m_76126067().equals(pos.m_23145905())) {
            return Optional.of(rotation);
         }
      }

      return Optional.empty();
   }

   public static Rotation calcRotationFromVec3d(C_94584382 vec, C_94584382 vec2, Rotation rotation) {
      return wrapAnglesToRelative(rotation, calcRotationFromVec3d(vec, vec2));
   }
}
