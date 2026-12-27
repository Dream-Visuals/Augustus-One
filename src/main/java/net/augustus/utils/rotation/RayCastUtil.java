package net.augustus.utils.rotation;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.List;
import net.augustus.utils.EntityCollidablePredicate;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.simulation.TrajectoryPredictionUtil;
import net.minecraft.unmapped.C_11036025;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_26894433;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class RayCastUtil implements MC {
   public static C_24654288 rayCastFromPosition(float f, C_94584382 vec, float f2, float f3) {
      C_24654288 hit = null;
      C_42232651 renderViewEntity = mc.m_67314413();
      if (renderViewEntity != null && mc.f_26407825 != null) {
         mc.f_30642501 = (C_42232651)null;
         double blockReachDistance = mc.f_17639899.m_36718273();
         hit = renderViewEntity.rayTraceCustom(blockReachDistance, f, f2, f3, vec.f_96140729, vec.f_95060918, vec.f_88390642);
         double d = blockReachDistance;
         C_94584382 vec2 = vec.m_88858529(0.0, renderViewEntity.m_75246573(), 0.0);
         boolean flag = false;
         if (mc.f_17639899.m_13345205()) {
            blockReachDistance = 6.0;
            d = 6.0;
         } else {
            if (blockReachDistance > 3.0) {
               flag = true;
            }

            blockReachDistance = blockReachDistance;
         }

         if (hit != null) {
            d = hit.f_94083482.m_74339345(vec2);
         }

         C_94584382 lookCustom2 = renderViewEntity.getLookCustom2(f, f2, f3);
         C_94584382 vec3 = vec2.m_88858529(
            lookCustom2.f_96140729 * blockReachDistance, lookCustom2.f_95060918 * blockReachDistance, lookCustom2.f_88390642 * blockReachDistance
         );
         C_42232651 entity = null;
         C_94584382 vec4 = null;
         float f4 = 1.0F;
         List list = mc.f_26407825
            .m_37011560(
               renderViewEntity,
               renderViewEntity.m_41837471()
                  .m_92810883(
                     lookCustom2.f_96140729 * blockReachDistance, lookCustom2.f_95060918 * blockReachDistance, lookCustom2.f_88390642 * blockReachDistance
                  )
                  .m_76425512(f4, f4, f4),
               Predicates.and(C_11036025.f_92919607, new EntityCollidablePredicate(mc.f_19113424))
            );
         double d2 = d;

         for (Object obj2 : list) {
            C_42232651 entity2 = (C_42232651)obj2;
            float collisionBorderSize = entity2.m_27118460();
            C_82690114 box = entity2.m_41837471().m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            C_24654288 hit2 = box.m_06512568(vec2, vec3);
            if (box.m_95858943(vec2)) {
               if (d2 >= 0.0) {
                  entity = entity2;
                  vec4 = hit2 == null ? vec2 : hit2.f_94083482;
                  d2 = 0.0;
               }
            } else if (hit2 != null) {
               double distance = vec2.m_74339345(hit2.f_94083482);
               if (distance < d2 || d2 == 0.0) {
                  if (entity2 == renderViewEntity.f_03824457) {
                     if (d2 == 0.0) {
                        entity = entity2;
                        vec4 = hit2.f_94083482;
                     }
                  } else {
                     entity = entity2;
                     vec4 = hit2.f_94083482;
                     d2 = distance;
                  }
               }
            }
         }

         if (entity != null && flag && vec2.m_74339345(vec4) > 3.0) {
            entity = null;
            hit = new C_24654288(C_25850426.f_05942551, vec4, null, new C_32594356(vec4));
         }

         if (entity != null && (d2 < d || hit == null)) {
            hit = new C_24654288(entity, vec4);
            if (!(entity instanceof C_74425583) && entity instanceof C_26894433) {
            }
         }
      }

      return hit;
   }

   public static C_24654288 rayCast(float f, float f2, float f3) {
      return rayCastFromPosition(f, new C_94584382(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941), f2, f3);
   }

   public static C_24654288 rayCastPredicted(int n, Rotation rotation, double d) {
      C_24654288 hit = null;
      C_42232651 renderViewEntity = mc.m_67314413();
      if (renderViewEntity != null && mc.f_26407825 != null) {
         mc.f_30642501 = (C_42232651)null;
         double blockReachDistance = mc.f_17639899.m_36718273();
         blockReachDistance = Math.max(blockReachDistance, d);
         hit = renderViewEntity.rayTraceCustom(blockReachDistance, n + 1.0F, rotation.yaw, rotation.pitch);
         double d2 = blockReachDistance;
         double[] doubles = PlayerUtil.predictPlayerPosition(n - 1, mc.f_28396371);
         C_94584382 vec = new C_94584382(doubles[0], doubles[1] + mc.f_28396371.m_75246573(), doubles[2]);
         boolean flag = false;
         if (mc.f_17639899.m_13345205()) {
            blockReachDistance = 6.0;
            d2 = 6.0;
         } else {
            if (blockReachDistance > 3.0) {
               flag = true;
            }

            blockReachDistance = blockReachDistance;
         }

         if (hit != null) {
            d2 = hit.f_94083482.m_74339345(vec);
         }

         blockReachDistance = Math.max(blockReachDistance, d);
         d2 = Math.max(d2, d);
         C_94584382 lookCustom2 = renderViewEntity.getLookCustom2(1.0F, rotation.yaw, rotation.pitch);
         C_94584382 vec2 = vec.m_88858529(
            lookCustom2.f_96140729 * blockReachDistance, lookCustom2.f_95060918 * blockReachDistance, lookCustom2.f_88390642 * blockReachDistance
         );
         C_42232651 entity = null;
         C_94584382 vec3 = null;
         float f = 1.0F;
         float f2 = renderViewEntity.f_89295741 / 2.0F;
         C_82690114 box = new C_82690114(
            doubles[0] - f2, doubles[1], doubles[2] - f2, doubles[0] + f2, doubles[1] + renderViewEntity.f_80245663, doubles[2] + f2
         );
         List list = mc.f_26407825
            .m_37011560(
               renderViewEntity,
               box.m_92810883(
                     lookCustom2.f_96140729 * blockReachDistance, lookCustom2.f_95060918 * blockReachDistance, lookCustom2.f_88390642 * blockReachDistance
                  )
                  .m_76425512(f, f, f),
               Predicates.and(new Predicate[]{C_11036025.f_92919607})
            );
         double d3 = d2;
         Object obj2 = null;

         for (int i = 0; i < list.size(); i++) {
            C_42232651 entity2 = (C_42232651)list.get(i);
            float collisionBorderSize = entity2.m_27118460();
            float f3 = entity2.f_89295741 / 2.0F;
            C_82690114 entityBoundingBox = renderViewEntity.m_41837471();
            if (entity2 instanceof C_74425583) {
               C_74425583 entity3 = (C_74425583)entity2;
               int n2 = mc.f_28396371.f_41909716 + n;
               int ticksExisted = mc.f_28396371.f_41909716;
               C_94584382 clampedPosition = TrajectoryPredictionUtil.getClampedPosition(
                  TrajectoryPredictionUtil.predictTargetPositions(mc.f_28396371, entity3, ticksExisted, n2, true), 999999
               );
               entityBoundingBox = new C_82690114(
                  clampedPosition.f_96140729 - f3,
                  clampedPosition.f_95060918,
                  clampedPosition.f_88390642 - f3,
                  clampedPosition.f_96140729 + f3,
                  clampedPosition.f_95060918 + renderViewEntity.f_80245663,
                  clampedPosition.f_88390642 + f3
               );
            }

            C_82690114 box2 = entityBoundingBox.m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            C_24654288 hit2 = box2.m_06512568(vec, vec2);
            if (box2.m_95858943(vec)) {
               if (d3 >= 0.0) {
                  entity = entity2;
                  vec3 = hit2 == null ? vec : hit2.f_94083482;
                  d3 = 0.0;
               }
            } else if (hit2 != null) {
               double distance = vec.m_74339345(hit2.f_94083482);
               if (distance < d3 || d3 == 0.0) {
                  if (entity2 == renderViewEntity.f_03824457) {
                     if (d3 == 0.0) {
                        entity = entity2;
                        vec3 = hit2.f_94083482;
                     }
                  } else {
                     entity = entity2;
                     vec3 = hit2.f_94083482;
                     d3 = distance;
                  }
               }
            }
         }

         if (entity != null && flag && vec.m_74339345(vec3) > d) {
            entity = null;
            hit = new C_24654288(C_25850426.f_05942551, vec3, null, new C_32594356(vec3));
         }

         if (entity != null && (d3 < d2 || hit == null)) {
            hit = new C_24654288(entity, vec3);
            if (!(entity instanceof C_74425583) && entity instanceof C_26894433) {
            }
         }
      }

      return hit;
   }

   public static C_24654288 rayCastFromPosition(float f, C_94584382 vec, Rotation rotation) {
      return rayCastFromPosition(f, vec, rotation.yaw, rotation.pitch);
   }

   public static C_24654288 rayCast(float f, Rotation rotation) {
      return rayCastFromPosition(f, new C_94584382(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941), rotation.yaw, rotation.pitch);
   }
}
