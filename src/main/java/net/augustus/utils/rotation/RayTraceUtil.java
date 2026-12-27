package net.augustus.utils.rotation;

import com.google.common.base.Predicates;
import fr.augustusfabric.added.Vec3dStatics;
import fr.augustusfabric.compat.Ctors;
import java.util.List;
import net.augustus.utils.EntityCollidablePredicate;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_11036025;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_26894433;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class RayTraceUtil implements MC {
   public static C_24654288 rayTraceEntity(float f, Rotation rotation, double d, double d2) {
      return rayTrace(f, rotation.yaw, rotation.pitch, d, 4.5, d2);
   }

   public static boolean canSeeEntity(C_42232651 entity, float f, float f2, float f3, double d) {
      C_94584382 positionEyes = mc.f_28396371.m_53162711(f);
      float collisionBorderSize = entity.m_27118460();
      double d2 = C_45510667.m_07556073(
         positionEyes.f_96140729, entity.m_41837471().f_87518512 - collisionBorderSize, entity.m_41837471().f_89130367 + collisionBorderSize
      );
      double d3 = C_45510667.m_07556073(
         positionEyes.f_95060918, entity.m_41837471().f_80314167 - collisionBorderSize, entity.m_41837471().f_98553650 + collisionBorderSize
      );
      double d4 = C_45510667.m_07556073(
         positionEyes.f_88390642, entity.m_41837471().f_85940458 - collisionBorderSize, entity.m_41837471().f_24562106 + collisionBorderSize
      );
      double d5 = d2 - mc.f_28396371.f_78826675;
      double d6 = d3 - (mc.f_28396371.f_31030949 + mc.f_28396371.m_75246573());
      double d7 = d4 - mc.f_28396371.f_97691941;
      float f4 = (float)(C_45510667.m_25598974(d7, d5) * 180.0 / Math.PI - 90.0);
      float f5 = (float)(-(C_45510667.m_25598974(d6, C_45510667.m_14578936(d5 * d5 + d7 * d7)) * 180.0 / Math.PI));
      float f6 = RotationUtil.updateAngle(f2, f4, 180.0F);
      float f7 = RotationUtil.updateAngle(f3, f5, 180.0F);
      C_24654288 hit = rayTrace(1.0F, f6, f7, d, 6.0, 0.0);
      return hit != null && hit.f_92820457 == C_25850426.f_19478796 && hit.f_38514196.m_27036738() == entity.m_27036738();
   }

   public static C_24654288 rayTraceBlock(C_32594356 pos, float f, float f2, double d) {
      C_94584382 vectorForRotation = mc.f_28396371.m_17149604(f2, f);
      C_94584382 positionEyes = mc.f_28396371.m_53162711(1.0F);
      C_94584382 vec = positionEyes.m_88858529(vectorForRotation.f_96140729 * d, vectorForRotation.f_95060918 * d, vectorForRotation.f_88390642 * d);
      C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
      C_82690114 box = new C_82690114(
            pos.m_32364273(),
            pos.m_62825721(),
            pos.m_23514936(),
            pos.m_32364273() + block.m_00876361(),
            pos.m_62825721() + block.m_34246495(),
            pos.m_23514936() + block.m_61749209()
         )
         .m_06884845(0.025, 0.025, 0.025);
      double d2 = C_45510667.m_07556073(positionEyes.f_96140729, box.f_87518512, box.f_89130367);
      double d3 = C_45510667.m_07556073(positionEyes.f_95060918, box.f_80314167, box.f_98553650);
      double d4 = C_45510667.m_07556073(positionEyes.f_88390642, box.f_85940458, box.f_24562106);
      C_24654288 hit = box.m_06512568(new C_94584382(d2, d3, d4), vec);
      if (hit != null) {
         hit.setBlockPos(pos);
      }

      return hit;
   }

   public static C_24654288 rayTraceEntity(float f, float f2, float f3, double d, double d2) {
      return rayTrace(f, f2, f3, d, 4.5, d2);
   }

   public static C_24654288 rayTraceCurrentLook(float f) {
      C_24654288 hit = null;
      C_42232651 renderViewEntity = mc.m_67314413();
      if (renderViewEntity != null && mc.f_26407825 != null) {
         double blockReachDistance = mc.f_17639899.m_36718273();
         hit = renderViewEntity.m_85711859(blockReachDistance, f);
         double d = blockReachDistance;
         C_94584382 positionEyes = renderViewEntity.m_53162711(f);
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
            d = hit.f_94083482.m_74339345(positionEyes);
         }

         C_94584382 look = renderViewEntity.m_95361306(f);
         C_94584382 vec = positionEyes.m_88858529(
            look.f_96140729 * blockReachDistance, look.f_95060918 * blockReachDistance, look.f_88390642 * blockReachDistance
         );
         C_42232651 entity = null;
         C_94584382 vec2 = null;
         float f2 = 1.0F;
         List list = mc.f_26407825
            .m_37011560(
               renderViewEntity,
               renderViewEntity.m_41837471()
                  .m_92810883(look.f_96140729 * blockReachDistance, look.f_95060918 * blockReachDistance, look.f_88390642 * blockReachDistance)
                  .m_76425512(f2, f2, f2),
               Predicates.and(C_11036025.f_92919607, new EntityCollidablePredicate(mc.f_19113424))
            );
         double d2 = d;
         Object obj = null;

         for (int i = 0; i < list.size(); i++) {
            C_42232651 entity2 = (C_42232651)list.get(i);
            float collisionBorderSize = entity2.m_27118460();
            C_82690114 box = entity2.m_41837471().m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            C_24654288 hit2 = box.m_06512568(positionEyes, vec);
            if (box.m_95858943(positionEyes)) {
               if (d2 >= 0.0) {
                  entity = entity2;
                  vec2 = hit2 == null ? positionEyes : hit2.f_94083482;
                  d2 = 0.0;
               }
            } else if (hit2 != null) {
               double distance = positionEyes.m_74339345(hit2.f_94083482);
               if (distance < d2 || d2 == 0.0) {
                  if (entity2 == renderViewEntity.f_03824457) {
                     if (d2 == 0.0) {
                        entity = entity2;
                        vec2 = hit2.f_94083482;
                     }
                  } else {
                     entity = entity2;
                     vec2 = hit2.f_94083482;
                     d2 = distance;
                  }
               }
            }
         }

         if (entity != null && flag && positionEyes.m_74339345(vec2) > 3.0) {
            entity = null;
            hit = new C_24654288(C_25850426.f_05942551, vec2, null, new C_32594356(vec2));
         }

         if (entity != null && (d2 < d || hit == null)) {
            hit = new C_24654288(entity, vec2);
            if (!(entity instanceof C_74425583) && entity instanceof C_26894433) {
            }
         }
      }

      return hit;
   }

   public static C_24654288 rayTrace(float f, float f2, float f3, double d, double d2, double d3, boolean flag) {
      return rayTraceCustom(
         f, f2, f3, d, d2, d3, flag, mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941, (C_82690114)null, (C_74425583)null
      );
   }

   public static C_24654288 rayTraceDefaultReach(float f, float f2, float f3) {
      return rayTrace(f, f2, f3, 3.0, mc.f_17639899.m_36718273(), 0.0);
   }

   public static C_24654288 rayTraceCustom(
      float f, float f2, float f3, double d, double d2, double d3, boolean flag, double d4, double d5, double d6, C_82690114 box, C_74425583 entity
   ) {
      C_24654288 hit = null;
      C_42232651 renderViewEntity = mc.m_67314413();
      if (renderViewEntity != null && mc.f_26407825 != null) {
         double d7 = Math.max(d2, d);
         if (!flag) {
            hit = renderViewEntity.rayTraceCustom(d7, f, f2, f3, d4, d5, d6);
         }

         double d8 = d7;
         double d9 = f == 1.0F ? d4 : renderViewEntity.f_59999765 + (renderViewEntity.f_78826675 - renderViewEntity.f_59999765) * f;
         double d10 = f == 1.0F
            ? d5 + renderViewEntity.m_75246573()
            : renderViewEntity.f_90348373 + (renderViewEntity.f_31030949 - renderViewEntity.f_90348373) * f + renderViewEntity.m_75246573();
         double d11 = f == 1.0F ? d6 : renderViewEntity.f_88346412 + (renderViewEntity.f_97691941 - renderViewEntity.f_88346412) * f;
         boolean flag2 = false;
         if (mc.f_17639899.m_13345205()) {
            d7 = 6.0;
            d8 = 6.0;
         } else {
            if (d7 > 3.0) {
               flag2 = true;
            }

            d7 = d7;
         }

         if (hit != null) {
            d8 = hit.f_94083482.distanceTo(d9, d10, d11);
         }

         d7 = Math.max(d7, d);
         float f4 = f2;
         float f5 = f3;
         if (f != 1.0F && f != 2.0F) {
            f5 = renderViewEntity.f_45219594 + (renderViewEntity.f_03549461 - renderViewEntity.f_45219594) * f;
            f4 = renderViewEntity.f_74900774 + (renderViewEntity.f_80130373 - renderViewEntity.f_74900774) * f;
         }

         float f6 = C_45510667.m_64246150(-f4 * (float) (Math.PI / 180.0) - (float) Math.PI);
         float f7 = C_45510667.m_61414107(-f4 * (float) (Math.PI / 180.0) - (float) Math.PI);
         float f8 = -C_45510667.m_64246150(-f5 * (float) (Math.PI / 180.0));
         float f9 = C_45510667.m_61414107(-f5 * (float) (Math.PI / 180.0));
         double d12 = f7 * f8;
         double d13 = f9;
         double d14 = f6 * f8;
         double d15 = d9 + d12 * d7;
         double d16 = d10 + d13 * d7;
         double d17 = d11 + d14 * d7;
         C_42232651 entity2 = null;
         C_94584382 vec = null;
         float f10 = 1.0F;
         List list = mc.f_26407825
            .m_37011560(
               renderViewEntity,
               renderViewEntity.m_41837471().m_92810883(d12 * d7, d13 * d7, d14 * d7).m_76425512(f10, f10, f10),
               Predicates.and(C_11036025.f_92919607, new EntityCollidablePredicate(mc.f_19113424))
            );
         if (entity != null && !list.contains(entity)) {
            list.add(entity);
         }

         double d18 = d8;

         for (int i = 0; i < list.size(); i++) {
            C_42232651 entity3 = (C_42232651)list.get(i);
            float f11 = (float)(entity3.m_27118460() + d3);
            C_82690114 box2;
            if (entity3 == entity) {
               box2 = box;
            } else {
               box2 = entity3.m_41837471().m_76425512(f11, f11, f11);
            }

            C_24654288 hit2 = box2.calculateInterceptFast(d9, d10, d11, d15, d16, d17);
            if (box2.isVecInside(d9, d10, d11)) {
               if (d18 >= 0.0) {
                  entity2 = entity3;
                  vec = hit2 == null ? new C_94584382(d9, d10, d11) : hit2.f_94083482;
                  d18 = 0.0;
               }
            } else if (hit2 != null) {
               double distance = hit2.f_94083482.distanceTo(d9, d10, d11);
               if (distance < d18 || d18 == 0.0) {
                  if (entity3 == renderViewEntity.f_03824457) {
                     if (d18 == 0.0) {
                        entity2 = entity3;
                        vec = hit2.f_94083482;
                     }
                  } else {
                     entity2 = entity3;
                     vec = hit2.f_94083482;
                     d18 = distance;
                  }
               }
            }
         }

         if (entity2 != null && flag2 && vec.distanceTo(d9, d10, d11) > d) {
            entity2 = null;
            hit = Ctors.new_HitResult(C_25850426.f_05942551, vec, null, new C_32594356(vec), true);
         }

         if (entity2 != null && (d18 < d8 || hit == null)) {
            hit = new C_24654288(entity2, vec);
         }
      }

      return hit;
   }

   public static C_24654288 rayTraceServerPositions() {
      C_24654288 hit = null;
      C_42232651 renderViewEntity = mc.m_67314413();
      if (renderViewEntity != null && mc.f_26407825 != null) {
         double blockReachDistance = mc.f_17639899.m_36718273();
         hit = renderViewEntity.m_85711859(blockReachDistance, 1.0F);
         double d = blockReachDistance;
         C_94584382 positionEyes = renderViewEntity.m_53162711(1.0F);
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
            d = hit.f_94083482.m_74339345(positionEyes);
         }

         C_94584382 look = renderViewEntity.m_95361306(1.0F);
         C_94584382 vec = positionEyes.m_88858529(
            look.f_96140729 * blockReachDistance, look.f_95060918 * blockReachDistance, look.f_88390642 * blockReachDistance
         );
         C_42232651 entity = null;
         C_94584382 vec2 = null;
         float f = 1.0F;
         List list = mc.f_26407825
            .m_37011560(
               renderViewEntity,
               renderViewEntity.m_41837471()
                  .m_92810883(look.f_96140729 * blockReachDistance, look.f_95060918 * blockReachDistance, look.f_88390642 * blockReachDistance)
                  .m_76425512(f, f, f),
               Predicates.and(C_11036025.f_92919607, new EntityCollidablePredicate(mc.f_19113424))
            );
         double d2 = d;
         Object obj = null;

         for (int i = 0; i < list.size(); i++) {
            C_42232651 entity2 = (C_42232651)list.get(i);
            float collisionBorderSize = entity2.m_27118460();
            C_82690114 box = entity2.m_41837471().m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            if (entity2 instanceof C_74425583 && ((C_74425583)entity2).interpolatedServerPos != null) {
               C_74425583 entity3 = (C_74425583)entity2;
               float f2 = entity2.f_89295741 / 2.0F;
               box = new C_82690114(
                     entity3.interpolatedServerPos.f_96140729 - f2,
                     entity3.interpolatedServerPos.f_95060918,
                     entity3.interpolatedServerPos.f_88390642 - f2,
                     entity3.interpolatedServerPos.f_96140729 + f2,
                     entity3.interpolatedServerPos.f_95060918 + entity3.f_80245663,
                     entity3.interpolatedServerPos.f_88390642 + f2
                  )
                  .m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            }

            C_24654288 hit2 = box.m_06512568(positionEyes, vec);
            if (box.m_95858943(positionEyes)) {
               if (d2 >= 0.0) {
                  entity = entity2;
                  vec2 = hit2 == null ? positionEyes : hit2.f_94083482;
                  d2 = 0.0;
               }
            } else if (hit2 != null) {
               double distance = positionEyes.m_74339345(hit2.f_94083482);
               if (distance < d2 || d2 == 0.0) {
                  if (entity2 == renderViewEntity.f_03824457) {
                     if (d2 == 0.0) {
                        entity = entity2;
                        vec2 = hit2.f_94083482;
                     }
                  } else {
                     entity = entity2;
                     vec2 = hit2.f_94083482;
                     d2 = distance;
                  }
               }
            }
         }

         if (entity != null && flag && positionEyes.m_74339345(vec2) > 3.0) {
            entity = null;
            hit = new C_24654288(C_25850426.f_05942551, vec2, null, new C_32594356(vec2));
         }

         if (entity != null && (d2 < d || hit == null)) {
            hit = new C_24654288(entity, vec2);
            if (!(entity instanceof C_74425583) && entity instanceof C_26894433) {
            }
         }
      }

      return hit;
   }

   public static C_24654288 rayTrace(float f, Rotation rotation, double d, double d2, double d3) {
      return rayTrace(f, rotation.yaw, rotation.pitch, d, d2, d3);
   }

   public static C_24654288 rayTrace(float f, float f2, float f3, double d, double d2, double d3) {
      return rayTrace(f, f2, f3, d, d2, d3, false);
   }

   public static C_24654288 rayTraceSingleBox(float f, float f2, double d, double d2, double d3, double d4, C_82690114 box, C_74425583 entity) {
      C_24654288 hit = null;
      C_42232651 renderViewEntity = mc.m_67314413();
      if (renderViewEntity != null && mc.f_26407825 != null) {
         double d5 = 6.0;
         d5 = Math.max(d5, d);
         double d6 = d5;
         double d7 = d3 + renderViewEntity.m_75246573();
         boolean flag = false;
         if (mc.f_17639899.m_13345205()) {
            d5 = 6.0;
            d6 = 6.0;
         } else if (d5 > 3.0) {
            flag = true;
         }

         d5 = Math.max(d5, d);
         float f3 = C_45510667.m_64246150(-f * (float) (Math.PI / 180.0) - (float) Math.PI);
         float f4 = C_45510667.m_61414107(-f * (float) (Math.PI / 180.0) - (float) Math.PI);
         float f5 = -C_45510667.m_64246150(-f2 * (float) (Math.PI / 180.0));
         float f6 = C_45510667.m_61414107(-f2 * (float) (Math.PI / 180.0));
         double d8 = f4 * f5;
         double d9 = f6;
         double d10 = f3 * f5;
         double d11 = d2 + d8 * d5;
         double d12 = d7 + d9 * d5;
         double d13 = d4 + d10 * d5;
         C_74425583 entity2 = null;
         C_94584382 vec = null;
         C_24654288 hit2 = box.calculateInterceptFast(d2, d7, d4, d11, d12, d13);
         if (box.isVecInside(d2, d7, d4)) {
            if (d6 >= 0.0) {
               entity2 = entity;
               vec = hit2 == null ? new C_94584382(d2, d7, d4) : hit2.f_94083482;
               double d14 = 0.0;
            }
         } else if (hit2 != null && (hit2.f_94083482.distanceTo(d2, d7, d4) < d6 || d6 == 0.0)) {
            if (entity == renderViewEntity.f_03824457) {
               if (d6 == 0.0) {
                  entity2 = entity;
                  vec = hit2.f_94083482;
               }
            } else {
               entity2 = entity;
               vec = hit2.f_94083482;
            }
         }

         if (entity2 != null && flag && vec.distanceTo(d2, d7, d4) > d) {
            entity2 = null;
            hit = Ctors.new_HitResult(C_25850426.f_05942551, vec, null, new C_32594356(vec), true);
         }

         if (entity2 != null) {
            hit = new C_24654288(entity2, vec);
         }
      }

      return hit == null ? new C_24654288(C_25850426.f_05942551, Vec3dStatics.ZERO, C_28786548.f_85894169, null) : hit;
   }
}
