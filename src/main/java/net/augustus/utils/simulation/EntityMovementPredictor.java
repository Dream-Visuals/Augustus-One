package net.augustus.utils.simulation;

import java.util.ArrayList;
import java.util.List;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.interfaces.MC;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_19120995;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_35870192;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_89914243;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_97987537;

public class EntityMovementPredictor implements MC {
   public static ArrayList predictTrajectoryFromSnapshot(
      C_74425583 entity, EntityMotionSnapshot entityMotionSnapshot, int n, double d, double d2, double d3, boolean flag
   ) {
      if (hasInvalidPositionHistory(entity)) {
         ArrayList list = new ArrayList();
         list.add(new C_94584382(entity.f_78826675, entity.f_31030949, entity.f_97691941));
         return list;
      } else {
         int[] ints = estimateStrafeForwardFromSnapshot(entity, entityMotionSnapshot);
         return simulateTrajectoryFromSnapshot(entity, entityMotionSnapshot, ints[0], ints[1], n, false, d, d2, d3, flag);
      }
   }

   private static double[] simulateStateFromServerPos(C_74425583 entity, int n, int n2, int n3) {
      double realPosX = entity.realPosX;
      double realPosY = entity.realPosY;
      double realPosZ = entity.realPosZ;
      double d = C_45510667.m_07556073((entity.realPosX - entity.predictedPosX) / 2.0, -10.0, 10.0);
      double d2 = C_45510667.m_07556073((entity.realPosY - entity.predictedPosY) / 2.0, -10.0, 10.0);
      double d3 = C_45510667.m_07556073((entity.realPosZ - entity.predictedPosZ) / 2.0, -10.0, 10.0);
      double prevPosX = entity.f_59999765;
      double prevPosY = entity.f_90348373;
      double prevPosZ = entity.f_88346412;
      boolean onGround = entity.f_47825615;
      float f = n2;
      float f2 = n;
      float f3 = entity.f_89295741 / 2.0F;
      C_82690114 box = new C_82690114(realPosX - f3, realPosY, realPosZ - f3, realPosX + f3, realPosY + entity.f_80245663, realPosZ + f3);
      C_82690114 box2 = new C_82690114(box.f_87518512, box.f_80314167, box.f_85940458, box.f_89130367, box.f_98553650, box.f_24562106);
      boolean isCollidedHorizontally = entity.f_76585361;
      boolean isCollidedVertically = entity.f_09676126;
      float f4 = 0.91F;
      if (onGround) {
         f4 = entity.f_94306729.getBlockState(realPosX, realPosY - 1.0, realPosZ).m_41958956().f_87235200 * 0.91F;
      }

      if (entity.f_94306729.f_50876584
         && (
            !entity.f_94306729.m_09893682(new C_32594356((int)realPosX, 0, (int)realPosZ))
               || !entity.f_94306729.m_41814513(new C_32594356((int)realPosX, 0, (int)realPosZ)).m_78175674()
         )) {
         if (realPosY > 0.0) {
            d2 = -0.1;
         } else {
            d2 = 0.0;
         }
      } else {
         d2 -= 0.08;
      }

      d2 *= 0.98F;
      d *= f4;
      d3 *= f4;

      for (int i = 0; i < n3; i++) {
         f = n2;
         f2 = n;
         if (entity instanceof C_40996800 && ((C_40996800)entity).m_14571956() && !entity.m_38054694()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d) < motionZeroThreshold) {
            d = 0.0;
         }

         if (Math.abs(d2) < motionZeroThreshold) {
            d2 = 0.0;
         }

         if (Math.abs(d3) < motionZeroThreshold) {
            d3 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f5 = 0.91F;
         if (onGround) {
            f5 = entity.f_94306729
                  .m_77852500(new C_32594356(C_45510667.m_80489169(realPosX), C_45510667.m_80489169(realPosY) - 1, C_45510667.m_80489169(realPosZ)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         float f6 = 0.16277136F / (f5 * f5 * f5);
         float f7;
         if (onGround) {
            f7 = (float)(mc.f_28396371.getBaseMoveSpeed() * f6);
         } else {
            f7 = entity.f_12506421;
         }

         float f8 = f * f + f2 * f2;
         if (f8 >= 1.0E-4F) {
            f8 = C_45510667.m_51290972(f8);
            if (f8 < 1.0F) {
               f8 = 1.0F;
            }

            f8 = f7 / f8;
            f *= f8;
            f2 *= f8;
            float f9 = C_45510667.m_61414107(entity.f_50412996 * (float) Math.PI / 180.0F);
            float f10 = C_45510667.m_64246150(entity.f_50412996 * (float) Math.PI / 180.0F);
            d += f * f10 - f2 * f9;
            d3 += f2 * f10 + f * f9;
         }

         f5 = 0.91F;
         if (onGround) {
            f5 = mc.f_26407825
                  .m_77852500(new C_32594356(C_45510667.m_80489169(realPosX), C_45510667.m_80489169(realPosY) - 1, C_45510667.m_80489169(realPosZ)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         double d4 = d;
         double d5 = d2;
         double d6 = d3;
         double d7 = d;
         double d8 = d3;
         boolean isSneaking = entity.m_40164672();
         if (entity.f_47825615 && isSneaking) {
            double d9;
            for (d9 = 0.05; d4 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d4, -1.0, 0.0)).isEmpty(); d7 = d4) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }
            }

            for (; d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d4, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }
         }

         List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_92810883(d4, d2, d6));
         C_82690114 box3 = box2;

         for (C_82690114 box4 : list) {
            d5 = box4.m_08070438(box2, d5);
         }

         box2 = box2.m_64578311(0.0, d5, 0.0);
         boolean flag2 = onGround || d2 != d5 && d2 < 0.0;

         for (C_82690114 box5 : list) {
            d4 = box5.m_02398608(box2, d4);
         }

         box2 = box2.m_64578311(d4, 0.0, 0.0);

         for (C_82690114 box6 : list) {
            d6 = box6.m_03668526(box2, d6);
         }

         box2 = box2.m_64578311(0.0, 0.0, d6);
         if (entity.f_02077150 > 0.0F && flag2 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            C_82690114 box7 = box2;
            d5 = entity.f_02077150;
            List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box3.m_92810883(d7, d5, d8));
            C_82690114 box8 = box3.m_92810883(d7, 0.0, d8);
            double d13 = d5;

            for (C_82690114 box9 : list2) {
               d13 = box9.m_08070438(box8, d13);
            }

            C_82690114 box10 = box3.m_64578311(0.0, d13, 0.0);
            double d14 = d7;

            for (C_82690114 box11 : list2) {
               d14 = box11.m_02398608(box10, d14);
            }

            box10 = box10.m_64578311(d14, 0.0, 0.0);
            double d15 = d8;

            for (C_82690114 box12 : list2) {
               d15 = box12.m_03668526(box10, d15);
            }

            box10 = box10.m_64578311(0.0, 0.0, d15);
            C_82690114 box13 = box3;
            double d16 = d5;

            for (C_82690114 box14 : list2) {
               d16 = box14.m_08070438(box13, d16);
            }

            box13 = box13.m_64578311(0.0, d16, 0.0);
            double d17 = d7;

            for (C_82690114 box15 : list2) {
               d17 = box15.m_02398608(box13, d17);
            }

            box13 = box13.m_64578311(d17, 0.0, 0.0);
            double d18 = d8;

            for (C_82690114 box16 : list2) {
               d18 = box16.m_03668526(box13, d18);
            }

            box13 = box13.m_64578311(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box2 = box10;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box2 = box13;
            }

            for (C_82690114 box17 : list2) {
               d5 = box17.m_08070438(box2, d5);
            }

            box2 = box2.m_64578311(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box2 = box7;
            }
         }

         realPosX = (box2.f_87518512 + box2.f_89130367) / 2.0;
         realPosY = box2.f_80314167;
         realPosZ = (box2.f_85940458 + box2.f_24562106) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = d2 != d5;
         onGround = isCollidedVertically && d2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag = false;
         }

         int n4 = C_45510667.m_80489169(realPosX);
         int n5 = C_45510667.m_80489169(realPosY - 0.2F);
         int n6 = C_45510667.m_80489169(realPosZ);
         C_32594356 pos = new C_32594356(n4, n5, n6);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d7 != d4) {
            d = 0.0;
         }

         if (d8 != d6) {
            d3 = 0.0;
         }

         if (d2 != d5) {
            if (block instanceof C_35870192) {
               if (entity.m_40164672()) {
                  d2 = 0.0;
               } else if (d2 < 0.0) {
                  d2 = -d2;
               }
            } else {
               d2 = 0.0;
            }
         }

         if (entity.f_94306729.f_50876584
            && (
               !entity.f_94306729.m_09893682(new C_32594356((int)realPosX, 0, (int)realPosZ))
                  || !entity.f_94306729.m_41814513(new C_32594356((int)realPosX, 0, (int)realPosZ)).m_78175674()
            )) {
            if (realPosY > 0.0) {
               d2 = -0.1;
            } else {
               d2 = 0.0;
            }
         } else {
            d2 -= 0.08;
         }

         d2 *= 0.98F;
         d *= f5;
         d3 *= f5;
      }

      return new double[]{realPosX, realPosY, realPosZ, prevPosX, prevPosY, prevPosZ, d, d2, d3, onGround ? 1.0 : 0.0, isCollidedHorizontally ? 1.0 : 0.0};
   }

   public static C_94584382 predictConstantHorizontalPosition(C_74425583 entity, int n) {
      if (hasInvalidPositionHistory(entity)) {
         return new C_94584382(entity.f_78826675, entity.f_31030949, entity.f_97691941);
      } else {
         int[] ints = estimateStrafeForwardFromHistory(entity);
         return simulateConstantHorizontalFromHistory(entity, ints[0], ints[1], n, false);
      }
   }

   public static int[] estimateStrafeForwardFromHistory(C_74425583 entity) {
      if (hasInvalidPositionHistory(entity)) {
         return new int[]{0, 0};
      } else {
         double d = 1000.0;
         int[] ints = new int[2];

         for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
               double d2 = simulateFromHistory(entity, i, j, 1, true).squareDistanceTo(entity.f_78826675, entity.f_31030949, entity.f_97691941);
               if (d > d2) {
                  d = d2;
                  ints = new int[]{i, j};
               }

               if (d2 < 0.01 && i == 0 && j == 0) {
                  ints = new int[2];
                  d = 0.0;
               }
            }
         }

         return ints;
      }
   }

   public static double[] predictFullState(C_74425583 entity, int n) {
      if (hasInvalidPositionHistory(entity)) {
         return new double[]{
            entity.f_78826675,
            entity.f_31030949,
            entity.f_97691941,
            entity.f_59999765,
            entity.f_90348373,
            entity.f_88346412,
            entity.f_24826402,
            entity.f_35148123,
            entity.f_21201587,
            entity.f_47825615 ? 1.0 : 0.0,
            entity.f_76585361 ? 1.0 : 0.0
         };
      } else {
         int[] ints = estimateStrafeForwardFromServerPos(entity);
         return simulateStateFromServerPos(entity, ints[0], ints[1], n);
      }
   }

   public static ArrayList predictTrajectoryFromClientPos(C_74425583 entity, int n) {
      if (hasInvalidPositionHistory(entity)) {
         return new ArrayList();
      } else {
         int[] ints = estimateStrafeForwardFromServerPos(entity);
         return simulateTrajectoryFromClientPos(entity, ints[0], ints[1], n);
      }
   }

   private static C_94584382 simulateFromSnapshot(C_74425583 entity, EntityMotionSnapshot entityMotionSnapshot, int n, int n2, int n3, boolean flag) {
      C_94584382 vec = flag ? entityMotionSnapshot.prevPos : entityMotionSnapshot.currentPos;
      C_94584382 vec2 = flag ? entityMotionSnapshot.prevPrevPos : entityMotionSnapshot.prevPos;
      double xCoord = vec.f_96140729;
      double yCoord = vec.f_95060918;
      double zCoord = vec.f_88390642;
      double d = vec.f_96140729 - vec2.f_96140729;
      double d2 = vec.f_95060918 - vec2.f_95060918;
      double d3 = vec.f_88390642 - vec2.f_88390642;
      boolean onGround = entityMotionSnapshot.onGround;
      float f = n2;
      float f2 = n;
      float f3 = entity.f_89295741 / 2.0F;
      C_82690114 box = new C_82690114(xCoord - f3, yCoord, zCoord - f3, xCoord + f3, yCoord + entity.f_80245663, zCoord + f3);
      C_82690114 box2 = new C_82690114(box.f_87518512, box.f_80314167, box.f_85940458, box.f_89130367, box.f_98553650, box.f_24562106);
      boolean isCollidedHorizontally = entity.f_76585361;
      boolean isCollidedVertically = entity.f_09676126;
      entity.m_27780286();

      for (int i = 0; i < n3; i++) {
         d = vec.f_96140729 - vec2.f_96140729;
         d3 = vec.f_88390642 - vec2.f_88390642;
         f = n2;
         f2 = n;
         if (entity instanceof C_40996800 && ((C_40996800)entity).m_14571956() && !entity.m_38054694()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d) < motionZeroThreshold) {
            d = 0.0;
         }

         if (Math.abs(d2) < motionZeroThreshold) {
            d2 = 0.0;
         }

         if (Math.abs(d3) < motionZeroThreshold) {
            d3 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f4 = 0.91F;
         if (onGround) {
            f4 = entity.f_94306729
                  .m_77852500(new C_32594356(C_45510667.m_80489169(xCoord), C_45510667.m_80489169(yCoord) - 1, C_45510667.m_80489169(zCoord)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         float f5 = 0.16277136F / (f4 * f4 * f4);
         if (onGround) {
            float f7 = entity.m_77759738() * f5;
         } else {
            float f6 = entity.f_12506421;
         }

         float f7 = f * f + f2 * f2;
         f4 = 0.91F;
         if (onGround) {
            f4 = mc.f_26407825
                  .m_77852500(new C_32594356(C_45510667.m_80489169(xCoord), C_45510667.m_80489169(yCoord) - 1, C_45510667.m_80489169(zCoord)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         double d4 = d;
         double d5 = d2;
         double d6 = d3;
         double d7 = d;
         double d8 = d3;
         if (d > 100.0 || d2 > 100.0 || d3 > 100.0) {
            return new C_94584382(xCoord, yCoord, zCoord);
         }

         boolean sneaking = entityMotionSnapshot.sneaking;
         if (entityMotionSnapshot.onGround && sneaking) {
            double d9;
            for (d9 = 0.05; d4 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d4, -1.0, 0.0)).isEmpty(); d7 = d4) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }
            }

            for (; d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d4, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }
         }

         List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_92810883(d4, d2, d6));
         C_82690114 box3 = box2;

         for (C_82690114 box4 : list) {
            d5 = box4.m_08070438(box2, d5);
         }

         box2 = box2.m_64578311(0.0, d5, 0.0);
         boolean flag3 = onGround || d2 != d5 && d2 < 0.0;

         for (C_82690114 box5 : list) {
            d4 = box5.m_02398608(box2, d4);
         }

         box2 = box2.m_64578311(d4, 0.0, 0.0);

         for (C_82690114 box6 : list) {
            d6 = box6.m_03668526(box2, d6);
         }

         box2 = box2.m_64578311(0.0, 0.0, d6);
         if (entity.f_02077150 > 0.0F && flag3 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            C_82690114 box7 = box2;
            d5 = entity.f_02077150;
            List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box3.m_92810883(d7, d5, d8));
            C_82690114 box8 = box3.m_92810883(d7, 0.0, d8);
            double d13 = d5;

            for (C_82690114 box9 : list2) {
               d13 = box9.m_08070438(box8, d13);
            }

            C_82690114 box10 = box3.m_64578311(0.0, d13, 0.0);
            double d14 = d7;

            for (C_82690114 box11 : list2) {
               d14 = box11.m_02398608(box10, d14);
            }

            box10 = box10.m_64578311(d14, 0.0, 0.0);
            double d15 = d8;

            for (C_82690114 box12 : list2) {
               d15 = box12.m_03668526(box10, d15);
            }

            box10 = box10.m_64578311(0.0, 0.0, d15);
            C_82690114 box13 = box3;
            double d16 = d5;

            for (C_82690114 box14 : list2) {
               d16 = box14.m_08070438(box13, d16);
            }

            box13 = box13.m_64578311(0.0, d16, 0.0);
            double d17 = d7;

            for (C_82690114 box15 : list2) {
               d17 = box15.m_02398608(box13, d17);
            }

            box13 = box13.m_64578311(d17, 0.0, 0.0);
            double d18 = d8;

            for (C_82690114 box16 : list2) {
               d18 = box16.m_03668526(box13, d18);
            }

            box13 = box13.m_64578311(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box2 = box10;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box2 = box13;
            }

            for (C_82690114 box17 : list2) {
               d5 = box17.m_08070438(box2, d5);
            }

            box2 = box2.m_64578311(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box2 = box7;
            }
         }

         xCoord = (box2.f_87518512 + box2.f_89130367) / 2.0;
         yCoord = box2.f_80314167;
         zCoord = (box2.f_85940458 + box2.f_24562106) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = d2 != d5;
         onGround = isCollidedVertically && d2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag2 = false;
         }

         int n4 = C_45510667.m_80489169(xCoord);
         int n5 = C_45510667.m_80489169(yCoord - 0.2F);
         int n6 = C_45510667.m_80489169(zCoord);
         C_32594356 pos = new C_32594356(n4, n5, n6);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d7 != d4) {
            d = 0.0;
         }

         if (d8 != d6) {
            d3 = 0.0;
         }

         if (d2 != d5) {
            if (block instanceof C_35870192) {
               if (entity.m_40164672()) {
                  d2 = 0.0;
               } else if (d2 < 0.0) {
                  d2 = -d2;
               }
            } else {
               d2 = 0.0;
            }
         }

         if (entity.f_94306729.f_50876584
            && (
               !entity.f_94306729.m_09893682(new C_32594356((int)xCoord, 0, (int)zCoord))
                  || !entity.f_94306729.m_41814513(new C_32594356((int)xCoord, 0, (int)zCoord)).m_78175674()
            )) {
            if (yCoord > 0.0) {
               d2 = -0.1;
            } else {
               d2 = 0.0;
            }
         } else {
            d2 -= 0.08;
         }

         d2 *= 0.98F;
         d *= f4;
         d3 *= f4;
      }

      return new C_94584382(xCoord, yCoord, zCoord);
   }

   public static int[] estimateStrafeForwardFromServerPos(C_74425583 entity) {
      if (hasInvalidPositionHistory(entity)) {
         return new int[]{0, 0};
      } else {
         double d = 1000.0;
         int[] ints = new int[2];

         for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
               double d2 = simulateFromPrevServerPos(entity, i, j, 2).squareDistanceTo(entity.realPosX, entity.realPosY, entity.realPosZ);
               if (d > d2) {
                  d = d2;
                  ints = new int[]{i, j};
               }

               if (d2 < 0.01 && i == 0 && j == 0) {
                  ints = new int[2];
                  d = 0.0;
               }
            }
         }

         return ints;
      }
   }

   public static C_94584382 predictPositionFromSnapshot(C_74425583 entity, EntityMotionSnapshot entityMotionSnapshot, int n) {
      if (hasInvalidPositionHistory(entity)) {
         return new C_94584382(entity.f_78826675, entity.f_31030949, entity.f_97691941);
      } else {
         int[] ints = estimateStrafeForwardFromSnapshot(entity, entityMotionSnapshot);
         return simulateFromSnapshot(entity, entityMotionSnapshot, ints[0], ints[1], n, false);
      }
   }

   public static C_94584382 predictPositionFromServerPos(C_74425583 entity, int n) {
      if (hasInvalidPositionHistory(entity)) {
         return new C_94584382(entity.f_78826675, entity.f_31030949, entity.f_97691941);
      } else {
         int[] ints = estimateStrafeForwardFromServerPos(entity);
         double[] doubles = simulateStateFromServerPos(entity, ints[0], ints[1], n);
         return new C_94584382(doubles[0], doubles[1], doubles[2]);
      }
   }

   private static C_94584382 simulateFromHistory(C_74425583 entity, int n, int n2, int n3, boolean flag) {
      int n4 = flag ? 1 : 0;
      C_94584382 fromEnd = (C_94584382)entity.positionHistory.getFromEnd(n4);
      int n5 = 1 + n4;
      C_94584382 fromEnd2 = (C_94584382)entity.positionHistory.getFromEnd(n5);
      double xCoord = fromEnd.f_96140729;
      double yCoord = fromEnd.f_95060918;
      double zCoord = fromEnd.f_88390642;
      double d = fromEnd.f_96140729 - fromEnd2.f_96140729;
      double d2 = fromEnd.f_95060918 - fromEnd2.f_95060918;
      double d3 = fromEnd.f_88390642 - fromEnd2.f_88390642;
      boolean onGround = entity.f_47825615;
      float f = n2;
      float f2 = n;
      float f3 = entity.f_89295741 / 2.0F;
      C_82690114 box = new C_82690114(xCoord - f3, yCoord, zCoord - f3, xCoord + f3, yCoord + entity.f_80245663, zCoord + f3);
      C_82690114 box2 = new C_82690114(box.f_87518512, box.f_80314167, box.f_85940458, box.f_89130367, box.f_98553650, box.f_24562106);
      boolean isCollidedHorizontally = entity.f_76585361;
      boolean isCollidedVertically = entity.f_09676126;
      entity.m_27780286();

      for (int i = 0; i < n3; i++) {
         f = n2;
         f2 = n;
         if (entity instanceof C_40996800 && ((C_40996800)entity).m_14571956() && !entity.m_38054694()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d) < motionZeroThreshold) {
            d = 0.0;
         }

         if (Math.abs(d2) < motionZeroThreshold) {
            d2 = 0.0;
         }

         if (Math.abs(d3) < motionZeroThreshold) {
            d3 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f4 = 0.91F;
         if (onGround) {
            f4 = entity.f_94306729
                  .m_77852500(new C_32594356(C_45510667.m_80489169(xCoord), C_45510667.m_80489169(yCoord) - 1, C_45510667.m_80489169(zCoord)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         float f5 = 0.16277136F / (f4 * f4 * f4);
         float f6;
         if (onGround) {
            f6 = entity.m_77759738() * f5;
         } else {
            f6 = entity.f_12506421;
         }

         float f7 = f * f + f2 * f2;
         if (f7 >= 1.0E-4F) {
            f7 = C_45510667.m_51290972(f7);
            if (f7 < 1.0F) {
               f7 = 1.0F;
            }

            f7 = f6 / f7;
            f *= f7;
            f2 *= f7;
            float f8 = C_45510667.m_61414107(entity.f_28781883 * (float) Math.PI / 180.0F);
            float f9 = C_45510667.m_64246150(entity.f_28781883 * (float) Math.PI / 180.0F);
            d += f * f9 - f2 * f8;
            d3 += f2 * f9 + f * f8;
         }

         f4 = 0.91F;
         if (onGround) {
            f4 = mc.f_26407825
                  .m_77852500(new C_32594356(C_45510667.m_80489169(xCoord), C_45510667.m_80489169(yCoord) - 1, C_45510667.m_80489169(zCoord)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         double d4 = d;
         double d5 = d2;
         double d6 = d3;
         double d7 = d;
         double d8 = d3;
         if (d > 100.0 || d2 > 100.0 || d3 > 100.0) {
            return new C_94584382(xCoord, yCoord, zCoord);
         }

         boolean isSneaking = entity.m_40164672();
         if (entity.f_47825615 && isSneaking) {
            double d9;
            for (d9 = 0.05; d4 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d4, -1.0, 0.0)).isEmpty(); d7 = d4) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }
            }

            for (; d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d4, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }
         }

         List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_92810883(d4, d2, d6));
         C_82690114 box3 = box2;

         for (C_82690114 box4 : list) {
            d5 = box4.m_08070438(box2, d5);
         }

         box2 = box2.m_64578311(0.0, d5, 0.0);
         boolean flag3 = onGround || d2 != d5 && d2 < 0.0;

         for (C_82690114 box5 : list) {
            d4 = box5.m_02398608(box2, d4);
         }

         box2 = box2.m_64578311(d4, 0.0, 0.0);

         for (C_82690114 box6 : list) {
            d6 = box6.m_03668526(box2, d6);
         }

         box2 = box2.m_64578311(0.0, 0.0, d6);
         if (entity.f_02077150 > 0.0F && flag3 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            C_82690114 box7 = box2;
            d5 = entity.f_02077150;
            List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box3.m_92810883(d7, d5, d8));
            C_82690114 box8 = box3.m_92810883(d7, 0.0, d8);
            double d13 = d5;

            for (C_82690114 box9 : list2) {
               d13 = box9.m_08070438(box8, d13);
            }

            C_82690114 box10 = box3.m_64578311(0.0, d13, 0.0);
            double d14 = d7;

            for (C_82690114 box11 : list2) {
               d14 = box11.m_02398608(box10, d14);
            }

            box10 = box10.m_64578311(d14, 0.0, 0.0);
            double d15 = d8;

            for (C_82690114 box12 : list2) {
               d15 = box12.m_03668526(box10, d15);
            }

            box10 = box10.m_64578311(0.0, 0.0, d15);
            C_82690114 box13 = box3;
            double d16 = d5;

            for (C_82690114 box14 : list2) {
               d16 = box14.m_08070438(box13, d16);
            }

            box13 = box13.m_64578311(0.0, d16, 0.0);
            double d17 = d7;

            for (C_82690114 box15 : list2) {
               d17 = box15.m_02398608(box13, d17);
            }

            box13 = box13.m_64578311(d17, 0.0, 0.0);
            double d18 = d8;

            for (C_82690114 box16 : list2) {
               d18 = box16.m_03668526(box13, d18);
            }

            box13 = box13.m_64578311(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box2 = box10;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box2 = box13;
            }

            for (C_82690114 box17 : list2) {
               d5 = box17.m_08070438(box2, d5);
            }

            box2 = box2.m_64578311(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box2 = box7;
            }
         }

         xCoord = (box2.f_87518512 + box2.f_89130367) / 2.0;
         yCoord = box2.f_80314167;
         zCoord = (box2.f_85940458 + box2.f_24562106) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = d2 != d5;
         onGround = isCollidedVertically && d2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag2 = false;
         }

         int n6 = C_45510667.m_80489169(xCoord);
         int n7 = C_45510667.m_80489169(yCoord - 0.2F);
         int n8 = C_45510667.m_80489169(zCoord);
         C_32594356 pos = new C_32594356(n6, n7, n8);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d7 != d4) {
            d = 0.0;
         }

         if (d8 != d6) {
            d3 = 0.0;
         }

         if (d2 != d5) {
            if (block instanceof C_35870192) {
               if (entity.m_40164672()) {
                  d2 = 0.0;
               } else if (d2 < 0.0) {
                  d2 = -d2;
               }
            } else {
               d2 = 0.0;
            }
         }

         if (entity.f_94306729.f_50876584
            && (
               !entity.f_94306729.m_09893682(new C_32594356((int)xCoord, 0, (int)zCoord))
                  || !entity.f_94306729.m_41814513(new C_32594356((int)xCoord, 0, (int)zCoord)).m_78175674()
            )) {
            if (yCoord > 0.0) {
               d2 = -0.1;
            } else {
               d2 = 0.0;
            }
         } else {
            d2 -= 0.08;
         }

         d2 *= 0.98F;
         d *= f4;
         d3 *= f4;
      }

      return new C_94584382(xCoord, yCoord, zCoord);
   }

   private static C_94584382 simulateConstantHorizontalFromHistory(C_74425583 entity, int n, int n2, int n3, boolean flag) {
      int n4 = flag ? 1 : 0;
      C_94584382 fromEnd = (C_94584382)entity.positionHistory.getFromEnd(n4);
      int n5 = 1 + n4;
      C_94584382 fromEnd2 = (C_94584382)entity.positionHistory.getFromEnd(n5);
      double xCoord = fromEnd.f_96140729;
      double yCoord = fromEnd.f_95060918;
      double zCoord = fromEnd.f_88390642;
      double d = fromEnd.f_96140729 - fromEnd2.f_96140729;
      double d2 = fromEnd.f_95060918 - fromEnd2.f_95060918;
      double d3 = fromEnd.f_88390642 - fromEnd2.f_88390642;
      boolean onGround = entity.f_47825615;
      float f = n2;
      float f2 = n;
      float f3 = entity.f_89295741 / 2.0F;
      C_82690114 box = new C_82690114(xCoord - f3, yCoord, zCoord - f3, xCoord + f3, yCoord + entity.f_80245663, zCoord + f3);
      C_82690114 box2 = new C_82690114(box.f_87518512, box.f_80314167, box.f_85940458, box.f_89130367, box.f_98553650, box.f_24562106);
      boolean isCollidedHorizontally = entity.f_76585361;
      boolean isCollidedVertically = entity.f_09676126;
      entity.m_27780286();

      for (int i = 0; i < n3; i++) {
         d = fromEnd.f_96140729 - fromEnd2.f_96140729;
         d3 = fromEnd.f_88390642 - fromEnd2.f_88390642;
         f = n2;
         f2 = n;
         if (entity instanceof C_40996800 && ((C_40996800)entity).m_14571956() && !entity.m_38054694()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d) < motionZeroThreshold) {
            d = 0.0;
         }

         if (Math.abs(d2) < motionZeroThreshold) {
            d2 = 0.0;
         }

         if (Math.abs(d3) < motionZeroThreshold) {
            d3 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f4 = 0.91F;
         if (onGround) {
            f4 = entity.f_94306729
                  .m_77852500(new C_32594356(C_45510667.m_80489169(xCoord), C_45510667.m_80489169(yCoord) - 1, C_45510667.m_80489169(zCoord)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         float f5 = 0.16277136F / (f4 * f4 * f4);
         float f6;
         if (onGround) {
            f6 = entity.m_77759738() * f5;
         } else {
            f6 = entity.f_12506421;
         }

         float f7 = f * f + f2 * f2;
         if (f7 >= 1.0E-4F) {
            f7 = C_45510667.m_51290972(f7);
            if (f7 < 1.0F) {
               f7 = 1.0F;
            }

            f7 = f6 / f7;
            f *= f7;
            f2 *= f7;
            float f8 = C_45510667.m_61414107(entity.f_28781883 * (float) Math.PI / 180.0F);
            float f9 = C_45510667.m_64246150(entity.f_28781883 * (float) Math.PI / 180.0F);
            d += f * f9 - f2 * f8;
            d3 += f2 * f9 + f * f8;
         }

         f4 = 0.91F;
         if (onGround) {
            f4 = mc.f_26407825
                  .m_77852500(new C_32594356(C_45510667.m_80489169(xCoord), C_45510667.m_80489169(yCoord) - 1, C_45510667.m_80489169(zCoord)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         double d4 = d;
         double d5 = d2;
         double d6 = d3;
         double d7 = d;
         double d8 = d3;
         if (d > 100.0 || d2 > 100.0 || d3 > 100.0) {
            return new C_94584382(xCoord, yCoord, zCoord);
         }

         boolean isSneaking = entity.m_40164672();
         if (entity.f_47825615 && isSneaking) {
            double d9;
            for (d9 = 0.05; d4 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d4, -1.0, 0.0)).isEmpty(); d7 = d4) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }
            }

            for (; d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d4, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }
         }

         List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_92810883(d4, d2, d6));
         C_82690114 box3 = box2;

         for (C_82690114 box4 : list) {
            d5 = box4.m_08070438(box2, d5);
         }

         box2 = box2.m_64578311(0.0, d5, 0.0);
         boolean flag3 = onGround || d2 != d5 && d2 < 0.0;

         for (C_82690114 box5 : list) {
            d4 = box5.m_02398608(box2, d4);
         }

         box2 = box2.m_64578311(d4, 0.0, 0.0);

         for (C_82690114 box6 : list) {
            d6 = box6.m_03668526(box2, d6);
         }

         box2 = box2.m_64578311(0.0, 0.0, d6);
         if (entity.f_02077150 > 0.0F && flag3 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            C_82690114 box7 = box2;
            d5 = entity.f_02077150;
            List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box3.m_92810883(d7, d5, d8));
            C_82690114 box8 = box3.m_92810883(d7, 0.0, d8);
            double d13 = d5;

            for (C_82690114 box9 : list2) {
               d13 = box9.m_08070438(box8, d13);
            }

            C_82690114 box10 = box3.m_64578311(0.0, d13, 0.0);
            double d14 = d7;

            for (C_82690114 box11 : list2) {
               d14 = box11.m_02398608(box10, d14);
            }

            box10 = box10.m_64578311(d14, 0.0, 0.0);
            double d15 = d8;

            for (C_82690114 box12 : list2) {
               d15 = box12.m_03668526(box10, d15);
            }

            box10 = box10.m_64578311(0.0, 0.0, d15);
            C_82690114 box13 = box3;
            double d16 = d5;

            for (C_82690114 box14 : list2) {
               d16 = box14.m_08070438(box13, d16);
            }

            box13 = box13.m_64578311(0.0, d16, 0.0);
            double d17 = d7;

            for (C_82690114 box15 : list2) {
               d17 = box15.m_02398608(box13, d17);
            }

            box13 = box13.m_64578311(d17, 0.0, 0.0);
            double d18 = d8;

            for (C_82690114 box16 : list2) {
               d18 = box16.m_03668526(box13, d18);
            }

            box13 = box13.m_64578311(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box2 = box10;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box2 = box13;
            }

            for (C_82690114 box17 : list2) {
               d5 = box17.m_08070438(box2, d5);
            }

            box2 = box2.m_64578311(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box2 = box7;
            }
         }

         xCoord = (box2.f_87518512 + box2.f_89130367) / 2.0;
         yCoord = box2.f_80314167;
         zCoord = (box2.f_85940458 + box2.f_24562106) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = d2 != d5;
         onGround = isCollidedVertically && d2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag2 = false;
         }

         int n6 = C_45510667.m_80489169(xCoord);
         int n7 = C_45510667.m_80489169(yCoord - 0.2F);
         int n8 = C_45510667.m_80489169(zCoord);
         C_32594356 pos = new C_32594356(n6, n7, n8);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d7 != d4) {
            d = 0.0;
         }

         if (d8 != d6) {
            d3 = 0.0;
         }

         if (d2 != d5) {
            if (block instanceof C_35870192) {
               if (entity.m_40164672()) {
                  d2 = 0.0;
               } else if (d2 < 0.0) {
                  d2 = -d2;
               }
            } else {
               d2 = 0.0;
            }
         }

         if (entity.f_94306729.f_50876584
            && (
               !entity.f_94306729.m_09893682(new C_32594356((int)xCoord, 0, (int)zCoord))
                  || !entity.f_94306729.m_41814513(new C_32594356((int)xCoord, 0, (int)zCoord)).m_78175674()
            )) {
            if (yCoord > 0.0) {
               d2 = -0.1;
            } else {
               d2 = 0.0;
            }
         } else {
            d2 -= 0.08;
         }

         d2 *= 0.98F;
         d *= f4;
         d3 *= f4;
      }

      return new C_94584382(xCoord, yCoord, zCoord);
   }

   public static C_94584382 predictPositionFromHistory(C_74425583 entity, int n) {
      if (hasInvalidPositionHistory(entity)) {
         return new C_94584382(entity.f_78826675, entity.f_31030949, entity.f_97691941);
      } else {
         int[] ints = estimateStrafeForwardFromHistory(entity);
         return simulateFromHistory(entity, ints[0], ints[1], n, false);
      }
   }

   public static boolean hasInvalidPositionHistory(C_74425583 entity) {
      return entity == null
         || entity.trackedPosX == Double.MAX_VALUE
         || entity.trackedPosY == Double.MAX_VALUE
         || entity.trackedPosZ == Double.MAX_VALUE
         || entity.realPosX == Double.MAX_VALUE
         || entity.realPosY == Double.MAX_VALUE
         || entity.realPosZ == Double.MAX_VALUE
         || entity.predictedPosX == Double.MAX_VALUE
         || entity.predictedPosY == Double.MAX_VALUE
         || entity.predictedPosZ == Double.MAX_VALUE;
   }

   public static C_94584382 extrapolateLinearHorizontal(C_74425583 entity, int n) {
      if (entity == null) {
         return new C_94584382(0.0, 0.0, 0.0);
      } else {
         double[] doubles = MoveUtil.calculateMotion(0.15, 0.0F, 1.0F, entity.f_80130373);
         double d2 = entity.f_78826675 + (entity.f_78826675 - entity.f_09368719);
         double d3 = entity.f_97691941 + (entity.f_97691941 - entity.f_84066837);

         for (int i = 0; i < n; i++) {
            d2 += doubles[0];
            d3 += doubles[1];
         }

         return new C_94584382(d2, entity.f_31030949, d3);
      }
   }

   public static ArrayList predictTrajectoryFromServerPos(C_74425583 entity, int n) {
      if (hasInvalidPositionHistory(entity)) {
         return new ArrayList();
      } else {
         int[] ints = estimateStrafeForwardFromServerPos(entity);
         return simulateTrajectoryFromServerPos(entity, ints[0], ints[1], n);
      }
   }

   public static int[] estimateStrafeForwardFromSnapshot(C_74425583 entity, EntityMotionSnapshot entityMotionSnapshot) {
      if (hasInvalidPositionHistory(entity)) {
         return new int[]{0, 0};
      } else {
         double d = 1000.0;
         int[] ints = new int[2];

         for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
               double d2 = simulateFromSnapshot(entity, entityMotionSnapshot, i, j, 1, true).m_07468360(entityMotionSnapshot.currentPos);
               if (d > d2) {
                  d = d2;
                  ints = new int[]{i, j};
               }

               if (d2 < 0.01 && i == 0 && j == 0) {
                  ints = new int[2];
                  d = 0.0;
               }
            }
         }

         return ints;
      }
   }

   private static ArrayList simulateTrajectoryFromClientPos(C_74425583 entity, int n, int n2, int n3) {
      ArrayList list = new ArrayList();
      double posX = entity.f_78826675;
      double posY = entity.f_31030949;
      double posZ = entity.f_97691941;
      double lastTickPosX = entity.f_09368719;
      double lastTickPosY = entity.f_93723721;
      double lastTickPosZ = entity.f_84066837;
      double d = posX - lastTickPosX;
      double d2 = posY - lastTickPosY;
      double d3 = posZ - lastTickPosZ;
      boolean onGround = entity.f_47825615;
      float f = n2;
      float f2 = n;
      float f3 = entity.f_89295741 / 2.0F;
      C_82690114 box = new C_82690114(posX - f3, posY, posZ - f3, posX + f3, posY + entity.f_80245663, posZ + f3);
      C_82690114 box2 = new C_82690114(box.f_87518512, box.f_80314167, box.f_85940458, box.f_89130367, box.f_98553650, box.f_24562106);
      boolean isCollidedHorizontally = entity.f_76585361;
      boolean isCollidedVertically = entity.f_09676126;
      float f4 = 0.91F;
      if (onGround) {
         f4 = entity.f_94306729
               .m_77852500(new C_32594356(C_45510667.m_80489169(posX), C_45510667.m_80489169(posY) - 1, C_45510667.m_80489169(posZ)))
               .m_41958956()
               .f_87235200
            * 0.91F;
      }

      if (entity.f_94306729.f_50876584
         && (
            !entity.f_94306729.m_09893682(new C_32594356((int)posX, 0, (int)posZ))
               || !entity.f_94306729.m_41814513(new C_32594356((int)posX, 0, (int)posZ)).m_78175674()
         )) {
         if (posY > 0.0) {
            d2 = -0.1;
         } else {
            d2 = 0.0;
         }
      } else {
         d2 -= 0.08;
      }

      d2 *= 0.98F;
      d *= f4;
      d3 *= f4;

      for (int i = 0; i < n3; i++) {
         d = posX - lastTickPosX;
         d3 = posZ - lastTickPosZ;
         f = n2;
         f2 = n;
         if (entity instanceof C_40996800 && ((C_40996800)entity).m_14571956() && !entity.m_38054694()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d) < motionZeroThreshold) {
            d = 0.0;
         }

         if (Math.abs(d2) < motionZeroThreshold) {
            d2 = 0.0;
         }

         if (Math.abs(d3) < motionZeroThreshold) {
            d3 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f5 = 0.91F;
         if (onGround) {
            f5 = entity.f_94306729
                  .m_77852500(new C_32594356(C_45510667.m_80489169(posX), C_45510667.m_80489169(posY) - 1, C_45510667.m_80489169(posZ)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         float f6 = 0.16277136F / (f5 * f5 * f5);
         float f7;
         if (onGround) {
            f7 = (float)(mc.f_28396371.getBaseMoveSpeed() * f6);
         } else {
            f7 = entity.f_12506421;
         }

         float f8 = f * f + f2 * f2;
         if (f8 >= 1.0E-4F) {
            f8 = C_45510667.m_51290972(f8);
            if (f8 < 1.0F) {
               f8 = 1.0F;
            }

            f8 = f7 / f8;
            f *= f8;
            f2 *= f8;
            float f9 = C_45510667.m_61414107(entity.f_50412996 * (float) Math.PI / 180.0F);
            float f10 = C_45510667.m_64246150(entity.f_50412996 * (float) Math.PI / 180.0F);
            d += f * f10 - f2 * f9;
            d3 += f2 * f10 + f * f9;
         }

         f5 = 0.91F;
         if (onGround) {
            f5 = mc.f_26407825
                  .m_77852500(new C_32594356(C_45510667.m_80489169(posX), C_45510667.m_80489169(posY) - 1, C_45510667.m_80489169(posZ)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         if (d > 10.0 || d2 > 10.0 || d3 > 10.0) {
            return list;
         }

         double d4 = d;
         double d5 = d2;
         double d6 = d3;
         double d7 = d;
         double d8 = d3;
         boolean isSneaking = entity.m_40164672();
         if (entity.f_47825615 && isSneaking) {
            double d9;
            for (d9 = 0.05; d4 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d4, -1.0, 0.0)).isEmpty(); d7 = d4) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }
            }

            for (; d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d4, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }
         }

         List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_92810883(d4, d2, d6));
         C_82690114 box3 = box2;

         for (C_82690114 box4 : list2) {
            d5 = box4.m_08070438(box2, d5);
         }

         box2 = box2.m_64578311(0.0, d5, 0.0);
         boolean flag2 = onGround || d2 != d5 && d2 < 0.0;

         for (C_82690114 box5 : list2) {
            d4 = box5.m_02398608(box2, d4);
         }

         box2 = box2.m_64578311(d4, 0.0, 0.0);

         for (C_82690114 box6 : list2) {
            d6 = box6.m_03668526(box2, d6);
         }

         box2 = box2.m_64578311(0.0, 0.0, d6);
         if (entity.f_02077150 > 0.0F && flag2 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            C_82690114 box7 = box2;
            d5 = entity.f_02077150;
            List<C_82690114> list3 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box3.m_92810883(d7, d5, d8));
            C_82690114 box8 = box3.m_92810883(d7, 0.0, d8);
            double d13 = d5;

            for (C_82690114 box9 : list3) {
               d13 = box9.m_08070438(box8, d13);
            }

            C_82690114 box10 = box3.m_64578311(0.0, d13, 0.0);
            double d14 = d7;

            for (C_82690114 box11 : list3) {
               d14 = box11.m_02398608(box10, d14);
            }

            box10 = box10.m_64578311(d14, 0.0, 0.0);
            double d15 = d8;

            for (C_82690114 box12 : list3) {
               d15 = box12.m_03668526(box10, d15);
            }

            box10 = box10.m_64578311(0.0, 0.0, d15);
            C_82690114 box13 = box3;
            double d16 = d5;

            for (C_82690114 box14 : list3) {
               d16 = box14.m_08070438(box13, d16);
            }

            box13 = box13.m_64578311(0.0, d16, 0.0);
            double d17 = d7;

            for (C_82690114 box15 : list3) {
               d17 = box15.m_02398608(box13, d17);
            }

            box13 = box13.m_64578311(d17, 0.0, 0.0);
            double d18 = d8;

            for (C_82690114 box16 : list3) {
               d18 = box16.m_03668526(box13, d18);
            }

            box13 = box13.m_64578311(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box2 = box10;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box2 = box13;
            }

            for (C_82690114 box17 : list3) {
               d5 = box17.m_08070438(box2, d5);
            }

            box2 = box2.m_64578311(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box2 = box7;
            }
         }

         posX = (box2.f_87518512 + box2.f_89130367) / 2.0;
         posY = box2.f_80314167;
         posZ = (box2.f_85940458 + box2.f_24562106) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = d2 != d5;
         onGround = isCollidedVertically && d2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag = false;
         }

         int n4 = C_45510667.m_80489169(posX);
         int n5 = C_45510667.m_80489169(posY - 0.2F);
         int n6 = C_45510667.m_80489169(posZ);
         C_32594356 pos = new C_32594356(n4, n5, n6);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d7 != d4) {
            d = 0.0;
         }

         if (d8 != d6) {
            d3 = 0.0;
         }

         if (d2 != d5) {
            if (block instanceof C_35870192) {
               if (entity.m_40164672()) {
                  d2 = 0.0;
               } else if (d2 < 0.0) {
                  d2 = -d2;
               }
            } else {
               d2 = 0.0;
            }
         }

         if (entity.f_94306729.f_50876584
            && (
               !entity.f_94306729.m_09893682(new C_32594356((int)posX, 0, (int)posZ))
                  || !entity.f_94306729.m_41814513(new C_32594356((int)posX, 0, (int)posZ)).m_78175674()
            )) {
            if (posY > 0.0) {
               d2 = -0.1;
            } else {
               d2 = 0.0;
            }
         } else {
            d2 -= 0.08;
         }

         d2 *= 0.98F;
         d *= f5;
         d3 *= f5;
         list.add(new C_94584382(posX, posY, posZ));
      }

      return list;
   }

   private static ArrayList simulateTrajectoryFromSnapshot(
      C_74425583 entity, EntityMotionSnapshot entityMotionSnapshot, int n, int n2, int n3, boolean flag, double d, double d2, double d3, boolean flag2
   ) {
      C_94584382 vec = flag ? entityMotionSnapshot.prevPos : entityMotionSnapshot.currentPos;
      C_94584382 vec2 = flag ? entityMotionSnapshot.prevPrevPos : entityMotionSnapshot.prevPos;
      double xCoord = vec.f_96140729;
      double yCoord = vec.f_95060918;
      double zCoord = vec.f_88390642;
      if (flag2) {
         xCoord = entity.realServerPosX / 32.0;
         yCoord = entity.realServerPosY / 32.0;
         zCoord = entity.realServerPosZ / 32.0;
      }

      double d4 = vec.f_96140729 - vec2.f_96140729;
      double d5 = d2;
      double d6 = vec.f_88390642 - vec2.f_88390642;
      boolean onGround = entityMotionSnapshot.onGround;
      float f = n2;
      float f2 = n;
      float f3 = entity.f_89295741 / 2.0F;
      C_82690114 box = new C_82690114(xCoord - f3, yCoord, zCoord - f3, xCoord + f3, yCoord + entity.f_80245663, zCoord + f3);
      C_82690114 box2 = new C_82690114(box.f_87518512, box.f_80314167, box.f_85940458, box.f_89130367, box.f_98553650, box.f_24562106);
      boolean isCollidedHorizontally = entity.f_76585361;
      boolean isCollidedVertically = entity.f_09676126;
      entity.m_27780286();
      ArrayList list = new ArrayList();

      for (int i = 0; i < n3; i++) {
         d4 = d;
         d6 = d3;
         f = n2;
         f2 = n;
         if (entity instanceof C_40996800 && ((C_40996800)entity).m_14571956() && !entity.m_38054694()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d) < motionZeroThreshold) {
            d4 = 0.0;
         }

         if (Math.abs(d5) < motionZeroThreshold) {
            d5 = 0.0;
         }

         if (Math.abs(d3) < motionZeroThreshold) {
            d6 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f4 = 0.91F;
         if (onGround) {
            f4 = entity.f_94306729
                  .m_77852500(new C_32594356(C_45510667.m_80489169(xCoord), C_45510667.m_80489169(yCoord) - 1, C_45510667.m_80489169(zCoord)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         float f5 = 0.16277136F / (f4 * f4 * f4);
         if (onGround) {
            float f7 = entity.m_77759738() * f5;
         } else {
            float f6 = entity.f_12506421;
         }

         float f7 = f * f + f2 * f2;
         f4 = 0.91F;
         if (onGround) {
            f4 = mc.f_26407825
                  .m_77852500(new C_32594356(C_45510667.m_80489169(xCoord), C_45510667.m_80489169(yCoord) - 1, C_45510667.m_80489169(zCoord)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         double d7 = d4;
         double d8 = d5;
         double d9 = d6;
         double d10 = d4;
         double d11 = d6;
         if (Math.abs(d4) > 100.0 || Math.abs(d5) > 100.0 || Math.abs(d6) > 100.0) {
            list.add(new C_94584382(xCoord, yCoord, zCoord));
            break;
         }

         boolean sneaking = entityMotionSnapshot.sneaking;
         if (entityMotionSnapshot.onGround && sneaking) {
            double d12;
            for (d12 = 0.05; d7 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d7, -1.0, 0.0)).isEmpty(); d10 = d7) {
               if (d7 < d12 && d7 >= -d12) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d12;
               } else {
                  d7 += d12;
               }
            }

            for (; d9 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(0.0, -1.0, d9)).isEmpty(); d11 = d9) {
               if (d9 < d12 && d9 >= -d12) {
                  d9 = 0.0;
               } else if (d9 > 0.0) {
                  d9 -= d12;
               } else {
                  d9 += d12;
               }
            }

            for (; d7 != 0.0 && d9 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d7, -1.0, d9)).isEmpty(); d11 = d9) {
               if (d7 < d12 && d7 >= -d12) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d12;
               } else {
                  d7 += d12;
               }

               d10 = d7;
               if (d9 < d12 && d9 >= -d12) {
                  d9 = 0.0;
               } else if (d9 > 0.0) {
                  d9 -= d12;
               } else {
                  d9 += d12;
               }
            }
         }

         List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_92810883(d7, d5, d9));
         C_82690114 box3 = box2;

         for (C_82690114 box4 : list2) {
            d8 = box4.m_08070438(box2, d8);
         }

         box2 = box2.m_64578311(0.0, d8, 0.0);
         boolean flag4 = onGround || d5 != d8 && d5 < 0.0;

         for (C_82690114 box5 : list2) {
            d7 = box5.m_02398608(box2, d7);
         }

         box2 = box2.m_64578311(d7, 0.0, 0.0);

         for (C_82690114 box6 : list2) {
            d9 = box6.m_03668526(box2, d9);
         }

         box2 = box2.m_64578311(0.0, 0.0, d9);
         if (entity.f_02077150 > 0.0F && flag4 && (d10 != d7 || d11 != d9)) {
            double d13 = d7;
            double d14 = d8;
            double d15 = d9;
            C_82690114 box7 = box2;
            d8 = entity.f_02077150;
            List<C_82690114> list3 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box3.m_92810883(d10, d8, d11));
            C_82690114 box8 = box3.m_92810883(d10, 0.0, d11);
            double d16 = d8;

            for (C_82690114 box9 : list3) {
               d16 = box9.m_08070438(box8, d16);
            }

            C_82690114 box10 = box3.m_64578311(0.0, d16, 0.0);
            double d17 = d10;

            for (C_82690114 box11 : list3) {
               d17 = box11.m_02398608(box10, d17);
            }

            box10 = box10.m_64578311(d17, 0.0, 0.0);
            double d18 = d11;

            for (C_82690114 box12 : list3) {
               d18 = box12.m_03668526(box10, d18);
            }

            box10 = box10.m_64578311(0.0, 0.0, d18);
            C_82690114 box13 = box3;
            double d19 = d8;

            for (C_82690114 box14 : list3) {
               d19 = box14.m_08070438(box13, d19);
            }

            box13 = box13.m_64578311(0.0, d19, 0.0);
            double d20 = d10;

            for (C_82690114 box15 : list3) {
               d20 = box15.m_02398608(box13, d20);
            }

            box13 = box13.m_64578311(d20, 0.0, 0.0);
            double d21 = d11;

            for (C_82690114 box16 : list3) {
               d21 = box16.m_03668526(box13, d21);
            }

            box13 = box13.m_64578311(0.0, 0.0, d21);
            if (d17 * d17 + d18 * d18 > d20 * d20 + d21 * d21) {
               d7 = d17;
               d9 = d18;
               d8 = -d16;
               box2 = box10;
            } else {
               d7 = d20;
               d9 = d21;
               d8 = -d19;
               box2 = box13;
            }

            for (C_82690114 box17 : list3) {
               d8 = box17.m_08070438(box2, d8);
            }

            box2 = box2.m_64578311(0.0, d8, 0.0);
            if (d13 * d13 + d15 * d15 >= d7 * d7 + d9 * d9) {
               d7 = d13;
               d8 = d14;
               d9 = d15;
               box2 = box7;
            }
         }

         xCoord = (box2.f_87518512 + box2.f_89130367) / 2.0;
         yCoord = box2.f_80314167;
         zCoord = (box2.f_85940458 + box2.f_24562106) / 2.0;
         isCollidedHorizontally = d10 != d7 || d11 != d9;
         isCollidedVertically = d5 != d8;
         onGround = isCollidedVertically && d5 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag3 = false;
         }

         int n4 = C_45510667.m_80489169(xCoord);
         int n5 = C_45510667.m_80489169(yCoord - 0.2F);
         int n6 = C_45510667.m_80489169(zCoord);
         C_32594356 pos = new C_32594356(n4, n5, n6);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d10 != d7) {
            d4 = 0.0;
         }

         if (d11 != d9) {
            d6 = 0.0;
         }

         if (d5 != d8) {
            if (block instanceof C_35870192) {
               if (entity.m_40164672()) {
                  d5 = 0.0;
               } else if (d5 < 0.0) {
                  d5 = -d5;
               }
            } else {
               d5 = 0.0;
            }
         }

         if (entity.f_94306729.f_50876584
            && (
               !entity.f_94306729.m_09893682(new C_32594356((int)xCoord, 0, (int)zCoord))
                  || !entity.f_94306729.m_41814513(new C_32594356((int)xCoord, 0, (int)zCoord)).m_78175674()
            )) {
            if (yCoord > 0.0) {
               d5 = -0.1;
            } else {
               d5 = 0.0;
            }
         } else {
            d5 -= 0.08;
         }

         d5 *= 0.98F;
         d4 *= f4;
         d6 *= f4;
         list.add(new C_94584382(xCoord, yCoord, zCoord));
      }

      return list;
   }

   public static boolean isOnGroundAtBox(C_57778754 player, C_82690114 box) {
      for (C_82690114 box2 : mc.f_26407825.getCollidingBoundingBoxesCapped(player, box)) {
         if (box2.m_08070438(box, -0.078) != -0.078) {
            return true;
         }
      }

      return false;
   }

   public static ArrayList predictTrajectoryFromSnapshot(C_74425583 entity, EntityMotionSnapshot entityMotionSnapshot, int n, double d, double d2, double d3) {
      return predictTrajectoryFromSnapshot(entity, entityMotionSnapshot, n, d, d2, d3, false);
   }

   private static ArrayList simulateTrajectoryFromServerPos(C_74425583 entity, int n, int n2, int n3) {
      ArrayList list = new ArrayList();
      double d = entity.f_16319839 / 32.0;
      double d2 = entity.f_59722398 / 32.0;
      double d3 = entity.f_79826809 / 32.0;
      double d4 = (entity.realPosX - entity.predictedPosX) / 2.0;
      double d5 = (entity.realPosY - entity.predictedPosY) / 2.0;
      double d6 = (entity.realPosZ - entity.predictedPosZ) / 2.0;
      boolean onGround = entity.f_47825615;
      float f = n2;
      float f2 = n;
      float f3 = entity.f_89295741 / 2.0F;
      C_82690114 box = new C_82690114(d - f3, d2, d3 - f3, d + f3, d2 + entity.f_80245663, d3 + f3);
      C_82690114 box2 = new C_82690114(box.f_87518512, box.f_80314167, box.f_85940458, box.f_89130367, box.f_98553650, box.f_24562106);
      boolean isCollidedHorizontally = entity.f_76585361;
      boolean isCollidedVertically = entity.f_09676126;
      float f4 = 0.91F;
      if (onGround) {
         f4 = entity.f_94306729.m_77852500(new C_32594356(C_45510667.m_80489169(d), C_45510667.m_80489169(d2) - 1, C_45510667.m_80489169(d3))).m_41958956().f_87235200
            * 0.91F;
      }

      if (entity.f_94306729.f_50876584
         && (
            !entity.f_94306729.m_09893682(new C_32594356((int)d, 0, (int)d3)) || !entity.f_94306729.m_41814513(new C_32594356((int)d, 0, (int)d3)).m_78175674()
         )) {
         if (d2 > 0.0) {
            d5 = -0.1;
         } else {
            d5 = 0.0;
         }
      } else {
         d5 -= 0.08;
      }

      d5 *= 0.98F;
      d4 *= f4;
      d6 *= f4;

      for (int i = 0; i < n3; i++) {
         f = n2;
         f2 = n;
         if (entity instanceof C_40996800 && ((C_40996800)entity).m_14571956() && !entity.m_38054694()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d4) < motionZeroThreshold) {
            d4 = 0.0;
         }

         if (Math.abs(d5) < motionZeroThreshold) {
            d5 = 0.0;
         }

         if (Math.abs(d6) < motionZeroThreshold) {
            d6 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f5 = 0.91F;
         if (onGround) {
            f5 = entity.f_94306729.m_77852500(new C_32594356(C_45510667.m_80489169(d), C_45510667.m_80489169(d2) - 1, C_45510667.m_80489169(d3))).m_41958956().f_87235200
               * 0.91F;
         }

         float f6 = 0.16277136F / (f5 * f5 * f5);
         float f7;
         if (onGround) {
            f7 = (float)(mc.f_28396371.getBaseMoveSpeed() * f6);
         } else {
            f7 = entity.f_12506421;
         }

         float f8 = f * f + f2 * f2;
         if (f8 >= 1.0E-4F) {
            f8 = C_45510667.m_51290972(f8);
            if (f8 < 1.0F) {
               f8 = 1.0F;
            }

            f8 = f7 / f8;
            f *= f8;
            f2 *= f8;
            float f9 = C_45510667.m_61414107(entity.f_50412996 * (float) Math.PI / 180.0F);
            float f10 = C_45510667.m_64246150(entity.f_50412996 * (float) Math.PI / 180.0F);
            d4 += f * f10 - f2 * f9;
            d6 += f2 * f10 + f * f9;
         }

         f5 = 0.91F;
         if (onGround) {
            f5 = mc.f_26407825.m_77852500(new C_32594356(C_45510667.m_80489169(d), C_45510667.m_80489169(d2) - 1, C_45510667.m_80489169(d3))).m_41958956().f_87235200
               * 0.91F;
         }

         if (d4 > 10.0 || d5 > 10.0 || d6 > 10.0) {
            return list;
         }

         double d7 = d4;
         double d8 = d5;
         double d9 = d6;
         double d10 = d4;
         double d11 = d6;
         boolean isSneaking = entity.m_40164672();
         if (entity.f_47825615 && isSneaking) {
            double d12;
            for (d12 = 0.05; d7 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d7, -1.0, 0.0)).isEmpty(); d10 = d7) {
               if (d7 < d12 && d7 >= -d12) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d12;
               } else {
                  d7 += d12;
               }
            }

            for (; d9 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(0.0, -1.0, d9)).isEmpty(); d11 = d9) {
               if (d9 < d12 && d9 >= -d12) {
                  d9 = 0.0;
               } else if (d9 > 0.0) {
                  d9 -= d12;
               } else {
                  d9 += d12;
               }
            }

            for (; d7 != 0.0 && d9 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d7, -1.0, d9)).isEmpty(); d11 = d9) {
               if (d7 < d12 && d7 >= -d12) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d12;
               } else {
                  d7 += d12;
               }

               d10 = d7;
               if (d9 < d12 && d9 >= -d12) {
                  d9 = 0.0;
               } else if (d9 > 0.0) {
                  d9 -= d12;
               } else {
                  d9 += d12;
               }
            }
         }

         List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_92810883(d7, d5, d9));
         C_82690114 box3 = box2;

         for (C_82690114 box4 : list2) {
            d8 = box4.m_08070438(box2, d8);
         }

         box2 = box2.m_64578311(0.0, d8, 0.0);
         boolean flag2 = onGround || d5 != d8 && d5 < 0.0;

         for (C_82690114 box5 : list2) {
            d7 = box5.m_02398608(box2, d7);
         }

         box2 = box2.m_64578311(d7, 0.0, 0.0);

         for (C_82690114 box6 : list2) {
            d9 = box6.m_03668526(box2, d9);
         }

         box2 = box2.m_64578311(0.0, 0.0, d9);
         if (entity.f_02077150 > 0.0F && flag2 && (d10 != d7 || d11 != d9)) {
            double d13 = d7;
            double d14 = d8;
            double d15 = d9;
            C_82690114 box7 = box2;
            d8 = entity.f_02077150;
            List<C_82690114> list3 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box3.m_92810883(d10, d8, d11));
            C_82690114 box8 = box3.m_92810883(d10, 0.0, d11);
            double d16 = d8;

            for (C_82690114 box9 : list3) {
               d16 = box9.m_08070438(box8, d16);
            }

            C_82690114 box10 = box3.m_64578311(0.0, d16, 0.0);
            double d17 = d10;

            for (C_82690114 box11 : list3) {
               d17 = box11.m_02398608(box10, d17);
            }

            box10 = box10.m_64578311(d17, 0.0, 0.0);
            double d18 = d11;

            for (C_82690114 box12 : list3) {
               d18 = box12.m_03668526(box10, d18);
            }

            box10 = box10.m_64578311(0.0, 0.0, d18);
            C_82690114 box13 = box3;
            double d19 = d8;

            for (C_82690114 box14 : list3) {
               d19 = box14.m_08070438(box13, d19);
            }

            box13 = box13.m_64578311(0.0, d19, 0.0);
            double d20 = d10;

            for (C_82690114 box15 : list3) {
               d20 = box15.m_02398608(box13, d20);
            }

            box13 = box13.m_64578311(d20, 0.0, 0.0);
            double d21 = d11;

            for (C_82690114 box16 : list3) {
               d21 = box16.m_03668526(box13, d21);
            }

            box13 = box13.m_64578311(0.0, 0.0, d21);
            if (d17 * d17 + d18 * d18 > d20 * d20 + d21 * d21) {
               d7 = d17;
               d9 = d18;
               d8 = -d16;
               box2 = box10;
            } else {
               d7 = d20;
               d9 = d21;
               d8 = -d19;
               box2 = box13;
            }

            for (C_82690114 box17 : list3) {
               d8 = box17.m_08070438(box2, d8);
            }

            box2 = box2.m_64578311(0.0, d8, 0.0);
            if (d13 * d13 + d15 * d15 >= d7 * d7 + d9 * d9) {
               d7 = d13;
               d8 = d14;
               d9 = d15;
               box2 = box7;
            }
         }

         d = (box2.f_87518512 + box2.f_89130367) / 2.0;
         d2 = box2.f_80314167;
         d3 = (box2.f_85940458 + box2.f_24562106) / 2.0;
         isCollidedHorizontally = d10 != d7 || d11 != d9;
         isCollidedVertically = d5 != d8;
         onGround = isCollidedVertically && d5 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag = false;
         }

         int n4 = C_45510667.m_80489169(d);
         int n5 = C_45510667.m_80489169(d2 - 0.2F);
         int n6 = C_45510667.m_80489169(d3);
         C_32594356 pos = new C_32594356(n4, n5, n6);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d10 != d7) {
            d4 = 0.0;
         }

         if (d11 != d9) {
            d6 = 0.0;
         }

         if (d5 != d8) {
            if (block instanceof C_35870192) {
               if (entity.m_40164672()) {
                  d5 = 0.0;
               } else if (d5 < 0.0) {
                  d5 = -d5;
               }
            } else {
               d5 = 0.0;
            }
         }

         if (entity.f_94306729.f_50876584
            && (
               !entity.f_94306729.m_09893682(new C_32594356((int)d, 0, (int)d3))
                  || !entity.f_94306729.m_41814513(new C_32594356((int)d, 0, (int)d3)).m_78175674()
            )) {
            if (d2 > 0.0) {
               d5 = -0.1;
            } else {
               d5 = 0.0;
            }
         } else {
            d5 -= 0.08;
         }

         d5 *= 0.98F;
         d4 *= f5;
         d6 *= f5;
         list.add(new C_94584382(d, d2, d3));
      }

      return list;
   }

   private static C_94584382 simulateFromPrevServerPos(C_74425583 entity, int n, int n2, int n3) {
      double predictedPosX = entity.predictedPosX;
      double predictedPosY = entity.predictedPosY;
      double predictedPosZ = entity.predictedPosZ;
      double d = C_45510667.m_07556073((entity.predictedPosX - entity.trackedPosX) / 2.0, -10.0, 10.0);
      double d2 = C_45510667.m_07556073((entity.predictedPosY - entity.trackedPosY) / 2.0, -10.0, 10.0);
      double d3 = C_45510667.m_07556073((entity.predictedPosZ - entity.trackedPosZ) / 2.0, -10.0, 10.0);
      boolean onGround = entity.f_47825615;
      float f = n2;
      float f2 = n;
      float f3 = entity.f_89295741 / 2.0F;
      C_82690114 box = new C_82690114(
         predictedPosX - f3, predictedPosY, predictedPosZ - f3, predictedPosX + f3, predictedPosY + entity.f_80245663, predictedPosZ + f3
      );
      C_82690114 box2 = new C_82690114(box.f_87518512, box.f_80314167, box.f_85940458, box.f_89130367, box.f_98553650, box.f_24562106);
      boolean isCollidedHorizontally = entity.f_76585361;
      boolean isCollidedVertically = entity.f_09676126;
      entity.m_27780286();

      for (int i = 0; i < n3; i++) {
         f = n2;
         f2 = n;
         if (entity instanceof C_40996800 && ((C_40996800)entity).m_14571956() && !entity.m_38054694()) {
            f *= 0.2F;
            f2 *= 0.2F;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(d) < motionZeroThreshold) {
            d = 0.0;
         }

         if (Math.abs(d2) < motionZeroThreshold) {
            d2 = 0.0;
         }

         if (Math.abs(d3) < motionZeroThreshold) {
            d3 = 0.0;
         }

         f *= 0.98F;
         f2 *= 0.98F;
         float f4 = 0.91F;
         if (onGround) {
            f4 = entity.f_94306729
                  .m_77852500(
                     new C_32594356(C_45510667.m_80489169(predictedPosX), C_45510667.m_80489169(predictedPosY) - 1, C_45510667.m_80489169(predictedPosZ))
                  )
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         float f5 = 0.16277136F / (f4 * f4 * f4);
         float f6;
         if (onGround) {
            f6 = entity.m_77759738() * f5;
         } else {
            f6 = entity.f_12506421;
         }

         float f7 = f * f + f2 * f2;
         if (f7 >= 1.0E-4F) {
            f7 = C_45510667.m_51290972(f7);
            if (f7 < 1.0F) {
               f7 = 1.0F;
            }

            f7 = f6 / f7;
            f *= f7;
            f2 *= f7;
            float f8 = C_45510667.m_61414107(entity.f_28781883 * (float) Math.PI / 180.0F);
            float f9 = C_45510667.m_64246150(entity.f_28781883 * (float) Math.PI / 180.0F);
            d += f * f9 - f2 * f8;
            d3 += f2 * f9 + f * f8;
         }

         f4 = 0.91F;
         if (onGround) {
            f4 = mc.f_26407825
                  .m_77852500(
                     new C_32594356(C_45510667.m_80489169(predictedPosX), C_45510667.m_80489169(predictedPosY) - 1, C_45510667.m_80489169(predictedPosZ))
                  )
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         double d4 = d;
         double d5 = d2;
         double d6 = d3;
         double d7 = d;
         double d8 = d3;
         if (d > 100.0 || d2 > 100.0 || d3 > 100.0) {
            return new C_94584382(predictedPosX, predictedPosY, predictedPosZ);
         }

         boolean isSneaking = entity.m_40164672();
         if (entity.f_47825615 && isSneaking) {
            double d9;
            for (d9 = 0.05; d4 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d4, -1.0, 0.0)).isEmpty(); d7 = d4) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }
            }

            for (; d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_64578311(d4, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }
         }

         List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_92810883(d4, d2, d6));
         C_82690114 box3 = box2;

         for (C_82690114 box4 : list) {
            d5 = box4.m_08070438(box2, d5);
         }

         box2 = box2.m_64578311(0.0, d5, 0.0);
         boolean flag2 = onGround || d2 != d5 && d2 < 0.0;

         for (C_82690114 box5 : list) {
            d4 = box5.m_02398608(box2, d4);
         }

         box2 = box2.m_64578311(d4, 0.0, 0.0);

         for (C_82690114 box6 : list) {
            d6 = box6.m_03668526(box2, d6);
         }

         box2 = box2.m_64578311(0.0, 0.0, d6);
         if (entity.f_02077150 > 0.0F && flag2 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            C_82690114 box7 = box2;
            d5 = entity.f_02077150;
            List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box3.m_92810883(d7, d5, d8));
            C_82690114 box8 = box3.m_92810883(d7, 0.0, d8);
            double d13 = d5;

            for (C_82690114 box9 : list2) {
               d13 = box9.m_08070438(box8, d13);
            }

            C_82690114 box10 = box3.m_64578311(0.0, d13, 0.0);
            double d14 = d7;

            for (C_82690114 box11 : list2) {
               d14 = box11.m_02398608(box10, d14);
            }

            box10 = box10.m_64578311(d14, 0.0, 0.0);
            double d15 = d8;

            for (C_82690114 box12 : list2) {
               d15 = box12.m_03668526(box10, d15);
            }

            box10 = box10.m_64578311(0.0, 0.0, d15);
            C_82690114 box13 = box3;
            double d16 = d5;

            for (C_82690114 box14 : list2) {
               d16 = box14.m_08070438(box13, d16);
            }

            box13 = box13.m_64578311(0.0, d16, 0.0);
            double d17 = d7;

            for (C_82690114 box15 : list2) {
               d17 = box15.m_02398608(box13, d17);
            }

            box13 = box13.m_64578311(d17, 0.0, 0.0);
            double d18 = d8;

            for (C_82690114 box16 : list2) {
               d18 = box16.m_03668526(box13, d18);
            }

            box13 = box13.m_64578311(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box2 = box10;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box2 = box13;
            }

            for (C_82690114 box17 : list2) {
               d5 = box17.m_08070438(box2, d5);
            }

            box2 = box2.m_64578311(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box2 = box7;
            }
         }

         predictedPosX = (box2.f_87518512 + box2.f_89130367) / 2.0;
         predictedPosY = box2.f_80314167;
         predictedPosZ = (box2.f_85940458 + box2.f_24562106) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = d2 != d5;
         onGround = isCollidedVertically && d2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag = false;
         }

         int n4 = C_45510667.m_80489169(predictedPosX);
         int n5 = C_45510667.m_80489169(predictedPosY - 0.2F);
         int n6 = C_45510667.m_80489169(predictedPosZ);
         C_32594356 pos = new C_32594356(n4, n5, n6);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d7 != d4) {
            d = 0.0;
         }

         if (d8 != d6) {
            d3 = 0.0;
         }

         if (d2 != d5) {
            if (block instanceof C_35870192) {
               if (entity.m_40164672()) {
                  d2 = 0.0;
               } else if (d2 < 0.0) {
                  d2 = -d2;
               }
            } else {
               d2 = 0.0;
            }
         }

         if (entity.f_94306729.f_50876584
            && (
               !entity.f_94306729.m_09893682(new C_32594356((int)predictedPosX, 0, (int)predictedPosZ))
                  || !entity.f_94306729.m_41814513(new C_32594356((int)predictedPosX, 0, (int)predictedPosZ)).m_78175674()
            )) {
            if (predictedPosY > 0.0) {
               d2 = -0.1;
            } else {
               d2 = 0.0;
            }
         } else {
            d2 -= 0.08;
         }

         d2 *= 0.98F;
         d *= f4;
         d3 *= f4;
      }

      return new C_94584382(predictedPosX, predictedPosY, predictedPosZ);
   }
}
