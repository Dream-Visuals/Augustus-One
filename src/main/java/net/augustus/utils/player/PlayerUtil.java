package net.augustus.utils.player;

import de.florianmichael.dietrichevents2.StateTypes;
import fr.augustusfabric.compat.Ctors;
import java.util.ArrayList;
import java.util.List;
import net.augustus.events.AttackSlowdownStage;
import net.augustus.events.EventAttackSlowdown;
import net.augustus.events.EventMove;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventSlowDown;
import net.augustus.events.EventStep;
import net.augustus.events.MoveEventType;
import net.augustus.events.MoveInputStage;
import net.augustus.events.listeners.AttackSlowdownListener;
import net.augustus.events.listeners.MoveListener;
import net.augustus.events.listeners.SlowDownListener;
import net.augustus.events.listeners.StepListener;
import net.augustus.settings.StringValue;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.simulation.EntityMovementPredictor;
import net.augustus.utils.simulation.PlayerInputPredictor;
import net.augustus.utils.simulation.PlayerTickSnapshot;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_19120995;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_23060071;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_35870192;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_82850287;
import net.minecraft.unmapped.C_83334639;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_89914243;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_95106612;
import net.minecraft.unmapped.C_97987537;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_20099658.C_80598010;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class PlayerUtil implements MC {
   public static final double[] JUMP_Y_OFFSETS = new double[]{
      0.42F,
      0.7531999805212015,
      1.001335979112147,
      1.1661092609382138,
      1.249187078744681,
      1.249187078744681,
      1.1707870772188018,
      1.0155550727021998,
      0.7850277037892361,
      0.48071087633169185,
      0.10408037809303661
   };

   public static boolean hasPotionEffect(C_26934808 potion) {
      return mc.f_28396371.m_71815087(potion) != null;
   }

   public static boolean canPlaceHeldItemAtMouseOver(C_88708284 stack) {
      if (mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_13890456) {
         C_32594356 blockPos = mc.f_81460813.m_76126067();
         C_94584382 hitVec = mc.f_81460813.f_94083482;
         if (canPlaceBlockAt(stack, blockPos, mc.f_81460813.f_72698539, hitVec)) {
            return true;
         }
      }

      return false;
   }

   public static double[] predictTargetPosition(C_74425583 entity, int n) {
      if (EntityMovementPredictor.hasInvalidPositionHistory(entity)) {
         return new double[]{
            entity.f_78826675,
            entity.f_31030949,
            entity.f_97691941,
            entity.f_09368719,
            entity.f_93723721,
            entity.f_84066837,
            entity.f_24826402,
            entity.f_35148123,
            entity.f_21201587,
            entity.f_47825615 ? 1.0 : 0.0
         };
      } else {
         double d = C_45510667.m_07556073(entity.realPosX - entity.predictedPosX, -20.0, 20.0);
         double d2 = C_45510667.m_07556073(entity.realPosY - entity.predictedPosY, -20.0, 20.0);
         double d3 = C_45510667.m_07556073(entity.realPosZ - entity.predictedPosZ, -20.0, 20.0);
         double realPosX = entity.realPosX;
         double realPosY = entity.realPosY;
         double realPosZ = entity.realPosZ;
         double predictedPosX = entity.predictedPosX;
         double predictedPosY = entity.predictedPosY;
         double predictedPosZ = entity.predictedPosZ;
         float f = entity.f_89295741 / 2.0F;
         C_82690114 box = new C_82690114(realPosX - f, realPosY, realPosZ - f, realPosX + f, realPosY + entity.f_80245663, realPosZ + f);
         boolean onGround = entity.f_47825615;
         boolean isCollidedHorizontally = entity.f_76585361;
         boolean isCollidedVertically = entity.f_09676126;
         if (entity.f_41909716 < 20) {
            return new double[]{realPosX, realPosY, realPosZ, predictedPosX, predictedPosY, predictedPosZ, d, d3, d2, onGround ? 1.0 : 0.0};
         } else {
            for (int i = 0; i <= n; i++) {
               predictedPosX = realPosX;
               predictedPosY = realPosY;
               predictedPosZ = realPosZ;
               d = entity.realPosX - entity.predictedPosX;
               d2 = entity.realPosY - entity.predictedPosY;
               double d4 = d;
               double d5 = entity.rotationPitchHead < 75.0F
                     && entity instanceof C_40996800
                     && ((C_40996800)entity).m_01577449() != null
                     && ((C_40996800)entity).m_01577449().m_23235460() instanceof C_71827890
                  ? 0.0
                  : d3;
               double d6 = d2;
               double d7 = d5;
               List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box.m_92810883(d, d5, d2));
               C_82690114 box2 = box;

               for (C_82690114 box3 : list) {
                  d5 = box3.m_08070438(box, d5);
               }

               box = box.m_64578311(0.0, d5, 0.0);
               boolean flag = onGround || d7 != d5 && d7 < 0.0;

               for (C_82690114 box4 : list) {
                  d4 = box4.m_02398608(box, d4);
               }

               box = box.m_64578311(d4, 0.0, 0.0);

               for (C_82690114 box5 : list) {
                  d6 = box5.m_03668526(box, d6);
               }

               box = box.m_64578311(0.0, 0.0, d6);
               if (entity.f_02077150 > 0.0F && flag && (d != d4 || d2 != d6)) {
                  double d8 = d4;
                  double d9 = d5;
                  double d10 = d6;
                  C_82690114 box6 = box;
                  d5 = entity.f_02077150;
                  List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_92810883(d, d5, d2));
                  C_82690114 box7 = box2.m_92810883(d, 0.0, d2);
                  double d11 = d5;

                  for (C_82690114 box8 : list2) {
                     d11 = box8.m_08070438(box7, d11);
                  }

                  C_82690114 box9 = box2.m_64578311(0.0, d11, 0.0);
                  double d12 = d;

                  for (C_82690114 box10 : list2) {
                     d12 = box10.m_02398608(box9, d12);
                  }

                  box9 = box9.m_64578311(d12, 0.0, 0.0);
                  double d13 = d2;

                  for (C_82690114 box11 : list2) {
                     d13 = box11.m_03668526(box9, d13);
                  }

                  box9 = box9.m_64578311(0.0, 0.0, d13);
                  C_82690114 box12 = box2;
                  double d14 = d5;

                  for (C_82690114 box13 : list2) {
                     d14 = box13.m_08070438(box12, d14);
                  }

                  box12 = box12.m_64578311(0.0, d14, 0.0);
                  double d15 = d;

                  for (C_82690114 box14 : list2) {
                     d15 = box14.m_02398608(box12, d15);
                  }

                  box12 = box12.m_64578311(d15, 0.0, 0.0);
                  double d16 = d2;

                  for (C_82690114 box15 : list2) {
                     d16 = box15.m_03668526(box12, d16);
                  }

                  box12 = box12.m_64578311(0.0, 0.0, d16);
                  if (d12 * d12 + d13 * d13 > d15 * d15 + d16 * d16) {
                     d4 = d12;
                     d6 = d13;
                     d5 = -d11;
                     box = box9;
                  } else {
                     d4 = d15;
                     d6 = d16;
                     d5 = -d14;
                     box = box12;
                  }

                  for (C_82690114 box16 : list2) {
                     d5 = box16.m_08070438(box, d5);
                  }

                  box = box.m_64578311(0.0, d5, 0.0);
                  if (d8 * d8 + d10 * d10 >= d4 * d4 + d6 * d6) {
                     d4 = d8;
                     d5 = d9;
                     d6 = d10;
                     box = box6;
                  }
               }

               realPosX = (box.f_87518512 + box.f_89130367) / 2.0;
               realPosY = box.f_80314167;
               realPosZ = (box.f_85940458 + box.f_24562106) / 2.0;
               isCollidedHorizontally = d != d4 || d2 != d6;
               isCollidedVertically = d7 != d5;
               onGround = isCollidedVertically && d7 < 0.0;
               if (!isCollidedHorizontally && !isCollidedVertically) {
                  boolean flag2 = false;
               } else {
                  boolean flag3 = true;
               }

               int n2 = C_45510667.m_80489169(realPosX);
               int n3 = C_45510667.m_80489169(realPosY - 0.2F);
               int n4 = C_45510667.m_80489169(realPosZ);
               C_32594356 pos = new C_32594356(n2, n3, n4);
               C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
               if (block.m_80029306() == C_89604096.f_74758574) {
                  C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
                  if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
                     block = block2;
                     pos = pos.m_23145905();
                  }
               }

               if (d != d4) {
                  d = 0.0;
               }

               if (d2 != d6) {
                  d2 = 0.0;
               }

               if (d7 != d5) {
                  if (block instanceof C_35870192) {
                     if (entity.m_40164672()) {
                        d3 = 0.0;
                     } else if (d3 < 0.0) {
                        d3 = -d3;
                     }
                  } else {
                     d3 = 0.0;
                  }
               }

               if (mc.f_26407825.f_50876584
                  && (
                     !mc.f_26407825.m_09893682(new C_32594356((int)realPosX, 0, (int)realPosZ))
                        || !mc.f_26407825.m_41814513(new C_32594356((int)realPosX, 0, (int)realPosZ)).m_78175674()
                  )) {
                  if (realPosY > 0.0) {
                     d3 = -0.1;
                  } else {
                     d3 = 0.0;
                  }
               } else {
                  d3 -= 0.08;
               }

               d3 *= 0.98F;
            }

            return new double[]{realPosX, realPosY, realPosZ, predictedPosX, predictedPosY, predictedPosZ, d, d3, d2, onGround ? 1.0 : 0.0};
         }
      }
   }

   public static double[] predictPlayerWithInputArrays(int n, C_57778754 player, float[] floats, float[] floats2) {
      double posZ = player.f_97691941;
      double posY = player.f_31030949;
      return predictPlayerWithInputArrays(n, player, player.f_78826675, posY, posZ, floats, floats2);
   }

   public static boolean willEntityLandOnGround(C_74425583 entity, int n) {
      double d = entity.f_78826675 - entity.f_09368719;
      double d2 = entity.f_97691941 - entity.f_84066837;
      double d3 = entity.f_31030949 - entity.f_93723721;
      C_82690114 entityBoundingBox = entity.m_41837471();
      C_82690114 box = new C_82690114(
         entityBoundingBox.f_87518512,
         entityBoundingBox.f_80314167,
         entityBoundingBox.f_85940458,
         entityBoundingBox.f_89130367,
         entityBoundingBox.f_98553650,
         entityBoundingBox.f_24562106
      );
      boolean onGround = entity.f_47825615;
      boolean isCollidedHorizontally = entity.f_76585361;
      boolean isCollidedVertically = entity.f_09676126;
      double newPosX = entity.f_50328601;
      double newPosY = entity.f_76898687;
      double newPosZ = entity.f_20716028;
      if (entity instanceof C_54810664) {
         C_54810664 entityOtherPlayerMP = (C_54810664)entity;
         newPosX = entityOtherPlayerMP.f_13718234;
         newPosY = entityOtherPlayerMP.f_98729689;
         newPosZ = entityOtherPlayerMP.f_25686687;
      }

      for (int i = 0; i <= n; i++) {
         d = entity.f_78826675 - entity.f_09368719;
         d2 = entity.f_97691941 - entity.f_84066837;
         double d4 = d;
         double d5 = entity.rotationPitchHead < 75.0F
               && entity instanceof C_40996800
               && ((C_40996800)entity).m_01577449() != null
               && ((C_40996800)entity).m_01577449().m_23235460() instanceof C_71827890
            ? 0.0
            : d3;
         double d6 = d2;
         double d7 = d5;
         if (Math.abs(d) > 10.0 || Math.abs(d5) > 10.0 || Math.abs(d2) > 10.0) {
            return true;
         }

         List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box.m_92810883(d, d5, d2));
         C_82690114 box2 = box;

         for (C_82690114 box3 : list) {
            d5 = box3.m_08070438(box, d5);
         }

         box = box.m_64578311(0.0, d5, 0.0);
         boolean flag = onGround || d7 != d5 && d7 < 0.0;

         for (C_82690114 box4 : list) {
            d4 = box4.m_02398608(box, d4);
         }

         box = box.m_64578311(d4, 0.0, 0.0);

         for (C_82690114 box5 : list) {
            d6 = box5.m_03668526(box, d6);
         }

         box = box.m_64578311(0.0, 0.0, d6);
         if (entity.f_02077150 > 0.0F && flag && (d != d4 || d2 != d6)) {
            double d8 = d4;
            double d9 = d5;
            double d10 = d6;
            C_82690114 box6 = box;
            d5 = entity.f_02077150;
            List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_92810883(d, d5, d2));
            C_82690114 box7 = box2.m_92810883(d, 0.0, d2);
            double d11 = d5;

            for (C_82690114 box8 : list2) {
               d11 = box8.m_08070438(box7, d11);
            }

            C_82690114 box9 = box2.m_64578311(0.0, d11, 0.0);
            double d12 = d;

            for (C_82690114 box10 : list2) {
               d12 = box10.m_02398608(box9, d12);
            }

            box9 = box9.m_64578311(d12, 0.0, 0.0);
            double d13 = d2;

            for (C_82690114 box11 : list2) {
               d13 = box11.m_03668526(box9, d13);
            }

            box9 = box9.m_64578311(0.0, 0.0, d13);
            C_82690114 box12 = box2;
            double d14 = d5;

            for (C_82690114 box13 : list2) {
               d14 = box13.m_08070438(box12, d14);
            }

            box12 = box12.m_64578311(0.0, d14, 0.0);
            double d15 = d;

            for (C_82690114 box14 : list2) {
               d15 = box14.m_02398608(box12, d15);
            }

            box12 = box12.m_64578311(d15, 0.0, 0.0);
            double d16 = d2;

            for (C_82690114 box15 : list2) {
               d16 = box15.m_03668526(box12, d16);
            }

            box12 = box12.m_64578311(0.0, 0.0, d16);
            if (d12 * d12 + d13 * d13 > d15 * d15 + d16 * d16) {
               d4 = d12;
               d6 = d13;
               d5 = -d11;
               box = box9;
            } else {
               d4 = d15;
               d6 = d16;
               d5 = -d14;
               box = box12;
            }

            for (C_82690114 box16 : list2) {
               d5 = box16.m_08070438(box, d5);
            }

            box = box.m_64578311(0.0, d5, 0.0);
            if (d8 * d8 + d10 * d10 >= d4 * d4 + d6 * d6) {
               d4 = d8;
               d5 = d9;
               d6 = d10;
               box = box6;
            }
         }

         newPosX = (box.f_87518512 + box.f_89130367) / 2.0;
         newPosY = box.f_80314167;
         newPosZ = (box.f_85940458 + box.f_24562106) / 2.0;
         isCollidedHorizontally = d != d4 || d2 != d6;
         isCollidedVertically = d7 != d5;
         onGround = isCollidedVertically && d7 < 0.0;
         if (onGround) {
            return true;
         }

         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag2 = false;
         }

         int n2 = C_45510667.m_80489169(newPosX);
         int n3 = C_45510667.m_80489169(newPosY - 0.2F);
         int n4 = C_45510667.m_80489169(newPosZ);
         C_32594356 pos = new C_32594356(n2, n3, n4);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d != d4) {
            d = 0.0;
         }

         if (d2 != d6) {
            d2 = 0.0;
         }

         if (d7 != d5) {
            if (block instanceof C_35870192) {
               if (entity.m_40164672()) {
                  d3 = 0.0;
               } else if (d3 < 0.0) {
                  d3 = -d3;
               }
            } else {
               d3 = 0.0;
            }
         }

         if (mc.f_26407825.f_50876584
            && (
               !mc.f_26407825.m_09893682(new C_32594356((int)newPosX, 0, (int)newPosZ))
                  || !mc.f_26407825.m_41814513(new C_32594356((int)newPosX, 0, (int)newPosZ)).m_78175674()
            )) {
            if (newPosY > 0.0) {
               d3 = -0.1;
            } else {
               d3 = 0.0;
            }
         } else {
            d3 -= 0.08;
         }

         d3 *= 0.98F;
      }

      return false;
   }

   public static double[] extrapolateEntityXZ(C_74425583 entity, int n) {
      double d = entity.f_59999765 - entity.f_78826675;
      double d2 = entity.f_88346412 - entity.f_97691941;
      double posX = entity.f_78826675;
      double posZ = entity.f_97691941;

      for (int i = 0; i <= n; i++) {
         posX -= d * i;
         posZ -= d2 * i;
      }

      return new double[]{posX, posZ};
   }

   public static boolean canPlaceBlockAt(C_88708284 stack, C_32594356 pos, C_28786548 facing, C_94584382 vec) {
      if (vec != null && pos != null && facing != null) {
         float f = (float)(vec.f_96140729 - pos.m_32364273());
         float f2 = (float)(vec.f_95060918 - pos.m_62825721());
         float f3 = (float)(vec.f_88390642 - pos.m_23514936());
         boolean flag = false;
         if (mc.f_26407825.m_03846112().m_17500029(pos)
            && (pos.m_62825721() != 255 || facing != C_28786548.f_59813843)
            && (pos.m_62825721() != 0 || facing != C_28786548.f_49145803)) {
            if (mc.f_17639899.m_01999747() != C_36868821.f_11460060) {
               C_15815210 blockState = mc.f_26407825.m_77852500(pos);
               if ((!mc.f_28396371.m_40164672() || mc.f_28396371.m_68650840() == null)
                  && blockState.m_41958956().canBlockBeActivated(mc.f_26407825, pos, blockState, mc.f_28396371, facing, f, f2, f3)) {
                  flag = true;
               }

               if (!flag
                  && stack != null
                  && stack.m_23235460() instanceof C_71827890
                  && !((C_71827890)stack.m_23235460()).m_65420170(mc.f_26407825, pos, facing, mc.f_28396371, stack)) {
                  return false;
               }
            }

            return stack != null && !flag && mc.f_28396371.m_99627833(pos, facing, stack);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static double[] predictPlayerPosition(int n, C_57778754 player, float f, boolean flag) {
      double posX = player.f_78826675;
      double posY = player.f_31030949;
      double posZ = player.f_97691941;
      EventMoveInput event = new EventMoveInput(
         mc.f_28396371.f_92990329.f_54482307,
         mc.f_28396371.f_92990329.f_81168741,
         mc.f_28396371.f_92990329.f_92317429,
         mc.f_28396371.f_92990329.f_28813338,
         MoveInputStage.PRE
      );
      return predictPlayerPosition(n, player, posX, posY, posZ, f, event, flag);
   }

   public static C_94584382 predictNextTickWithAttack(boolean flag, C_42232651 entity, float f) {
      return predictNextTickWithAttack(flag, entity, -1337.0, f);
   }

   public static double[] predictPlayerPosition(int n, C_57778754 player, double d, double d2, double d3, float f, EventMoveInput event, boolean flag) {
      double motionX = player.f_24826402;
      double motionY = player.f_35148123;
      double motionZ = player.f_21201587;
      boolean isJump = event.isJump();
      double prevPosX = player.f_59999765;
      double prevPosY = player.f_90348373;
      double prevPosZ = player.f_88346412;
      int jumpTicks = player.getJumpTicks();
      boolean onGround = player.f_47825615;
      float moveStrafe = event.getMoveStrafe();
      float moveForward = event.getMoveForward();
      C_82690114 entityBoundingBox = player.m_41837471();
      C_82690114 box = new C_82690114(
         entityBoundingBox.f_87518512,
         entityBoundingBox.f_80314167,
         entityBoundingBox.f_85940458,
         entityBoundingBox.f_89130367,
         entityBoundingBox.f_98553650,
         entityBoundingBox.f_24562106
      );
      boolean isCollidedHorizontally = player.f_76585361;
      boolean isCollidedVertically = player.f_09676126;
      boolean isSprinting = player.m_27780286();
      float fallDistance = player.f_80036488;

      for (int i = 0; i <= n; i++) {
         prevPosX = d;
         prevPosY = d2;
         prevPosZ = d3;
         moveStrafe = event.getMoveStrafe();
         moveForward = event.getMoveForward();
         EventSlowDown event2 = SlowDownListener.onSlowDown(0.2F, 0.2F);
         if (player.m_14571956() && !player.m_38054694()) {
            moveStrafe *= event2.getStrafeMultiplier();
            moveForward *= event2.getForwardMultiplier();
         }

         if (jumpTicks > 0) {
            jumpTicks--;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(motionX) < motionZeroThreshold) {
            motionX = 0.0;
         }

         if (Math.abs(motionY) < motionZeroThreshold) {
            motionY = 0.0;
         }

         if (Math.abs(motionZ) < motionZeroThreshold) {
            motionZ = 0.0;
         }

         if (isJump) {
            if (onGround && jumpTicks == 0) {
               motionY = player.m_59322099();
               if (player.m_27258118(C_26934808.f_92758341)) {
                  motionY += (player.m_71815087(C_26934808.f_92758341).m_93377630() + 1) * 0.1F;
               }

               if (isSprinting) {
                  float f2 = f * (float) (Math.PI / 180.0);
                  motionX -= C_45510667.m_61414107(f2) * 0.2F;
                  motionZ += C_45510667.m_64246150(f2) * 0.2F;
               }

               jumpTicks = 10;
            }
         } else {
            jumpTicks = 0;
         }

         moveStrafe *= 0.98F;
         moveForward *= 0.98F;
         float f3 = 0.91F;
         if (onGround) {
            f3 = player.f_94306729.m_77852500(new C_32594356(C_45510667.m_80489169(d), C_45510667.m_80489169(d2) - 1, C_45510667.m_80489169(d3))).m_41958956().f_87235200
               * 0.91F;
         }

         float f4 = 0.16277136F / (f3 * f3 * f3);
         float f5;
         if (onGround) {
            f5 = player.m_77759738() * f4;
         } else {
            f5 = player.f_12506421;
         }

         EventMove event3 = MoveListener.onMove(f, moveForward, moveStrafe, f5, MoveEventType.MOVE_FLYING);
         float f6 = moveStrafe * moveStrafe + moveForward * moveForward;
         if (f6 >= 1.0E-4F) {
            f6 = C_45510667.m_51290972(f6);
            if (f6 < 1.0F) {
               f6 = 1.0F;
            }

            f6 = f5 / f6;
            moveStrafe *= f6;
            moveForward *= f6;
            float f7 = C_45510667.m_61414107(event3.getYaw() * (float) Math.PI / 180.0F);
            float f8 = C_45510667.m_64246150(event3.getYaw() * (float) Math.PI / 180.0F);
            motionX += moveStrafe * f8 - moveForward * f7;
            motionZ += moveForward * f8 + moveStrafe * f7;
         }

         f3 = 0.91F;
         if (onGround) {
            f3 = mc.f_26407825.m_77852500(new C_32594356(C_45510667.m_80489169(d), C_45510667.m_80489169(d2) - 1, C_45510667.m_80489169(d3))).m_41958956().f_87235200
               * 0.91F;
         }

         double d4 = motionX;
         double d5 = motionY;
         double d6 = motionZ;
         double d7 = motionX;
         double d8 = motionZ;
         boolean flag2 = player.m_40164672() && !flag;
         if (onGround && flag2) {
            double d9;
            for (d9 = 0.05; d4 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(d4, -1.0, 0.0)).isEmpty(); d7 = d4) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }
            }

            for (; d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(d4, -1.0, d6)).isEmpty(); d8 = d6) {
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

         List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_92810883(d4, motionY, d6));
         C_82690114 box2 = box;

         for (C_82690114 box3 : list) {
            d5 = box3.m_08070438(box, d5);
         }

         box = box.m_64578311(0.0, d5, 0.0);
         boolean flag4 = onGround || motionY != d5 && motionY < 0.0;

         for (C_82690114 box4 : list) {
            d4 = box4.m_02398608(box, d4);
         }

         box = box.m_64578311(d4, 0.0, 0.0);

         for (C_82690114 box5 : list) {
            d6 = box5.m_03668526(box, d6);
         }

         box = box.m_64578311(0.0, 0.0, d6);
         EventStep event4 = StepListener.onStep(player.f_02077150, StateTypes.PRE);
         if (event4.getStepHeight() > 0.0F && flag4 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            C_82690114 box6 = box;
            d5 = event4.getStepHeight();
            List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(player, box2.m_92810883(d7, d5, d8));
            C_82690114 box7 = box2.m_92810883(d7, 0.0, d8);
            double d13 = d5;

            for (C_82690114 box8 : list2) {
               d13 = box8.m_08070438(box7, d13);
            }

            C_82690114 box9 = box2.m_64578311(0.0, d13, 0.0);
            double d14 = d7;

            for (C_82690114 box10 : list2) {
               d14 = box10.m_02398608(box9, d14);
            }

            box9 = box9.m_64578311(d14, 0.0, 0.0);
            double d15 = d8;

            for (C_82690114 box11 : list2) {
               d15 = box11.m_03668526(box9, d15);
            }

            box9 = box9.m_64578311(0.0, 0.0, d15);
            C_82690114 box12 = box2;
            double d16 = d5;

            for (C_82690114 box13 : list2) {
               d16 = box13.m_08070438(box12, d16);
            }

            box12 = box12.m_64578311(0.0, d16, 0.0);
            double d17 = d7;

            for (C_82690114 box14 : list2) {
               d17 = box14.m_02398608(box12, d17);
            }

            box12 = box12.m_64578311(d17, 0.0, 0.0);
            double d18 = d8;

            for (C_82690114 box15 : list2) {
               d18 = box15.m_03668526(box12, d18);
            }

            box12 = box12.m_64578311(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box = box9;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box = box12;
            }

            for (C_82690114 box16 : list2) {
               d5 = box16.m_08070438(box, d5);
            }

            box = box.m_64578311(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box = box6;
            }
         }

         d = (box.f_87518512 + box.f_89130367) / 2.0;
         d2 = box.f_80314167;
         d3 = (box.f_85940458 + box.f_24562106) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = motionY != d5;
         onGround = isCollidedVertically && motionY < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag3 = false;
         }

         int n2 = C_45510667.m_80489169(d);
         int n3 = C_45510667.m_80489169(d2 - 0.2F);
         int n4 = C_45510667.m_80489169(d3);
         C_32594356 pos = new C_32594356(n2, n3, n4);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (onGround) {
            if (fallDistance > 0.0F) {
               fallDistance = 0.0F;
            }
         } else if (d5 < 0.0) {
            fallDistance = (float)(fallDistance - d5);
         }

         if (d7 != d4) {
            motionX = 0.0;
         }

         if (d8 != d6) {
            motionZ = 0.0;
         }

         if (motionY != d5) {
            if (block instanceof C_35870192) {
               if (player.m_40164672()) {
                  motionY = 0.0;
               } else if (motionY < 0.0) {
                  motionY = -motionY;
               }
            } else {
               motionY = 0.0;
            }
         }

         if (player.f_94306729.f_50876584
            && (
               !player.f_94306729.m_09893682(new C_32594356((int)d, 0, (int)d3))
                  || !player.f_94306729.m_41814513(new C_32594356((int)d, 0, (int)d3)).m_78175674()
            )) {
            if (d2 > 0.0) {
               motionY = -0.1;
            } else {
               motionY = 0.0;
            }
         } else {
            motionY -= 0.08;
         }

         motionY *= 0.98F;
         motionX *= f3;
         motionZ *= f3;
      }

      return new double[]{
         d, d2, d3, prevPosX, prevPosY, prevPosZ, motionX, motionY, motionZ, onGround ? 1.0 : 0.0, isCollidedHorizontally ? 1.0 : 0.0, fallDistance
      };
   }

   public static double[] predictPlayerPosition(int n, C_57778754 player) {
      return predictPlayerPosition(n, player, player.f_80130373, false);
   }

   public static void triggerJumpStat() {
      mc.f_28396371.m_54509024(C_95106612.f_91671218);
      mc.f_28396371.f_91403686 = true;
   }

   public static double[] predictPlayerWithInputArrays(int n, C_57778754 player, double d, double d2, double d3, float[] floats, float[] floats2) {
      double motionX = player.f_24826402;
      double motionY = player.f_35148123;
      double motionZ = player.f_21201587;
      boolean jumping = player.f_69621501;
      double prevPosX = player.f_59999765;
      double prevPosY = player.f_90348373;
      double prevPosZ = player.f_88346412;
      int jumpTicks = player.getJumpTicks();
      boolean onGround = player.f_47825615;
      float moveStrafe = player.f_92990329.f_54482307;
      float moveForward = player.f_92990329.f_81168741;
      C_82690114 entityBoundingBox = player.m_41837471();
      C_82690114 box = new C_82690114(
         entityBoundingBox.f_87518512,
         entityBoundingBox.f_80314167,
         entityBoundingBox.f_85940458,
         entityBoundingBox.f_89130367,
         entityBoundingBox.f_98553650,
         entityBoundingBox.f_24562106
      );
      boolean isCollidedHorizontally = player.f_76585361;
      boolean isCollidedVertically = player.f_09676126;
      boolean isSprinting = player.m_27780286();

      for (int i = 0; i <= n; i++) {
         prevPosX = d;
         prevPosY = d2;
         prevPosZ = d3;
         moveStrafe = floats2[i];
         moveForward = floats[i];
         EventSlowDown event = SlowDownListener.onSlowDown(0.2F, 0.2F);
         if (player.m_14571956() && !player.m_38054694()) {
            moveStrafe *= event.getStrafeMultiplier();
            moveForward *= event.getForwardMultiplier();
         }

         if (jumpTicks > 0) {
            jumpTicks--;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(motionX) < motionZeroThreshold) {
            motionX = 0.0;
         }

         if (Math.abs(motionY) < motionZeroThreshold) {
            motionY = 0.0;
         }

         if (Math.abs(motionZ) < motionZeroThreshold) {
            motionZ = 0.0;
         }

         if (jumping) {
            if (onGround && jumpTicks == 0) {
               motionY = player.m_59322099();
               if (player.m_27258118(C_26934808.f_92758341)) {
                  motionY += (player.m_71815087(C_26934808.f_92758341).m_93377630() + 1) * 0.1F;
               }

               if (isSprinting) {
                  float f = player.f_80130373 * (float) (Math.PI / 180.0);
                  motionX -= C_45510667.m_61414107(f) * 0.2F;
                  motionZ += C_45510667.m_64246150(f) * 0.2F;
               }

               jumpTicks = 10;
            }
         } else {
            jumpTicks = 0;
         }

         moveStrafe *= 0.98F;
         moveForward *= 0.98F;
         float f2 = 0.91F;
         if (onGround) {
            f2 = player.f_94306729.m_77852500(new C_32594356(C_45510667.m_80489169(d), C_45510667.m_80489169(d2) - 1, C_45510667.m_80489169(d3))).m_41958956().f_87235200
               * 0.91F;
         }

         float f3 = 0.16277136F / (f2 * f2 * f2);
         float f4;
         if (onGround) {
            f4 = player.m_77759738() * f3;
         } else {
            f4 = player.f_12506421;
         }

         EventMove event2 = MoveListener.onMove(player.f_80130373, moveForward, moveStrafe, f4, MoveEventType.MOVE_FLYING);
         float f5 = moveStrafe * moveStrafe + moveForward * moveForward;
         if (f5 >= 1.0E-4F) {
            f5 = C_45510667.m_51290972(f5);
            if (f5 < 1.0F) {
               f5 = 1.0F;
            }

            f5 = f4 / f5;
            moveStrafe *= f5;
            moveForward *= f5;
            float f6 = C_45510667.m_61414107(event2.getYaw() * (float) Math.PI / 180.0F);
            float f7 = C_45510667.m_64246150(event2.getYaw() * (float) Math.PI / 180.0F);
            motionX += moveStrafe * f7 - moveForward * f6;
            motionZ += moveForward * f7 + moveStrafe * f6;
         }

         f2 = 0.91F;
         if (onGround) {
            f2 = mc.f_26407825.m_77852500(new C_32594356(C_45510667.m_80489169(d), C_45510667.m_80489169(d2) - 1, C_45510667.m_80489169(d3))).m_41958956().f_87235200
               * 0.91F;
         }

         double d4 = motionX;
         double d5 = motionY;
         double d6 = motionZ;
         double d7 = motionX;
         double d8 = motionZ;
         boolean isSneaking = player.m_40164672();
         if (player.f_47825615 && isSneaking) {
            double d9;
            for (d9 = 0.05; d4 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(d4, -1.0, 0.0)).isEmpty(); d7 = d4) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }
            }

            for (; d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(d4, -1.0, d6)).isEmpty(); d8 = d6) {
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

         List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_92810883(d4, motionY, d6));
         C_82690114 box2 = box;

         for (C_82690114 box3 : list) {
            d5 = box3.m_08070438(box, d5);
         }

         box = box.m_64578311(0.0, d5, 0.0);
         boolean flag2 = onGround || motionY != d5 && motionY < 0.0;

         for (C_82690114 box4 : list) {
            d4 = box4.m_02398608(box, d4);
         }

         box = box.m_64578311(d4, 0.0, 0.0);

         for (C_82690114 box5 : list) {
            d6 = box5.m_03668526(box, d6);
         }

         box = box.m_64578311(0.0, 0.0, d6);
         EventStep event3 = StepListener.onStep(player.f_02077150, StateTypes.PRE);
         if (event3.getStepHeight() > 0.0F && flag2 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            C_82690114 box6 = box;
            d5 = event3.getStepHeight();
            List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(player, box2.m_92810883(d7, d5, d8));
            C_82690114 box7 = box2.m_92810883(d7, 0.0, d8);
            double d13 = d5;

            for (C_82690114 box8 : list2) {
               d13 = box8.m_08070438(box7, d13);
            }

            C_82690114 box9 = box2.m_64578311(0.0, d13, 0.0);
            double d14 = d7;

            for (C_82690114 box10 : list2) {
               d14 = box10.m_02398608(box9, d14);
            }

            box9 = box9.m_64578311(d14, 0.0, 0.0);
            double d15 = d8;

            for (C_82690114 box11 : list2) {
               d15 = box11.m_03668526(box9, d15);
            }

            box9 = box9.m_64578311(0.0, 0.0, d15);
            C_82690114 box12 = box2;
            double d16 = d5;

            for (C_82690114 box13 : list2) {
               d16 = box13.m_08070438(box12, d16);
            }

            box12 = box12.m_64578311(0.0, d16, 0.0);
            double d17 = d7;

            for (C_82690114 box14 : list2) {
               d17 = box14.m_02398608(box12, d17);
            }

            box12 = box12.m_64578311(d17, 0.0, 0.0);
            double d18 = d8;

            for (C_82690114 box15 : list2) {
               d18 = box15.m_03668526(box12, d18);
            }

            box12 = box12.m_64578311(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box = box9;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box = box12;
            }

            for (C_82690114 box16 : list2) {
               d5 = box16.m_08070438(box, d5);
            }

            box = box.m_64578311(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box = box6;
            }
         }

         d = (box.f_87518512 + box.f_89130367) / 2.0;
         d2 = box.f_80314167;
         d3 = (box.f_85940458 + box.f_24562106) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = motionY != d5;
         onGround = isCollidedVertically && motionY < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag = false;
         }

         int n2 = C_45510667.m_80489169(d);
         int n3 = C_45510667.m_80489169(d2 - 0.2F);
         int n4 = C_45510667.m_80489169(d3);
         C_32594356 pos = new C_32594356(n2, n3, n4);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d7 != d4) {
            motionX = 0.0;
         }

         if (d8 != d6) {
            motionZ = 0.0;
         }

         if (motionY != d5) {
            if (block instanceof C_35870192) {
               if (player.m_40164672()) {
                  motionY = 0.0;
               } else if (motionY < 0.0) {
                  motionY = -motionY;
               }
            } else {
               motionY = 0.0;
            }
         }

         if (player.f_94306729.f_50876584
            && (
               !player.f_94306729.m_09893682(new C_32594356((int)d, 0, (int)d3))
                  || !player.f_94306729.m_41814513(new C_32594356((int)d, 0, (int)d3)).m_78175674()
            )) {
            if (d2 > 0.0) {
               motionY = -0.1;
            } else {
               motionY = 0.0;
            }
         } else {
            motionY -= 0.08;
         }

         motionY *= 0.98F;
         motionX *= f2;
         motionZ *= f2;
      }

      return new double[]{d, d2, d3, prevPosX, prevPosY, prevPosZ, motionX, motionY, motionZ, onGround ? 1.0 : 0.0, isCollidedHorizontally ? 1.0 : 0.0};
   }

   public static double[] predictEntitySimplePosition(C_74425583 entity, int n) {
      double d = entity.f_78826675 - entity.f_09368719;
      double d2 = entity.f_97691941 - entity.f_84066837;
      double d3 = entity.f_31030949 - entity.f_93723721;
      C_82690114 entityBoundingBox = entity.m_41837471();
      C_82690114 box = new C_82690114(
         entityBoundingBox.f_87518512,
         entityBoundingBox.f_80314167,
         entityBoundingBox.f_85940458,
         entityBoundingBox.f_89130367,
         entityBoundingBox.f_98553650,
         entityBoundingBox.f_24562106
      );
      boolean onGround = entity.f_47825615;
      boolean isCollidedHorizontally = entity.f_76585361;
      boolean isCollidedVertically = entity.f_09676126;
      double newPosX = entity.f_50328601;
      double newPosY = entity.f_76898687;
      double newPosZ = entity.f_20716028;
      if (entity instanceof C_54810664) {
         C_54810664 entityOtherPlayerMP = (C_54810664)entity;
         newPosX = entityOtherPlayerMP.f_13718234;
         newPosY = entityOtherPlayerMP.f_98729689;
         newPosZ = entityOtherPlayerMP.f_25686687;
      }

      for (int i = 0; i <= n; i++) {
         d = entity.f_78826675 - entity.f_09368719;
         d2 = entity.f_97691941 - entity.f_84066837;
         double d4 = d;
         double d5 = entity.rotationPitchHead < 75.0F
               && entity instanceof C_40996800
               && ((C_40996800)entity).m_01577449() != null
               && ((C_40996800)entity).m_01577449().m_23235460() instanceof C_71827890
            ? 0.0
            : d3;
         double d6 = d2;
         double d7 = d5;
         if (d > 10.0 || d5 > 10.0 || d2 > 10.0) {
            return new double[]{newPosX, newPosY, newPosZ, d, d3, d2, onGround ? 1.0 : 0.0};
         }

         List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box.m_92810883(d, d5, d2));
         C_82690114 box2 = box;

         for (C_82690114 box3 : list) {
            d5 = box3.m_08070438(box, d5);
         }

         box = box.m_64578311(0.0, d5, 0.0);
         boolean flag = onGround || d7 != d5 && d7 < 0.0;

         for (C_82690114 box4 : list) {
            d4 = box4.m_02398608(box, d4);
         }

         box = box.m_64578311(d4, 0.0, 0.0);

         for (C_82690114 box5 : list) {
            d6 = box5.m_03668526(box, d6);
         }

         box = box.m_64578311(0.0, 0.0, d6);
         if (entity.f_02077150 > 0.0F && flag && (d != d4 || d2 != d6)) {
            double d8 = d4;
            double d9 = d5;
            double d10 = d6;
            C_82690114 box6 = box;
            d5 = entity.f_02077150;
            List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_92810883(d, d5, d2));
            C_82690114 box7 = box2.m_92810883(d, 0.0, d2);
            double d11 = d5;

            for (C_82690114 box8 : list2) {
               d11 = box8.m_08070438(box7, d11);
            }

            C_82690114 box9 = box2.m_64578311(0.0, d11, 0.0);
            double d12 = d;

            for (C_82690114 box10 : list2) {
               d12 = box10.m_02398608(box9, d12);
            }

            box9 = box9.m_64578311(d12, 0.0, 0.0);
            double d13 = d2;

            for (C_82690114 box11 : list2) {
               d13 = box11.m_03668526(box9, d13);
            }

            box9 = box9.m_64578311(0.0, 0.0, d13);
            C_82690114 box12 = box2;
            double d14 = d5;

            for (C_82690114 box13 : list2) {
               d14 = box13.m_08070438(box12, d14);
            }

            box12 = box12.m_64578311(0.0, d14, 0.0);
            double d15 = d;

            for (C_82690114 box14 : list2) {
               d15 = box14.m_02398608(box12, d15);
            }

            box12 = box12.m_64578311(d15, 0.0, 0.0);
            double d16 = d2;

            for (C_82690114 box15 : list2) {
               d16 = box15.m_03668526(box12, d16);
            }

            box12 = box12.m_64578311(0.0, 0.0, d16);
            if (d12 * d12 + d13 * d13 > d15 * d15 + d16 * d16) {
               d4 = d12;
               d6 = d13;
               d5 = -d11;
               box = box9;
            } else {
               d4 = d15;
               d6 = d16;
               d5 = -d14;
               box = box12;
            }

            for (C_82690114 box16 : list2) {
               d5 = box16.m_08070438(box, d5);
            }

            box = box.m_64578311(0.0, d5, 0.0);
            if (d8 * d8 + d10 * d10 >= d4 * d4 + d6 * d6) {
               d4 = d8;
               d5 = d9;
               d6 = d10;
               box = box6;
            }
         }

         newPosX = (box.f_87518512 + box.f_89130367) / 2.0;
         newPosY = box.f_80314167;
         newPosZ = (box.f_85940458 + box.f_24562106) / 2.0;
         isCollidedHorizontally = d != d4 || d2 != d6;
         isCollidedVertically = d7 != d5;
         onGround = isCollidedVertically && d7 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag2 = false;
         }

         int n2 = C_45510667.m_80489169(newPosX);
         int n3 = C_45510667.m_80489169(newPosY - 0.2F);
         int n4 = C_45510667.m_80489169(newPosZ);
         C_32594356 pos = new C_32594356(n2, n3, n4);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d != d4) {
            d = 0.0;
         }

         if (d2 != d6) {
            d2 = 0.0;
         }

         if (d7 != d5) {
            if (block instanceof C_35870192) {
               if (entity.m_40164672()) {
                  d3 = 0.0;
               } else if (d3 < 0.0) {
                  d3 = -d3;
               }
            } else {
               d3 = 0.0;
            }
         }

         if (mc.f_26407825.f_50876584
            && (
               !mc.f_26407825.m_09893682(new C_32594356((int)newPosX, 0, (int)newPosZ))
                  || !mc.f_26407825.m_41814513(new C_32594356((int)newPosX, 0, (int)newPosZ)).m_78175674()
            )) {
            if (newPosY > 0.0) {
               d3 = -0.1;
            } else {
               d3 = 0.0;
            }
         } else {
            d3 -= 0.08;
         }

         d3 *= 0.98F;
      }

      return new double[]{newPosX, newPosY, newPosZ, d, d3, d2, onGround ? 1.0 : 0.0};
   }

   public static C_94584382 predictNextTickWithAttack(boolean flag, C_42232651 entity, double d, float f, boolean flag2) {
      double motionX = mc.f_28396371.f_24826402;
      double motionY = mc.f_28396371.f_35148123;
      double motionZ = mc.f_28396371.f_21201587;
      double posX = mc.f_28396371.f_78826675;
      double posY = mc.f_28396371.f_31030949;
      double posZ = mc.f_28396371.f_97691941;
      C_57778754 thePlayer = mc.f_28396371;
      boolean flag3 = flag2;
      int jumpTicks = mc.f_28396371.getJumpTicks();
      boolean onGround = mc.f_28396371.f_47825615;
      boolean jump = mc.f_28396371.f_92990329.f_92317429;
      C_82690114 box = Ctors.new_Box(mc.f_28396371.m_41837471());
      if (flag) {
         float attributeValue = (float)mc.f_28396371.m_62786131(C_82850287.f_68007132).m_00130811();
         float f2 = 0.0F;
         if (entity instanceof C_74425583) {
            f2 = C_47465897.m_85323163(mc.f_28396371.m_68650840(), ((C_74425583)entity).m_21719049());
         } else {
            f2 = C_47465897.m_85323163(mc.f_28396371.m_68650840(), C_23060071.f_05998101);
         }

         if (attributeValue > 0.0F || f2 > 0.0F) {
            int knockbackModifier = C_47465897.m_81396724(mc.f_28396371);
            if (flag2) {
               knockbackModifier++;
            }

            if (entity.m_40469716(C_83334639.m_67181721(mc.f_28396371), attributeValue)) {
               if (knockbackModifier > 0) {
                  EventAttackSlowdown event = AttackSlowdownListener.onAttackSlowdown(AttackSlowdownStage.FIRST, true);
                  motionX *= event.getSlowDownFactor();
                  motionZ *= event.getSlowDownFactor();
                  flag3 = event.isSprint();
               } else if (d == -1337.0) {
                  EventAttackSlowdown event2 = AttackSlowdownListener.onAttackSlowdown(AttackSlowdownStage.SECOND, true);
                  if (event2.isApplySecondStage()) {
                     motionX *= event2.getSlowDownFactor();
                     motionZ *= event2.getSlowDownFactor();
                     flag3 = event2.isSprint();
                  }
               } else {
                  motionX *= d;
                  motionZ *= d;
                  flag3 = false;
               }
            }
         }
      }

      float moveStrafe = thePlayer.f_92990329.f_54482307;
      float moveForward = thePlayer.f_92990329.f_81168741;
      EventSlowDown event3 = SlowDownListener.onSlowDown(0.2F, 0.2F);
      if (thePlayer.m_14571956() && !thePlayer.m_38054694()) {
         moveStrafe *= event3.getStrafeMultiplier();
         moveForward *= event3.getForwardMultiplier();
      }

      if (jumpTicks > 0) {
         jumpTicks--;
      }

      double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
      if (Math.abs(motionX) < motionZeroThreshold) {
         motionX = 0.0;
      }

      if (Math.abs(motionY) < motionZeroThreshold) {
         motionY = 0.0;
      }

      if (Math.abs(motionZ) < motionZeroThreshold) {
         motionZ = 0.0;
      }

      if (jump && onGround && jumpTicks == 0) {
         motionY = thePlayer.m_59322099();
         if (thePlayer.m_27258118(C_26934808.f_92758341)) {
            motionY += (thePlayer.m_71815087(C_26934808.f_92758341).m_93377630() + 1) * 0.1F;
         }

         if (flag3) {
            float f3 = f * (float) (Math.PI / 180.0);
            motionX -= C_45510667.m_61414107(f3) * 0.2F;
            motionZ += C_45510667.m_64246150(f3) * 0.2F;
         }
      }

      moveStrafe *= 0.98F;
      moveForward *= 0.98F;
      float f4 = 0.91F;
      if (onGround) {
         f4 = thePlayer.f_94306729
               .m_77852500(new C_32594356(C_45510667.m_80489169(posX), C_45510667.m_80489169(posY) - 1, C_45510667.m_80489169(posZ)))
               .m_41958956()
               .f_87235200
            * 0.91F;
      }

      float f5 = 0.16277136F / (f4 * f4 * f4);
      float f6;
      if (onGround) {
         f6 = thePlayer.m_77759738() * f5;
      } else {
         f6 = thePlayer.f_12506421;
      }

      EventMove event4 = MoveListener.onMove(f, moveForward, moveStrafe, f6, MoveEventType.MOVE_FLYING);
      float f7 = moveStrafe * moveStrafe + moveForward * moveForward;
      if (f7 >= 1.0E-4F) {
         f7 = C_45510667.m_51290972(f7);
         if (f7 < 1.0F) {
            f7 = 1.0F;
         }

         f7 = f6 / f7;
         moveStrafe *= f7;
         moveForward *= f7;
         float f8 = C_45510667.m_61414107(event4.getYaw() * (float) Math.PI / 180.0F);
         float f9 = C_45510667.m_64246150(event4.getYaw() * (float) Math.PI / 180.0F);
         motionX += moveStrafe * f9 - moveForward * f8;
         motionZ += moveForward * f9 + moveStrafe * f8;
      }

      f4 = 0.91F;
      if (onGround) {
         f4 = mc.f_26407825.m_77852500(new C_32594356(C_45510667.m_80489169(posX), C_45510667.m_80489169(posY) - 1, C_45510667.m_80489169(posZ))).m_41958956().f_87235200
            * 0.91F;
      }

      double d2 = motionX;
      double d3 = motionY;
      double d4 = motionZ;
      double d5 = motionX;
      double d6 = motionZ;
      boolean isSneaking = thePlayer.m_40164672();
      if (onGround && isSneaking) {
         double d7;
         for (d7 = 0.05; d2 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(thePlayer, box.m_64578311(d2, -1.0, 0.0)).isEmpty(); d5 = d2) {
            if (d2 < d7 && d2 >= -d7) {
               d2 = 0.0;
            } else if (d2 > 0.0) {
               d2 -= d7;
            } else {
               d2 += d7;
            }
         }

         for (; d4 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(thePlayer, box.m_64578311(0.0, -1.0, d4)).isEmpty(); d6 = d4) {
            if (d4 < d7 && d4 >= -d7) {
               d4 = 0.0;
            } else if (d4 > 0.0) {
               d4 -= d7;
            } else {
               d4 += d7;
            }
         }

         for (; d2 != 0.0 && d4 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(thePlayer, box.m_64578311(d2, -1.0, d4)).isEmpty(); d6 = d4) {
            if (d2 < d7 && d2 >= -d7) {
               d2 = 0.0;
            } else if (d2 > 0.0) {
               d2 -= d7;
            } else {
               d2 += d7;
            }

            d5 = d2;
            if (d4 < d7 && d4 >= -d7) {
               d4 = 0.0;
            } else if (d4 > 0.0) {
               d4 -= d7;
            } else {
               d4 += d7;
            }
         }
      }

      List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(thePlayer, box.m_92810883(d2, motionY, d4));

      for (C_82690114 box2 : list) {
         d3 = box2.m_08070438(box, d3);
      }

      box = box.m_64578311(0.0, d3, 0.0);
      boolean flag8 = onGround || motionY != d3 && motionY < 0.0;

      for (C_82690114 box3 : list) {
         d2 = box3.m_02398608(box, d2);
      }

      box = box.m_64578311(d2, 0.0, 0.0);

      for (C_82690114 box4 : list) {
         d4 = box4.m_03668526(box, d4);
      }

      box = box.m_64578311(0.0, 0.0, d4);
      EventStep event5 = StepListener.onStep(thePlayer.f_02077150, StateTypes.PRE);
      if (event5.getStepHeight() > 0.0F && flag8 && (d5 != d2 || d6 != d4)) {
         double d8 = d2;
         double d9 = d3;
         double d10 = d4;
         C_82690114 box5 = box;
         d3 = event5.getStepHeight();
         List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(thePlayer, box.m_92810883(d5, d3, d6));
         C_82690114 box6 = box.m_92810883(d5, 0.0, d6);
         double d11 = d3;

         for (C_82690114 box7 : list2) {
            d11 = box7.m_08070438(box6, d11);
         }

         C_82690114 box8 = box.m_64578311(0.0, d11, 0.0);
         double d12 = d5;

         for (C_82690114 box9 : list2) {
            d12 = box9.m_02398608(box8, d12);
         }

         box8 = box8.m_64578311(d12, 0.0, 0.0);
         double d13 = d6;

         for (C_82690114 box10 : list2) {
            d13 = box10.m_03668526(box8, d13);
         }

         box8 = box8.m_64578311(0.0, 0.0, d13);
         C_82690114 box11 = box;
         double d14 = d3;

         for (C_82690114 box12 : list2) {
            d14 = box12.m_08070438(box11, d14);
         }

         box11 = box11.m_64578311(0.0, d14, 0.0);
         double d15 = d5;

         for (C_82690114 box13 : list2) {
            d15 = box13.m_02398608(box11, d15);
         }

         box11 = box11.m_64578311(d15, 0.0, 0.0);
         double d16 = d6;

         for (C_82690114 box14 : list2) {
            d16 = box14.m_03668526(box11, d16);
         }

         box11 = box11.m_64578311(0.0, 0.0, d16);
         if (d12 * d12 + d13 * d13 > d15 * d15 + d16 * d16) {
            d2 = d12;
            d4 = d13;
            d3 = -d11;
            box = box8;
         } else {
            d2 = d15;
            d4 = d16;
            d3 = -d14;
            box = box11;
         }

         for (C_82690114 box15 : list2) {
            d3 = box15.m_08070438(box, d3);
         }

         box = box.m_64578311(0.0, d3, 0.0);
         if (d8 * d8 + d10 * d10 >= d2 * d2 + d4 * d4) {
            d2 = d8;
            d3 = d9;
            d4 = d10;
            box = box5;
         }
      }

      posX = (box.f_87518512 + box.f_89130367) / 2.0;
      posY = box.f_80314167;
      posZ = (box.f_85940458 + box.f_24562106) / 2.0;
      int n = C_45510667.m_80489169(posX);
      int n2 = C_45510667.m_80489169(posY - 0.2F);
      int n3 = C_45510667.m_80489169(posZ);
      C_32594356 pos = new C_32594356(n, n2, n3);
      C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
      if (block.m_80029306() == C_89604096.f_74758574) {
         C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
         if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
            block = block2;
            pos = pos.m_23145905();
         }
      }

      if (d5 != d2) {
         motionX = 0.0;
      }

      if (d6 != d4) {
         motionZ = 0.0;
      }

      if (motionY != d3) {
         if (block instanceof C_35870192) {
            if (thePlayer.m_40164672()) {
               motionY = 0.0;
            } else if (motionY < 0.0) {
               motionY = -motionY;
            }
         } else {
            motionY = 0.0;
         }
      }

      if (thePlayer.f_94306729.f_50876584
         && (
            !thePlayer.f_94306729.m_09893682(new C_32594356((int)posX, 0, (int)posZ))
               || !thePlayer.f_94306729.m_41814513(new C_32594356((int)posX, 0, (int)posZ)).m_78175674()
         )) {
         if (posY > 0.0) {
            motionY = -0.1;
         } else {
            motionY = 0.0;
         }
      } else {
         motionY -= 0.08;
      }

      motionY *= 0.98F;
      motionX *= f4;
      motionZ *= f4;
      return new C_94584382(posX, posY, posZ);
   }

   public static double[] simulateSingleTickMotion(float f, float f2, double d, double d2, double d3, double d4, double d5, double d6, boolean flag) {
      f2 *= 0.98F;
      f *= 0.98F;
      float f3 = 0.91F;
      boolean isSprinting = mc.f_28396371.m_27780286();
      if (flag && mc.f_28396371.f_47825615 && mc.f_28396371.getJumpTicks() == 0) {
         d2 = mc.f_28396371.m_59322099();
         if (mc.f_28396371.m_27258118(C_26934808.f_92758341)) {
            d2 += (mc.f_28396371.m_71815087(C_26934808.f_92758341).m_93377630() + 1) * 0.1F;
         }

         if (isSprinting) {
            float f4 = mc.f_28396371.f_80130373 * (float) (Math.PI / 180.0);
            d -= C_45510667.m_61414107(f4) * 0.2F;
            d3 += C_45510667.m_64246150(f4) * 0.2F;
         }
      }

      if (mc.f_28396371.f_47825615) {
         f3 = mc.f_28396371
               .f_94306729
               .m_77852500(new C_32594356(C_45510667.m_80489169(d4), C_45510667.m_80489169(d5) - 1, C_45510667.m_80489169(d6)))
               .m_41958956()
               .f_87235200
            * 0.91F;
      }

      float f5 = 0.16277136F / (f3 * f3 * f3);
      float f6;
      if (mc.f_28396371.f_47825615) {
         f6 = mc.f_28396371.m_77759738() * f5;
      } else {
         f6 = mc.f_28396371.f_12506421;
      }

      float f7 = f2 * f2 + f * f;
      if (f7 >= 1.0E-4F) {
         f7 = C_45510667.m_51290972(f7);
         if (f7 < 1.0F) {
            f7 = 1.0F;
         }

         f7 = f6 / f7;
         f2 *= f7;
         f *= f7;
         float f8 = C_45510667.m_61414107(mc.f_28396371.f_80130373 * (float) Math.PI / 180.0F);
         float f9 = C_45510667.m_64246150(mc.f_28396371.f_80130373 * (float) Math.PI / 180.0F);
         d += f2 * f9 - f * f8;
         d3 += f * f9 + f2 * f8;
      }

      d4 += d;
      d5 += d2;
      d6 += d3;
      f3 = 0.91F;
      if (mc.f_28396371.f_47825615) {
         f3 = mc.f_28396371
               .f_94306729
               .m_77852500(
                  new C_32594356(C_45510667.m_80489169(d4), C_45510667.m_80489169(mc.f_28396371.m_41837471().f_80314167) - 1, C_45510667.m_80489169(d6))
               )
               .m_41958956()
               .f_87235200
            * 0.91F;
      }

      if (mc.f_28396371.f_94306729.f_50876584
         && (
            !mc.f_28396371.f_94306729.m_09893682(new C_32594356((int)d4, 0, (int)d6))
               || !mc.f_28396371.f_94306729.m_41814513(new C_32594356((int)d4, 0, (int)d6)).m_78175674()
         )) {
         if (d5 > 0.0) {
            d2 = -0.1;
         } else {
            d2 = 0.0;
         }
      } else {
         d2 -= 0.08;
      }

      d2 *= 0.98F;
      d *= f3;
      d3 *= f3;
      return new double[]{d4, d5, d6, d, d2, d3};
   }

   public static void damageSelfShort() {
      mc.m_55181026().addToSendQueueUnchecked(new C_80598010(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + 3.001, mc.f_28396371.f_97691941, false));
      mc.m_55181026().addToSendQueueUnchecked(new C_80598010(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941, false));
      mc.m_55181026().addToSendQueueUnchecked(new C_80598010(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941, true));
   }

   public static double[] predictPlayerTowardsTarget(int n, C_57778754 player, C_74425583 entity) {
      double motionX = player.f_24826402;
      double motionY = player.f_35148123;
      double motionZ = player.f_21201587;
      boolean jumping = player.f_69621501;
      double prevPosX = player.f_59999765;
      double prevPosY = player.f_90348373;
      double prevPosZ = player.f_88346412;
      int jumpTicks = player.getJumpTicks();
      boolean onGround = player.f_47825615;
      float moveStrafe = player.f_92990329.f_54482307;
      float moveForward = player.f_92990329.f_81168741;
      C_82690114 entityBoundingBox = player.m_41837471();
      C_82690114 box = new C_82690114(
         entityBoundingBox.f_87518512,
         entityBoundingBox.f_80314167,
         entityBoundingBox.f_85940458,
         entityBoundingBox.f_89130367,
         entityBoundingBox.f_98553650,
         entityBoundingBox.f_24562106
      );
      boolean isCollidedHorizontally = player.f_76585361;
      boolean isCollidedVertically = player.f_09676126;
      boolean isSprinting = player.m_27780286();
      double posX = player.f_78826675;
      double posY = player.f_31030949;
      double posZ = player.f_97691941;
      float rotationYaw = player.f_80130373;

      for (int i = 0; i <= n; i++) {
         if (entity != null) {
            C_94584382 vec = new C_94584382(entity.f_78826675, entity.f_31030949, entity.f_97691941);
            C_94584382 vec2 = new C_94584382(entity.realPosX, entity.realPosY, entity.realPosZ);
            double xCoord = vec.f_96140729;
            double yCoord = vec.f_95060918;
            double zCoord = vec.f_88390642;
            int realPosRotationIncrements = entity.realPosRotationIncrements;

            for (int j = 0; j < n - 1; j++) {
               xCoord += (vec2.f_96140729 - xCoord) / Math.max(1, realPosRotationIncrements);
               yCoord += (vec2.f_95060918 - yCoord) / Math.max(1, realPosRotationIncrements);
               zCoord += (vec2.f_88390642 - zCoord) / Math.max(1, realPosRotationIncrements);
               realPosRotationIncrements--;
            }

            C_94584382 vec3 = new C_94584382(posX, posY + player.m_75246573(), posZ);
            float f = entity.f_89295741 / 2.0F;
            float collisionBorderSize = entity.m_27118460();
            C_82690114 box2 = new C_82690114(xCoord - f, yCoord, zCoord - f, xCoord + f, yCoord + entity.f_80245663, zCoord + f)
               .m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            double d = C_45510667.m_07556073(vec3.f_96140729, box2.f_87518512, box2.f_89130367);
            double d2 = C_45510667.m_07556073(vec3.f_88390642, box2.f_85940458, box2.f_24562106);
            double d3 = d - posX;
            rotationYaw = (float)(C_45510667.m_25598974(d2 - posZ, d3) * 180.0 / Math.PI - 90.0);
         }

         prevPosX = posX;
         prevPosY = posY;
         prevPosZ = posZ;
         moveStrafe = player.f_92990329.f_54482307;
         moveForward = player.f_92990329.f_81168741;
         EventSlowDown event = SlowDownListener.onSlowDown(0.2F, 0.2F);
         if (player.m_14571956() && !player.m_38054694()) {
            moveStrafe *= event.getStrafeMultiplier();
            moveForward *= event.getForwardMultiplier();
         }

         if (jumpTicks > 0) {
            jumpTicks--;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(motionX) < motionZeroThreshold) {
            motionX = 0.0;
         }

         if (Math.abs(motionY) < motionZeroThreshold) {
            motionY = 0.0;
         }

         if (Math.abs(motionZ) < motionZeroThreshold) {
            motionZ = 0.0;
         }

         if (jumping) {
            if (onGround && jumpTicks == 0) {
               motionY = player.m_59322099();
               if (player.m_27258118(C_26934808.f_92758341)) {
                  motionY += (player.m_71815087(C_26934808.f_92758341).m_93377630() + 1) * 0.1F;
               }

               if (isSprinting) {
                  float f2 = rotationYaw * (float) (Math.PI / 180.0);
                  motionX -= C_45510667.m_61414107(f2) * 0.2F;
                  motionZ += C_45510667.m_64246150(f2) * 0.2F;
               }

               jumpTicks = 10;
            }
         } else {
            jumpTicks = 0;
         }

         moveStrafe *= 0.98F;
         moveForward *= 0.98F;
         float f3 = 0.91F;
         if (onGround) {
            f3 = player.f_94306729
                  .m_77852500(new C_32594356(C_45510667.m_80489169(posX), C_45510667.m_80489169(posY) - 1, C_45510667.m_80489169(posZ)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         float f4 = 0.16277136F / (f3 * f3 * f3);
         float f5;
         if (onGround) {
            f5 = player.m_77759738() * f4;
         } else {
            f5 = player.f_12506421;
         }

         EventMove event2 = MoveListener.onMove(rotationYaw, moveForward, moveStrafe, f5, MoveEventType.MOVE_FLYING);
         float f6 = moveStrafe * moveStrafe + moveForward * moveForward;
         if (f6 >= 1.0E-4F) {
            f6 = C_45510667.m_51290972(f6);
            if (f6 < 1.0F) {
               f6 = 1.0F;
            }

            f6 = f5 / f6;
            moveStrafe *= f6;
            moveForward *= f6;
            float f7 = C_45510667.m_61414107(event2.getYaw() * (float) Math.PI / 180.0F);
            float f8 = C_45510667.m_64246150(event2.getYaw() * (float) Math.PI / 180.0F);
            motionX += moveStrafe * f8 - moveForward * f7;
            motionZ += moveForward * f8 + moveStrafe * f7;
         }

         f3 = 0.91F;
         if (onGround) {
            f3 = mc.f_26407825
                  .m_77852500(new C_32594356(C_45510667.m_80489169(posX), C_45510667.m_80489169(posY) - 1, C_45510667.m_80489169(posZ)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         double d5 = motionX;
         double d6 = motionY;
         double d7 = motionZ;
         double d8 = motionX;
         double d9 = motionZ;
         boolean isSneaking = player.m_40164672();
         if (player.f_47825615 && isSneaking) {
            double d10;
            for (d10 = 0.05; d5 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(d5, -1.0, 0.0)).isEmpty(); d8 = d5) {
               if (d5 < d10 && d5 >= -d10) {
                  d5 = 0.0;
               } else if (d5 > 0.0) {
                  d5 -= d10;
               } else {
                  d5 += d10;
               }
            }

            for (; d7 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(0.0, -1.0, d7)).isEmpty(); d9 = d7) {
               if (d7 < d10 && d7 >= -d10) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d10;
               } else {
                  d7 += d10;
               }
            }

            for (; d5 != 0.0 && d7 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(d5, -1.0, d7)).isEmpty(); d9 = d7) {
               if (d5 < d10 && d5 >= -d10) {
                  d5 = 0.0;
               } else if (d5 > 0.0) {
                  d5 -= d10;
               } else {
                  d5 += d10;
               }

               d8 = d5;
               if (d7 < d10 && d7 >= -d10) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d10;
               } else {
                  d7 += d10;
               }
            }
         }

         List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_92810883(d5, motionY, d7));
         C_82690114 box3 = box;

         for (C_82690114 box4 : list) {
            d6 = box4.m_08070438(box, d6);
         }

         box = box.m_64578311(0.0, d6, 0.0);
         boolean flag2 = onGround || motionY != d6 && motionY < 0.0;

         for (C_82690114 box5 : list) {
            d5 = box5.m_02398608(box, d5);
         }

         box = box.m_64578311(d5, 0.0, 0.0);

         for (C_82690114 box6 : list) {
            d7 = box6.m_03668526(box, d7);
         }

         box = box.m_64578311(0.0, 0.0, d7);
         EventStep event3 = StepListener.onStep(player.f_02077150, StateTypes.PRE);
         if (event3.getStepHeight() > 0.0F && flag2 && (d8 != d5 || d9 != d7)) {
            double d11 = d5;
            double d12 = d6;
            double d13 = d7;
            C_82690114 box7 = box;
            d6 = event3.getStepHeight();
            List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(player, box3.m_92810883(d8, d6, d9));
            C_82690114 box8 = box3.m_92810883(d8, 0.0, d9);
            double d14 = d6;

            for (C_82690114 box9 : list2) {
               d14 = box9.m_08070438(box8, d14);
            }

            C_82690114 box10 = box3.m_64578311(0.0, d14, 0.0);
            double d15 = d8;

            for (C_82690114 box11 : list2) {
               d15 = box11.m_02398608(box10, d15);
            }

            box10 = box10.m_64578311(d15, 0.0, 0.0);
            double d16 = d9;

            for (C_82690114 box12 : list2) {
               d16 = box12.m_03668526(box10, d16);
            }

            box10 = box10.m_64578311(0.0, 0.0, d16);
            C_82690114 box13 = box3;
            double d17 = d6;

            for (C_82690114 box14 : list2) {
               d17 = box14.m_08070438(box13, d17);
            }

            box13 = box13.m_64578311(0.0, d17, 0.0);
            double d18 = d8;

            for (C_82690114 box15 : list2) {
               d18 = box15.m_02398608(box13, d18);
            }

            box13 = box13.m_64578311(d18, 0.0, 0.0);
            double d19 = d9;

            for (C_82690114 box16 : list2) {
               d19 = box16.m_03668526(box13, d19);
            }

            box13 = box13.m_64578311(0.0, 0.0, d19);
            if (d15 * d15 + d16 * d16 > d18 * d18 + d19 * d19) {
               d5 = d15;
               d7 = d16;
               d6 = -d14;
               box = box10;
            } else {
               d5 = d18;
               d7 = d19;
               d6 = -d17;
               box = box13;
            }

            for (C_82690114 box17 : list2) {
               d6 = box17.m_08070438(box, d6);
            }

            box = box.m_64578311(0.0, d6, 0.0);
            if (d11 * d11 + d13 * d13 >= d5 * d5 + d7 * d7) {
               d5 = d11;
               d6 = d12;
               d7 = d13;
               box = box7;
            }
         }

         posX = (box.f_87518512 + box.f_89130367) / 2.0;
         posY = box.f_80314167;
         posZ = (box.f_85940458 + box.f_24562106) / 2.0;
         isCollidedHorizontally = d8 != d5 || d9 != d7;
         isCollidedVertically = motionY != d6;
         onGround = isCollidedVertically && motionY < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag = false;
         }

         int n3 = C_45510667.m_80489169(posX);
         int n4 = C_45510667.m_80489169(posY - 0.2F);
         int n5 = C_45510667.m_80489169(posZ);
         C_32594356 pos = new C_32594356(n3, n4, n5);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d8 != d5) {
            motionX = 0.0;
         }

         if (d9 != d7) {
            motionZ = 0.0;
         }

         if (motionY != d6) {
            if (block instanceof C_35870192) {
               if (player.m_40164672()) {
                  motionY = 0.0;
               } else if (motionY < 0.0) {
                  motionY = -motionY;
               }
            } else {
               motionY = 0.0;
            }
         }

         if (player.f_94306729.f_50876584
            && (
               !player.f_94306729.m_09893682(new C_32594356((int)posX, 0, (int)posZ))
                  || !player.f_94306729.m_41814513(new C_32594356((int)posX, 0, (int)posZ)).m_78175674()
            )) {
            if (posY > 0.0) {
               motionY = -0.1;
            } else {
               motionY = 0.0;
            }
         } else {
            motionY -= 0.08;
         }

         motionY *= 0.98F;
         motionX *= f3;
         motionZ *= f3;
      }

      return new double[]{posX, posY, posZ, prevPosX, prevPosY, prevPosZ, motionX, motionY, motionZ, onGround ? 1.0 : 0.0, isCollidedHorizontally ? 1.0 : 0.0};
   }

   public static void damageSelfPacket() {
      for (int i = 0; i < 51; i++) {
         mc.m_55181026().addToSendQueueUnchecked(new C_80598010(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + 0.06, mc.f_28396371.f_97691941, false));
         mc.m_55181026().addToSendQueueUnchecked(new C_80598010(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941, false));
      }

      mc.m_55181026().addToSendQueueUnchecked(new C_80598010(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941, false));
      mc.m_55181026().addToSendQueueUnchecked(new C_20099658(true));
   }

   public static ArrayList predictEntityTrajectory(C_74425583 entity, int n) {
      ArrayList list = new ArrayList();
      double d = entity.f_78826675 - entity.f_09368719;
      double d2 = entity.f_97691941 - entity.f_84066837;
      double d3 = entity.f_31030949 - entity.f_93723721;
      C_82690114 entityBoundingBox = entity.m_41837471();
      C_82690114 box = new C_82690114(
         entityBoundingBox.f_87518512,
         entityBoundingBox.f_80314167,
         entityBoundingBox.f_85940458,
         entityBoundingBox.f_89130367,
         entityBoundingBox.f_98553650,
         entityBoundingBox.f_24562106
      );
      boolean onGround = entity.f_47825615;
      boolean isCollidedHorizontally = entity.f_76585361;
      boolean isCollidedVertically = entity.f_09676126;
      double newPosX = entity.f_50328601;
      double newPosY = entity.f_76898687;
      double newPosZ = entity.f_20716028;
      if (entity instanceof C_54810664) {
         C_54810664 entityOtherPlayerMP = (C_54810664)entity;
         newPosX = entityOtherPlayerMP.f_13718234;
         newPosY = entityOtherPlayerMP.f_98729689;
         newPosZ = entityOtherPlayerMP.f_25686687;
      }

      for (int i = 0; i <= n; i++) {
         d = entity.f_78826675 - entity.f_09368719;
         d2 = entity.f_97691941 - entity.f_84066837;
         double d4 = d;
         double d5 = entity.rotationPitchHead < 75.0F
               && entity instanceof C_40996800
               && ((C_40996800)entity).m_01577449() != null
               && ((C_40996800)entity).m_01577449().m_23235460() instanceof C_71827890
            ? 0.0
            : d3;
         double d6 = d2;
         double d7 = d5;
         if (d > 10.0 || d5 > 10.0 || d2 > 10.0) {
            return list;
         }

         List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box.m_92810883(d, d5, d2));
         C_82690114 box2 = box;

         for (C_82690114 box3 : list2) {
            d5 = box3.m_08070438(box, d5);
         }

         box = box.m_64578311(0.0, d5, 0.0);
         boolean flag = onGround || d7 != d5 && d7 < 0.0;

         for (C_82690114 box4 : list2) {
            d4 = box4.m_02398608(box, d4);
         }

         box = box.m_64578311(d4, 0.0, 0.0);

         for (C_82690114 box5 : list2) {
            d6 = box5.m_03668526(box, d6);
         }

         box = box.m_64578311(0.0, 0.0, d6);
         if (entity.f_02077150 > 0.0F && flag && (d != d4 || d2 != d6)) {
            double d8 = d4;
            double d9 = d5;
            double d10 = d6;
            C_82690114 box6 = box;
            d5 = entity.f_02077150;
            List<C_82690114> list3 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_92810883(d, d5, d2));
            C_82690114 box7 = box2.m_92810883(d, 0.0, d2);
            double d11 = d5;

            for (C_82690114 box8 : list3) {
               d11 = box8.m_08070438(box7, d11);
            }

            C_82690114 box9 = box2.m_64578311(0.0, d11, 0.0);
            double d12 = d;

            for (C_82690114 box10 : list3) {
               d12 = box10.m_02398608(box9, d12);
            }

            box9 = box9.m_64578311(d12, 0.0, 0.0);
            double d13 = d2;

            for (C_82690114 box11 : list3) {
               d13 = box11.m_03668526(box9, d13);
            }

            box9 = box9.m_64578311(0.0, 0.0, d13);
            C_82690114 box12 = box2;
            double d14 = d5;

            for (C_82690114 box13 : list3) {
               d14 = box13.m_08070438(box12, d14);
            }

            box12 = box12.m_64578311(0.0, d14, 0.0);
            double d15 = d;

            for (C_82690114 box14 : list3) {
               d15 = box14.m_02398608(box12, d15);
            }

            box12 = box12.m_64578311(d15, 0.0, 0.0);
            double d16 = d2;

            for (C_82690114 box15 : list3) {
               d16 = box15.m_03668526(box12, d16);
            }

            box12 = box12.m_64578311(0.0, 0.0, d16);
            if (d12 * d12 + d13 * d13 > d15 * d15 + d16 * d16) {
               d4 = d12;
               d6 = d13;
               d5 = -d11;
               box = box9;
            } else {
               d4 = d15;
               d6 = d16;
               d5 = -d14;
               box = box12;
            }

            for (C_82690114 box16 : list3) {
               d5 = box16.m_08070438(box, d5);
            }

            box = box.m_64578311(0.0, d5, 0.0);
            if (d8 * d8 + d10 * d10 >= d4 * d4 + d6 * d6) {
               d4 = d8;
               d5 = d9;
               d6 = d10;
               box = box6;
            }
         }

         newPosX = (box.f_87518512 + box.f_89130367) / 2.0;
         newPosY = box.f_80314167;
         newPosZ = (box.f_85940458 + box.f_24562106) / 2.0;
         isCollidedHorizontally = d != d4 || d2 != d6;
         isCollidedVertically = d7 != d5;
         onGround = isCollidedVertically && d7 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag2 = false;
         }

         int n2 = C_45510667.m_80489169(newPosX);
         int n3 = C_45510667.m_80489169(newPosY - 0.2F);
         int n4 = C_45510667.m_80489169(newPosZ);
         C_32594356 pos = new C_32594356(n2, n3, n4);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d != d4) {
            d = 0.0;
         }

         if (d2 != d6) {
            d2 = 0.0;
         }

         if (d7 != d5) {
            if (block instanceof C_35870192) {
               if (entity.m_40164672()) {
                  d3 = 0.0;
               } else if (d3 < 0.0) {
                  d3 = -d3;
               }
            } else {
               d3 = 0.0;
            }
         }

         if (mc.f_26407825.f_50876584
            && (
               !mc.f_26407825.m_09893682(new C_32594356((int)newPosX, 0, (int)newPosZ))
                  || !mc.f_26407825.m_41814513(new C_32594356((int)newPosX, 0, (int)newPosZ)).m_78175674()
            )) {
            if (newPosY > 0.0) {
               d3 = -0.1;
            } else {
               d3 = 0.0;
            }
         } else {
            d3 -= 0.08;
         }

         d3 *= 0.98F;
         list.add(new C_94584382(newPosX, newPosY, newPosZ));
      }

      return list;
   }

   public static double[] predictPlayerPosition(int n, C_57778754 player, float f) {
      double posX = player.f_78826675;
      double posY = player.f_31030949;
      double posZ = player.f_97691941;
      EventMoveInput event = new EventMoveInput(
         mc.f_28396371.f_92990329.f_54482307,
         mc.f_28396371.f_92990329.f_81168741,
         mc.f_28396371.f_92990329.f_92317429,
         mc.f_28396371.f_92990329.f_28813338,
         MoveInputStage.PRE
      );
      return predictPlayerPosition(n, player, posX, posY, posZ, f, event, false);
   }

   public static ArrayList predictPlayerTrajectory(int n, C_57778754 player, double d, double d2, double d3, EventMoveInput event) {
      return predictPlayerTrajectory(n, player, d, d2, d3, player.f_35148123, event);
   }

   public static double[] capturePlayerState() {
      return new double[]{
         mc.f_28396371.f_78826675,
         mc.f_28396371.f_31030949,
         mc.f_28396371.f_97691941,
         mc.f_28396371.f_59999765,
         mc.f_28396371.f_90348373,
         mc.f_28396371.f_88346412,
         mc.f_28396371.f_24826402,
         mc.f_28396371.f_35148123,
         mc.f_28396371.f_21201587,
         mc.f_28396371.f_47825615 ? 1.0 : 0.0,
         mc.f_28396371.f_76585361 ? 1.0 : 0.0,
         mc.f_28396371.f_80036488
      };
   }

   public static C_94584382 predictNextTickWithAttack(boolean flag, C_42232651 entity, double d, float f) {
      return predictNextTickWithAttack(flag, entity, d, f, mc.f_28396371.m_27780286());
   }

   public static double[] predictEntityFromServerMotion(C_74425583 entity, int n) {
      double d = entity.f_78826675 - entity.f_09368719;
      double d2 = entity.f_97691941 - entity.f_84066837;
      double d3 = entity.f_31030949 - entity.f_93723721;
      C_82690114 entityBoundingBox = entity.m_41837471();
      C_82690114 box = new C_82690114(
         entityBoundingBox.f_87518512,
         entityBoundingBox.f_80314167,
         entityBoundingBox.f_85940458,
         entityBoundingBox.f_89130367,
         entityBoundingBox.f_98553650,
         entityBoundingBox.f_24562106
      );
      boolean onGround = entity.f_47825615;
      boolean isCollidedHorizontally = entity.f_76585361;
      boolean isCollidedVertically = entity.f_09676126;
      double newPosX = entity.f_50328601;
      double newPosY = entity.f_76898687;
      double newPosZ = entity.f_20716028;
      if (entity instanceof C_54810664) {
         C_54810664 entityOtherPlayerMP = (C_54810664)entity;
         newPosX = entityOtherPlayerMP.f_13718234;
         newPosY = entityOtherPlayerMP.f_98729689;
         newPosZ = entityOtherPlayerMP.f_25686687;
         float f = entityOtherPlayerMP.f_89295741 / 2.0F;
         box = new C_82690114(newPosX - f, newPosY, newPosZ - f, newPosX + f, newPosY + entityOtherPlayerMP.f_80245663, newPosZ + f);
      }

      for (int i = 0; i <= n; i++) {
         d = entity.interpolatedServerPos.f_96140729 - entity.prevInterpolatedServerPos.f_96140729;
         d2 = entity.interpolatedServerPos.f_88390642 - entity.prevInterpolatedServerPos.f_88390642;
         double d4 = d;
         double d5 = entity.rotationPitchHead < 75.0F
               && entity instanceof C_40996800
               && ((C_40996800)entity).m_01577449() != null
               && ((C_40996800)entity).m_01577449().m_23235460() instanceof C_71827890
            ? 0.0
            : d3;
         double d6 = d2;
         double d7 = d5;
         if (d > 10.0 || d5 > 10.0 || d2 > 10.0) {
            return new double[]{newPosX, newPosY, newPosZ, d, d3, d2, onGround ? 1.0 : 0.0};
         }

         List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box.m_92810883(d, d5, d2));
         C_82690114 box2 = box;

         for (C_82690114 box3 : list) {
            d5 = box3.m_08070438(box, d5);
         }

         box = box.m_64578311(0.0, d5, 0.0);
         boolean flag = onGround || d7 != d5 && d7 < 0.0;

         for (C_82690114 box4 : list) {
            d4 = box4.m_02398608(box, d4);
         }

         box = box.m_64578311(d4, 0.0, 0.0);

         for (C_82690114 box5 : list) {
            d6 = box5.m_03668526(box, d6);
         }

         box = box.m_64578311(0.0, 0.0, d6);
         if (entity.f_02077150 > 0.0F && flag && (d != d4 || d2 != d6)) {
            double d8 = d4;
            double d9 = d5;
            double d10 = d6;
            C_82690114 box6 = box;
            d5 = entity.f_02077150;
            List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_92810883(d, d5, d2));
            C_82690114 box7 = box2.m_92810883(d, 0.0, d2);
            double d11 = d5;

            for (C_82690114 box8 : list2) {
               d11 = box8.m_08070438(box7, d11);
            }

            C_82690114 box9 = box2.m_64578311(0.0, d11, 0.0);
            double d12 = d;

            for (C_82690114 box10 : list2) {
               d12 = box10.m_02398608(box9, d12);
            }

            box9 = box9.m_64578311(d12, 0.0, 0.0);
            double d13 = d2;

            for (C_82690114 box11 : list2) {
               d13 = box11.m_03668526(box9, d13);
            }

            box9 = box9.m_64578311(0.0, 0.0, d13);
            C_82690114 box12 = box2;
            double d14 = d5;

            for (C_82690114 box13 : list2) {
               d14 = box13.m_08070438(box12, d14);
            }

            box12 = box12.m_64578311(0.0, d14, 0.0);
            double d15 = d;

            for (C_82690114 box14 : list2) {
               d15 = box14.m_02398608(box12, d15);
            }

            box12 = box12.m_64578311(d15, 0.0, 0.0);
            double d16 = d2;

            for (C_82690114 box15 : list2) {
               d16 = box15.m_03668526(box12, d16);
            }

            box12 = box12.m_64578311(0.0, 0.0, d16);
            if (d12 * d12 + d13 * d13 > d15 * d15 + d16 * d16) {
               d4 = d12;
               d6 = d13;
               d5 = -d11;
               box = box9;
            } else {
               d4 = d15;
               d6 = d16;
               d5 = -d14;
               box = box12;
            }

            for (C_82690114 box16 : list2) {
               d5 = box16.m_08070438(box, d5);
            }

            box = box.m_64578311(0.0, d5, 0.0);
            if (d8 * d8 + d10 * d10 >= d4 * d4 + d6 * d6) {
               d4 = d8;
               d5 = d9;
               d6 = d10;
               box = box6;
            }
         }

         newPosX = (box.f_87518512 + box.f_89130367) / 2.0;
         newPosY = box.f_80314167;
         newPosZ = (box.f_85940458 + box.f_24562106) / 2.0;
         isCollidedHorizontally = d != d4 || d2 != d6;
         isCollidedVertically = d7 != d5;
         onGround = isCollidedVertically && d7 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag2 = false;
         }

         int n2 = C_45510667.m_80489169(newPosX);
         int n3 = C_45510667.m_80489169(newPosY - 0.2F);
         int n4 = C_45510667.m_80489169(newPosZ);
         C_32594356 pos = new C_32594356(n2, n3, n4);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d != d4) {
            d = 0.0;
         }

         if (d2 != d6) {
            d2 = 0.0;
         }

         if (d7 != d5) {
            if (block instanceof C_35870192) {
               if (entity.m_40164672()) {
                  d3 = 0.0;
               } else if (d3 < 0.0) {
                  d3 = -d3;
               }
            } else {
               d3 = 0.0;
            }
         }

         if (mc.f_26407825.f_50876584
            && (
               !mc.f_26407825.m_09893682(new C_32594356((int)newPosX, 0, (int)newPosZ))
                  || !mc.f_26407825.m_41814513(new C_32594356((int)newPosX, 0, (int)newPosZ)).m_78175674()
            )) {
            if (newPosY > 0.0) {
               d3 = -0.1;
            } else {
               d3 = 0.0;
            }
         } else {
            d3 -= 0.08;
         }

         d3 *= 0.98F;
      }

      return new double[]{newPosX, newPosY, newPosZ, d, d3, d2, onGround ? 1.0 : 0.0};
   }

   public static ArrayList predictPlayerTrajectory(int n, C_57778754 player, double d, double d2, double d3, double d4, EventMoveInput event) {
      ArrayList list = new ArrayList();
      double motionX = player.f_24826402;
      double motionZ = player.f_21201587;
      boolean isJump = event.isJump();
      double prevPosX = player.f_59999765;
      double prevPosY = player.f_90348373;
      double prevPosZ = player.f_88346412;
      int jumpTicks = player.getJumpTicks();
      boolean onGround = player.f_47825615;
      float moveStrafe = event.getMoveStrafe();
      float moveForward = event.getMoveForward();
      C_82690114 entityBoundingBox = player.m_41837471();
      C_82690114 box = new C_82690114(
         entityBoundingBox.f_87518512,
         entityBoundingBox.f_80314167,
         entityBoundingBox.f_85940458,
         entityBoundingBox.f_89130367,
         entityBoundingBox.f_98553650,
         entityBoundingBox.f_24562106
      );
      boolean isCollidedHorizontally = player.f_76585361;
      boolean isCollidedVertically = player.f_09676126;
      boolean isSprinting = player.m_27780286();
      float fallDistance = player.f_80036488;

      for (int i = 0; i <= n; i++) {
         moveStrafe = event.getMoveStrafe();
         moveForward = event.getMoveForward();
         EventSlowDown event2 = SlowDownListener.onSlowDown(0.2F, 0.2F);
         if (player.m_14571956() && !player.m_38054694()) {
            moveStrafe *= event2.getStrafeMultiplier();
            moveForward *= event2.getForwardMultiplier();
         }

         if (jumpTicks > 0) {
            jumpTicks--;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(motionX) < motionZeroThreshold) {
            motionX = 0.0;
         }

         if (Math.abs(d4) < motionZeroThreshold) {
            d4 = 0.0;
         }

         if (Math.abs(motionZ) < motionZeroThreshold) {
            motionZ = 0.0;
         }

         if (isJump) {
            if (onGround && jumpTicks == 0) {
               d4 = player.m_59322099();
               if (player.m_27258118(C_26934808.f_92758341)) {
                  d4 += (player.m_71815087(C_26934808.f_92758341).m_93377630() + 1) * 0.1F;
               }

               if (isSprinting) {
                  float f = player.f_80130373 * (float) (Math.PI / 180.0);
                  motionX -= C_45510667.m_61414107(f) * 0.2F;
                  motionZ += C_45510667.m_64246150(f) * 0.2F;
               }

               jumpTicks = 10;
            }
         } else {
            jumpTicks = 0;
         }

         moveStrafe *= 0.98F;
         moveForward *= 0.98F;
         float f2 = 0.91F;
         if (onGround) {
            f2 = player.f_94306729.m_77852500(new C_32594356(C_45510667.m_80489169(d), C_45510667.m_80489169(d2) - 1, C_45510667.m_80489169(d3))).m_41958956().f_87235200
               * 0.91F;
         }

         float f3 = 0.16277136F / (f2 * f2 * f2);
         float f4;
         if (onGround) {
            f4 = player.m_77759738() * f3;
         } else {
            f4 = player.f_12506421;
         }

         EventMove event3 = MoveListener.onMove(player.f_80130373, moveForward, moveStrafe, f4, MoveEventType.MOVE_FLYING);
         float f5 = moveStrafe * moveStrafe + moveForward * moveForward;
         if (f5 >= 1.0E-4F) {
            f5 = C_45510667.m_51290972(f5);
            if (f5 < 1.0F) {
               f5 = 1.0F;
            }

            f5 = f4 / f5;
            moveStrafe *= f5;
            moveForward *= f5;
            float f6 = C_45510667.m_61414107(event3.getYaw() * (float) Math.PI / 180.0F);
            float f7 = C_45510667.m_64246150(event3.getYaw() * (float) Math.PI / 180.0F);
            motionX += moveStrafe * f7 - moveForward * f6;
            motionZ += moveForward * f7 + moveStrafe * f6;
         }

         f2 = 0.91F;
         if (onGround) {
            f2 = mc.f_26407825.m_77852500(new C_32594356(C_45510667.m_80489169(d), C_45510667.m_80489169(d2) - 1, C_45510667.m_80489169(d3))).m_41958956().f_87235200
               * 0.91F;
         }

         double d5 = motionX;
         double d6 = d4;
         double d7 = motionZ;
         double d8 = motionX;
         double d9 = motionZ;
         boolean isSneaking = player.m_40164672();
         if (onGround && isSneaking) {
            double d10;
            for (d10 = 0.05; d5 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(d5, -1.0, 0.0)).isEmpty(); d8 = d5) {
               if (d5 < d10 && d5 >= -d10) {
                  d5 = 0.0;
               } else if (d5 > 0.0) {
                  d5 -= d10;
               } else {
                  d5 += d10;
               }
            }

            for (; d7 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(0.0, -1.0, d7)).isEmpty(); d9 = d7) {
               if (d7 < d10 && d7 >= -d10) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d10;
               } else {
                  d7 += d10;
               }
            }

            for (; d5 != 0.0 && d7 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(d5, -1.0, d7)).isEmpty(); d9 = d7) {
               if (d5 < d10 && d5 >= -d10) {
                  d5 = 0.0;
               } else if (d5 > 0.0) {
                  d5 -= d10;
               } else {
                  d5 += d10;
               }

               d8 = d5;
               if (d7 < d10 && d7 >= -d10) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d10;
               } else {
                  d7 += d10;
               }
            }
         }

         List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_92810883(d5, d4, d7));
         C_82690114 box2 = box;

         for (C_82690114 box3 : list2) {
            d6 = box3.m_08070438(box, d6);
         }

         box = box.m_64578311(0.0, d6, 0.0);
         boolean flag2 = onGround || d4 != d6 && d4 < 0.0;

         for (C_82690114 box4 : list2) {
            d5 = box4.m_02398608(box, d5);
         }

         box = box.m_64578311(d5, 0.0, 0.0);

         for (C_82690114 box5 : list2) {
            d7 = box5.m_03668526(box, d7);
         }

         box = box.m_64578311(0.0, 0.0, d7);
         EventStep event4 = StepListener.onStep(player.f_02077150, StateTypes.PRE);
         if (event4.getStepHeight() > 0.0F && flag2 && (d8 != d5 || d9 != d7)) {
            double d11 = d5;
            double d12 = d6;
            double d13 = d7;
            C_82690114 box6 = box;
            d6 = event4.getStepHeight();
            List<C_82690114> list3 = mc.f_26407825.getCollidingBoundingBoxesCapped(player, box2.m_92810883(d8, d6, d9));
            C_82690114 box7 = box2.m_92810883(d8, 0.0, d9);
            double d14 = d6;

            for (C_82690114 box8 : list3) {
               d14 = box8.m_08070438(box7, d14);
            }

            C_82690114 box9 = box2.m_64578311(0.0, d14, 0.0);
            double d15 = d8;

            for (C_82690114 box10 : list3) {
               d15 = box10.m_02398608(box9, d15);
            }

            box9 = box9.m_64578311(d15, 0.0, 0.0);
            double d16 = d9;

            for (C_82690114 box11 : list3) {
               d16 = box11.m_03668526(box9, d16);
            }

            box9 = box9.m_64578311(0.0, 0.0, d16);
            C_82690114 box12 = box2;
            double d17 = d6;

            for (C_82690114 box13 : list3) {
               d17 = box13.m_08070438(box12, d17);
            }

            box12 = box12.m_64578311(0.0, d17, 0.0);
            double d18 = d8;

            for (C_82690114 box14 : list3) {
               d18 = box14.m_02398608(box12, d18);
            }

            box12 = box12.m_64578311(d18, 0.0, 0.0);
            double d19 = d9;

            for (C_82690114 box15 : list3) {
               d19 = box15.m_03668526(box12, d19);
            }

            box12 = box12.m_64578311(0.0, 0.0, d19);
            if (d15 * d15 + d16 * d16 > d18 * d18 + d19 * d19) {
               d5 = d15;
               d7 = d16;
               d6 = -d14;
               box = box9;
            } else {
               d5 = d18;
               d7 = d19;
               d6 = -d17;
               box = box12;
            }

            for (C_82690114 box16 : list3) {
               d6 = box16.m_08070438(box, d6);
            }

            box = box.m_64578311(0.0, d6, 0.0);
            if (d11 * d11 + d13 * d13 >= d5 * d5 + d7 * d7) {
               d5 = d11;
               d6 = d12;
               d7 = d13;
               box = box6;
            }
         }

         d = (box.f_87518512 + box.f_89130367) / 2.0;
         d2 = box.f_80314167;
         d3 = (box.f_85940458 + box.f_24562106) / 2.0;
         isCollidedHorizontally = d8 != d5 || d9 != d7;
         isCollidedVertically = d4 != d6;
         onGround = isCollidedVertically && d4 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag = false;
         }

         int n2 = C_45510667.m_80489169(d);
         int n3 = C_45510667.m_80489169(d2 - 0.2F);
         int n4 = C_45510667.m_80489169(d3);
         C_32594356 pos = new C_32594356(n2, n3, n4);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (onGround) {
            if (fallDistance > 0.0F) {
               fallDistance = 0.0F;
            }
         } else if (d6 < 0.0) {
            fallDistance = (float)(fallDistance - d6);
         }

         if (d8 != d5) {
            motionX = 0.0;
         }

         if (d9 != d7) {
            motionZ = 0.0;
         }

         if (d4 != d6) {
            if (block instanceof C_35870192) {
               if (player.m_40164672()) {
                  d4 = 0.0;
               } else if (d4 < 0.0) {
                  d4 = -d4;
               }
            } else {
               d4 = 0.0;
            }
         }

         if (player.f_94306729.f_50876584
            && (
               !player.f_94306729.m_09893682(new C_32594356((int)d, 0, (int)d3))
                  || !player.f_94306729.m_41814513(new C_32594356((int)d, 0, (int)d3)).m_78175674()
            )) {
            if (d2 > 0.0) {
               d4 = -0.1;
            } else {
               d4 = 0.0;
            }
         } else {
            d4 -= 0.08;
         }

         d4 *= 0.98F;
         motionX *= f2;
         motionZ *= f2;
         list.add(new C_94584382(d, d2, d3));
      }

      return list;
   }

   public static float getPlayerHealthByMode(StringValue booleansSetting, C_40996800 player) {
      if (mc.f_26407825 == null) {
         return 0.0F;
      } else if (booleansSetting.getSelectedValue().equals("Entity")) {
         return player.getCurrentHealth();
      } else {
         C_73166169 scoreboard = mc.f_26407825.m_63054104();
         if (scoreboard == null) {
            return 0.0F;
         } else if (booleansSetting.getSelectedValue().equals("TabList")) {
            C_30593188 objectiveInDisplaySlot = scoreboard.m_63794212(0);
            return objectiveInDisplaySlot == null ? 0.0F : scoreboard.m_82461954(player.m_37763343().getName(), objectiveInDisplaySlot).m_68168285();
         } else {
            C_30593188 objectiveInDisplaySlot2 = scoreboard.m_63794212(2);
            return objectiveInDisplaySlot2 == null ? 0.0F : scoreboard.m_82461954(player.m_37763343().getName(), objectiveInDisplaySlot2).m_68168285();
         }
      }
   }

   public static void restorePlayerState(double[] doubles) {
      mc.f_28396371.m_70517412(doubles[0], doubles[1], doubles[2]);
      mc.f_28396371.f_59999765 = doubles[3];
      mc.f_28396371.f_90348373 = doubles[4];
      mc.f_28396371.f_88346412 = doubles[5];
      mc.f_28396371.f_24826402 = doubles[6];
      mc.f_28396371.f_35148123 = doubles[7];
      mc.f_28396371.f_21201587 = doubles[8];
      mc.f_28396371.f_47825615 = doubles[9] == 1.0;
      mc.f_28396371.f_76585361 = doubles[10] == 1.0;
      mc.f_28396371.f_80036488 = (float)doubles[11];
   }

   public static double[] predictPlayerPosition(int n, C_57778754 player, double d, double d2, double d3, float f, EventMoveInput event) {
      return predictPlayerPosition(n, player, d, d2, d3, f, event, false);
   }

   public static double[] getInterpolatedEntityPosition(C_74425583 entity) {
      double posX = entity.f_78826675;
      double posY = entity.f_31030949;
      double posZ = entity.f_97691941;
      if (entity instanceof C_54810664) {
         C_54810664 entityOtherPlayerMP = (C_54810664)entity;
         if (entityOtherPlayerMP.f_00652100 > 0) {
            posX = entityOtherPlayerMP.f_78826675 + (entityOtherPlayerMP.f_13718234 - entityOtherPlayerMP.f_78826675) / entityOtherPlayerMP.f_00652100;
            posY = entityOtherPlayerMP.f_31030949 + (entityOtherPlayerMP.f_98729689 - entityOtherPlayerMP.f_31030949) / entityOtherPlayerMP.f_00652100;
            posZ = entityOtherPlayerMP.f_97691941 + (entityOtherPlayerMP.f_25686687 - entityOtherPlayerMP.f_97691941) / entityOtherPlayerMP.f_00652100;
         }
      } else if (entity.f_30673679 > 0) {
         posX = entity.f_78826675 + (entity.f_50328601 - entity.f_78826675) / entity.f_30673679;
         posY = entity.f_31030949 + (entity.f_76898687 - entity.f_31030949) / entity.f_30673679;
         posZ = entity.f_97691941 + (entity.f_20716028 - entity.f_97691941) / entity.f_30673679;
      }

      return new double[]{posX, posY, posZ};
   }

   public static double[] predictTargetPhysicsPosition(C_74425583 entity, int n) {
      double d = C_45510667.m_07556073(entity.realPosX - entity.predictedPosX, -20.0, 20.0);
      double d2 = C_45510667.m_07556073(entity.realPosY - entity.predictedPosY, -20.0, 20.0);
      double d3 = C_45510667.m_07556073(entity.realPosZ - entity.predictedPosZ, -20.0, 20.0);
      double realPosX = entity.realPosX;
      double realPosY = entity.realPosY;
      double realPosZ = entity.realPosZ;
      double predictedPosX = entity.predictedPosX;
      double predictedPosY = entity.predictedPosY;
      double predictedPosZ = entity.predictedPosZ;
      float f = entity.f_89295741 / 2.0F;
      C_82690114 box = new C_82690114(realPosX - f, realPosY, realPosZ - f, realPosX + f, realPosY + entity.f_80245663, realPosZ + f);
      boolean isLikelyOnGround = PlayerInputPredictor.isLikelyOnGround(entity);
      boolean isCollidedHorizontally = entity.f_76585361;
      boolean isCollidedVertically = entity.f_09676126;
      C_94584382 vec = null;
      boolean flag = !isLikelyOnGround;
      if (entity instanceof C_23527099) {
         vec = new C_94584382(0.0, 0.0, 1.0);
         d *= 0.91F;
         d2 *= 0.91F;
      }

      for (int i = 0; i <= n; i++) {
         predictedPosX = realPosX;
         predictedPosY = realPosY;
         predictedPosZ = realPosZ;
         float f2 = 0.91F;
         if (entity instanceof C_23527099 && vec != null) {
            C_23527099 clientPlayer = (C_23527099)entity;
            float zCoord = (float)vec.f_88390642;
            float xCoord = (float)vec.f_96140729;
            if (clientPlayer.m_14571956() && !clientPlayer.m_38054694()) {
               xCoord *= 0.2F;
               zCoord *= 0.2F;
            }

            double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
            if (Math.abs(d) < motionZeroThreshold) {
               d = 0.0;
            }

            if (Math.abs(d3) < motionZeroThreshold) {
               d3 = 0.0;
            }

            if (Math.abs(d2) < motionZeroThreshold) {
               d2 = 0.0;
            }

            if (flag && isLikelyOnGround) {
               d3 = clientPlayer.m_59322099();
               if (clientPlayer.m_27258118(C_26934808.f_92758341)) {
                  d3 += (clientPlayer.m_71815087(C_26934808.f_92758341).m_93377630() + 1) * 0.1F;
               }

               float f3 = clientPlayer.f_50412996 * (float) (Math.PI / 180.0);
               d -= C_45510667.m_61414107(f3) * 0.2F;
               d2 += C_45510667.m_64246150(f3) * 0.2F;
            }

            xCoord *= 0.98F;
            zCoord *= 0.98F;
            if (isLikelyOnGround) {
               f2 = clientPlayer.f_94306729
                     .m_77852500(new C_32594356(C_45510667.m_80489169(realPosX), C_45510667.m_80489169(realPosY) - 1, C_45510667.m_80489169(realPosZ)))
                     .m_41958956()
                     .f_87235200
                  * 0.91F;
            }

            float f4 = 0.16277136F / (f2 * f2 * f2);
            float f5;
            if (isLikelyOnGround) {
               f5 = 0.13000001F * f4;
            } else {
               f5 = clientPlayer.f_12506421;
            }

            float f6 = xCoord * xCoord + zCoord * zCoord;
            if (f6 >= 1.0E-4F) {
               f6 = C_45510667.m_51290972(f6);
               if (f6 < 1.0F) {
                  f6 = 1.0F;
               }

               f6 = f5 / f6;
               xCoord *= f6;
               zCoord *= f6;
               float f7 = C_45510667.m_61414107(clientPlayer.f_80130373 * (float) Math.PI / 180.0F);
               float f8 = C_45510667.m_64246150(clientPlayer.f_80130373 * (float) Math.PI / 180.0F);
               d += xCoord * f8 - zCoord * f7;
               d2 += zCoord * f8 + xCoord * f7;
            }

            f2 = 0.91F;
            if (isLikelyOnGround) {
               f2 = mc.f_26407825
                     .m_77852500(new C_32594356(C_45510667.m_80489169(realPosX), C_45510667.m_80489169(realPosY) - 1, C_45510667.m_80489169(realPosZ)))
                     .m_41958956()
                     .f_87235200
                  * 0.91F;
            }
         } else {
            d = entity.realPosX - entity.predictedPosX;
            d2 = entity.realPosY - entity.predictedPosY;
         }

         double d4 = d;
         double d5 = entity.rotationPitchHead < 75.0F
               && entity instanceof C_40996800
               && ((C_40996800)entity).m_01577449() != null
               && ((C_40996800)entity).m_01577449().m_23235460() instanceof C_71827890
            ? 0.0
            : d3;
         double d6 = d2;
         double d7 = d5;
         List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box.m_92810883(d, d5, d2));
         C_82690114 box2 = box;

         for (C_82690114 box3 : list) {
            d5 = box3.m_08070438(box, d5);
         }

         box = box.m_64578311(0.0, d5, 0.0);
         boolean flag2 = isLikelyOnGround || d7 != d5 && d7 < 0.0;

         for (C_82690114 box4 : list) {
            d4 = box4.m_02398608(box, d4);
         }

         box = box.m_64578311(d4, 0.0, 0.0);

         for (C_82690114 box5 : list) {
            d6 = box5.m_03668526(box, d6);
         }

         box = box.m_64578311(0.0, 0.0, d6);
         if (entity.f_02077150 > 0.0F && flag2 && (d != d4 || d2 != d6)) {
            double d8 = d4;
            double d9 = d5;
            double d10 = d6;
            C_82690114 box6 = box;
            d5 = entity.f_02077150;
            List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box2.m_92810883(d, d5, d2));
            C_82690114 box7 = box2.m_92810883(d, 0.0, d2);
            double d11 = d5;

            for (C_82690114 box8 : list2) {
               d11 = box8.m_08070438(box7, d11);
            }

            C_82690114 box9 = box2.m_64578311(0.0, d11, 0.0);
            double d12 = d;

            for (C_82690114 box10 : list2) {
               d12 = box10.m_02398608(box9, d12);
            }

            box9 = box9.m_64578311(d12, 0.0, 0.0);
            double d13 = d2;

            for (C_82690114 box11 : list2) {
               d13 = box11.m_03668526(box9, d13);
            }

            box9 = box9.m_64578311(0.0, 0.0, d13);
            C_82690114 box12 = box2;
            double d14 = d5;

            for (C_82690114 box13 : list2) {
               d14 = box13.m_08070438(box12, d14);
            }

            box12 = box12.m_64578311(0.0, d14, 0.0);
            double d15 = d;

            for (C_82690114 box14 : list2) {
               d15 = box14.m_02398608(box12, d15);
            }

            box12 = box12.m_64578311(d15, 0.0, 0.0);
            double d16 = d2;

            for (C_82690114 box15 : list2) {
               d16 = box15.m_03668526(box12, d16);
            }

            box12 = box12.m_64578311(0.0, 0.0, d16);
            if (d12 * d12 + d13 * d13 > d15 * d15 + d16 * d16) {
               d4 = d12;
               d6 = d13;
               d5 = -d11;
               box = box9;
            } else {
               d4 = d15;
               d6 = d16;
               d5 = -d14;
               box = box12;
            }

            for (C_82690114 box16 : list2) {
               d5 = box16.m_08070438(box, d5);
            }

            box = box.m_64578311(0.0, d5, 0.0);
            if (d8 * d8 + d10 * d10 >= d4 * d4 + d6 * d6) {
               d4 = d8;
               d5 = d9;
               d6 = d10;
               box = box6;
            }
         }

         realPosX = (box.f_87518512 + box.f_89130367) / 2.0;
         realPosY = box.f_80314167;
         realPosZ = (box.f_85940458 + box.f_24562106) / 2.0;
         isCollidedHorizontally = d != d4 || d2 != d6;
         isCollidedVertically = d7 != d5;
         isLikelyOnGround = isCollidedVertically && d7 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag3 = false;
         }

         int n2 = C_45510667.m_80489169(realPosX);
         int n3 = C_45510667.m_80489169(realPosY - 0.2F);
         int n4 = C_45510667.m_80489169(realPosZ);
         C_32594356 pos = new C_32594356(n2, n3, n4);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d != d4) {
            d = 0.0;
         }

         if (d2 != d6) {
            d2 = 0.0;
         }

         if (d7 != d5) {
            if (block instanceof C_35870192) {
               if (entity.m_40164672()) {
                  d3 = 0.0;
               } else if (d3 < 0.0) {
                  d3 = -d3;
               }
            } else {
               d3 = 0.0;
            }
         }

         if (mc.f_26407825.f_50876584
            && (
               !mc.f_26407825.m_09893682(new C_32594356((int)realPosX, 0, (int)realPosZ))
                  || !mc.f_26407825.m_41814513(new C_32594356((int)realPosX, 0, (int)realPosZ)).m_78175674()
            )) {
            if (realPosY > 0.0) {
               d3 = -0.1;
            } else {
               d3 = 0.0;
            }
         } else {
            d3 -= 0.08;
         }

         d3 *= 0.98F;
         if (entity instanceof C_23527099 && vec != null) {
            d *= f2;
            d2 *= f2;
         }
      }

      return new double[]{realPosX, realPosY, realPosZ, predictedPosX, predictedPosY, predictedPosZ, d, d3, d2, isLikelyOnGround ? 1.0 : 0.0};
   }

   public static ArrayList simulatePlayerSnapshotsHistory(C_57778754 player, ArrayList list, PlayerTickSnapshot playerTickSnapshot, int n, boolean flag) {
      PlayerTickSnapshot playerTickSnapshot2 = playerTickSnapshot;
      double xCoord = playerTickSnapshot.position.f_96140729;
      double yCoord = playerTickSnapshot.position.f_95060918;
      double zCoord = playerTickSnapshot.position.f_88390642;
      double xCoord2 = playerTickSnapshot.motion.f_96140729;
      double yCoord2 = playerTickSnapshot.motion.f_95060918;
      double zCoord2 = playerTickSnapshot.motion.f_88390642;
      boolean jumping = playerTickSnapshot.jumping;
      double prevPosX = player.f_59999765;
      double prevPosY = player.f_90348373;
      double prevPosZ = player.f_88346412;
      boolean onGround = playerTickSnapshot.onGround;
      float moveForward = playerTickSnapshot.moveForward;
      float moveStrafe = playerTickSnapshot.moveStrafe;
      C_82690114 boundingBox = playerTickSnapshot.boundingBox;
      C_82690114 box = new C_82690114(
         boundingBox.f_87518512, boundingBox.f_80314167, boundingBox.f_85940458, boundingBox.f_89130367, boundingBox.f_98553650, boundingBox.f_24562106
      );
      boolean isCollidedHorizontally = player.f_76585361;
      boolean isCollidedVertically = player.f_09676126;
      boolean sprinting = playerTickSnapshot.sprinting;
      float fallDistance = player.f_80036488;
      ArrayList list2 = new ArrayList();

      for (int i = 0; i <= n; i++) {
         if (!list.isEmpty()) {
            playerTickSnapshot2 = (PlayerTickSnapshot)list.get(Math.min(list.size() - 1, i));
         }

         prevPosX = xCoord;
         prevPosY = yCoord;
         prevPosZ = zCoord;
         moveForward = playerTickSnapshot2.moveForward;
         moveStrafe = playerTickSnapshot2.moveStrafe;
         sprinting = playerTickSnapshot2.sprinting;
         jumping = playerTickSnapshot2.jumping;
         boolean sneaking = playerTickSnapshot2.sneaking;
         EventSlowDown event = SlowDownListener.onSlowDown(0.2F, 0.2F);
         if (player.m_14571956() && !player.m_38054694()) {
            moveForward *= event.getStrafeMultiplier();
            moveStrafe *= event.getForwardMultiplier();
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(xCoord2) < motionZeroThreshold) {
            xCoord2 = 0.0;
         }

         if (Math.abs(yCoord2) < motionZeroThreshold) {
            yCoord2 = 0.0;
         }

         if (Math.abs(zCoord2) < motionZeroThreshold) {
            zCoord2 = 0.0;
         }

         if (jumping && onGround) {
            yCoord2 = player.m_59322099();
            if (player.m_27258118(C_26934808.f_92758341)) {
               yCoord2 += (player.m_71815087(C_26934808.f_92758341).m_93377630() + 1) * 0.1F;
            }

            if (sprinting) {
               float f = playerTickSnapshot2.yaw * (float) (Math.PI / 180.0);
               xCoord2 -= C_45510667.m_61414107(f) * 0.2F;
               zCoord2 += C_45510667.m_64246150(f) * 0.2F;
            }
         }

         moveForward *= 0.98F;
         moveStrafe *= 0.98F;
         float f2 = 0.91F;
         if (onGround) {
            f2 = player.f_94306729
                  .m_77852500(new C_32594356(C_45510667.m_80489169(xCoord), C_45510667.m_80489169(yCoord) - 1, C_45510667.m_80489169(zCoord)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         float f3 = 0.16277136F / (f2 * f2 * f2);
         float f4;
         if (onGround) {
            f4 = playerTickSnapshot2.aiMoveSpeed * f3;
         } else {
            f4 = player.getSpeedInAir();
            if (sprinting) {
               f4 = (float)(f4 + player.getSpeedInAir() * 0.3);
            }
         }

         float f5 = moveForward * moveForward + moveStrafe * moveStrafe;
         if (f5 >= 1.0E-4F) {
            f5 = C_45510667.m_51290972(f5);
            if (f5 < 1.0F) {
               f5 = 1.0F;
            }

            f5 = f4 / f5;
            moveForward *= f5;
            moveStrafe *= f5;
            float f6 = C_45510667.m_61414107(playerTickSnapshot2.yaw * (float) Math.PI / 180.0F);
            float f7 = C_45510667.m_64246150(playerTickSnapshot2.yaw * (float) Math.PI / 180.0F);
            xCoord2 += moveForward * f7 - moveStrafe * f6;
            zCoord2 += moveStrafe * f7 + moveForward * f6;
         }

         f2 = 0.91F;
         if (onGround) {
            f2 = mc.f_26407825
                  .m_77852500(new C_32594356(C_45510667.m_80489169(xCoord), C_45510667.m_80489169(yCoord) - 1, C_45510667.m_80489169(zCoord)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         double d = xCoord2;
         double d2 = yCoord2;
         double d3 = zCoord2;
         double d4 = xCoord2;
         double d5 = zCoord2;
         boolean flag2 = sneaking && !flag;
         if (onGround && flag2) {
            double d6;
            for (d6 = 0.05; d != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(d, -1.0, 0.0)).isEmpty(); d4 = d) {
               if (d < d6 && d >= -d6) {
                  d = 0.0;
               } else if (d > 0.0) {
                  d -= d6;
               } else {
                  d += d6;
               }
            }

            for (; d3 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(0.0, -1.0, d3)).isEmpty(); d5 = d3) {
               if (d3 < d6 && d3 >= -d6) {
                  d3 = 0.0;
               } else if (d3 > 0.0) {
                  d3 -= d6;
               } else {
                  d3 += d6;
               }
            }

            for (; d != 0.0 && d3 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(d, -1.0, d3)).isEmpty(); d5 = d3) {
               if (d < d6 && d >= -d6) {
                  d = 0.0;
               } else if (d > 0.0) {
                  d -= d6;
               } else {
                  d += d6;
               }

               d4 = d;
               if (d3 < d6 && d3 >= -d6) {
                  d3 = 0.0;
               } else if (d3 > 0.0) {
                  d3 -= d6;
               } else {
                  d3 += d6;
               }
            }
         }

         List<C_82690114> list3 = mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_92810883(d, yCoord2, d3));
         C_82690114 box2 = box;

         for (C_82690114 box3 : list3) {
            d2 = box3.m_08070438(box, d2);
         }

         box = box.m_64578311(0.0, d2, 0.0);
         boolean flag4 = onGround || yCoord2 != d2 && yCoord2 < 0.0;

         for (C_82690114 box4 : list3) {
            d = box4.m_02398608(box, d);
         }

         box = box.m_64578311(d, 0.0, 0.0);

         for (C_82690114 box5 : list3) {
            d3 = box5.m_03668526(box, d3);
         }

         box = box.m_64578311(0.0, 0.0, d3);
         EventStep event2 = StepListener.onStep(player.f_02077150, StateTypes.PRE);
         if (event2.getStepHeight() > 0.0F && flag4 && (d4 != d || d5 != d3)) {
            double d7 = d;
            double d8 = d2;
            double d9 = d3;
            C_82690114 box6 = box;
            d2 = event2.getStepHeight();
            List<C_82690114> list4 = mc.f_26407825.getCollidingBoundingBoxesCapped(player, box2.m_92810883(d4, d2, d5));
            C_82690114 box7 = box2.m_92810883(d4, 0.0, d5);
            double d10 = d2;

            for (C_82690114 box8 : list4) {
               d10 = box8.m_08070438(box7, d10);
            }

            C_82690114 box9 = box2.m_64578311(0.0, d10, 0.0);
            double d11 = d4;

            for (C_82690114 box10 : list4) {
               d11 = box10.m_02398608(box9, d11);
            }

            box9 = box9.m_64578311(d11, 0.0, 0.0);
            double d12 = d5;

            for (C_82690114 box11 : list4) {
               d12 = box11.m_03668526(box9, d12);
            }

            box9 = box9.m_64578311(0.0, 0.0, d12);
            C_82690114 box12 = box2;
            double d13 = d2;

            for (C_82690114 box13 : list4) {
               d13 = box13.m_08070438(box12, d13);
            }

            box12 = box12.m_64578311(0.0, d13, 0.0);
            double d14 = d4;

            for (C_82690114 box14 : list4) {
               d14 = box14.m_02398608(box12, d14);
            }

            box12 = box12.m_64578311(d14, 0.0, 0.0);
            double d15 = d5;

            for (C_82690114 box15 : list4) {
               d15 = box15.m_03668526(box12, d15);
            }

            box12 = box12.m_64578311(0.0, 0.0, d15);
            if (d11 * d11 + d12 * d12 > d14 * d14 + d15 * d15) {
               d = d11;
               d3 = d12;
               d2 = -d10;
               box = box9;
            } else {
               d = d14;
               d3 = d15;
               d2 = -d13;
               box = box12;
            }

            for (C_82690114 box16 : list4) {
               d2 = box16.m_08070438(box, d2);
            }

            box = box.m_64578311(0.0, d2, 0.0);
            if (d7 * d7 + d9 * d9 >= d * d + d3 * d3) {
               d = d7;
               d2 = d8;
               d3 = d9;
               box = box6;
            }
         }

         xCoord = (box.f_87518512 + box.f_89130367) / 2.0;
         yCoord = box.f_80314167;
         zCoord = (box.f_85940458 + box.f_24562106) / 2.0;
         isCollidedHorizontally = d4 != d || d5 != d3;
         isCollidedVertically = yCoord2 != d2;
         onGround = isCollidedVertically && yCoord2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag3 = false;
         }

         int n2 = C_45510667.m_80489169(xCoord);
         int n3 = C_45510667.m_80489169(yCoord - 0.2F);
         int n4 = C_45510667.m_80489169(zCoord);
         C_32594356 pos = new C_32594356(n2, n3, n4);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (onGround) {
            if (fallDistance > 0.0F) {
               fallDistance = 0.0F;
            }
         } else if (d2 < 0.0) {
            fallDistance = (float)(fallDistance - d2);
         }

         if (d4 != d) {
            xCoord2 = 0.0;
         }

         if (d5 != d3) {
            zCoord2 = 0.0;
         }

         if (yCoord2 != d2) {
            if (block instanceof C_35870192) {
               if (playerTickSnapshot2.sneaking) {
                  yCoord2 = 0.0;
               } else if (yCoord2 < 0.0) {
                  yCoord2 = -yCoord2;
               }
            } else {
               yCoord2 = 0.0;
            }
         }

         if (player.f_94306729.f_50876584
            && (
               !player.f_94306729.m_09893682(new C_32594356((int)xCoord, 0, (int)zCoord))
                  || !player.f_94306729.m_41814513(new C_32594356((int)xCoord, 0, (int)zCoord)).m_78175674()
            )) {
            if (yCoord > 0.0) {
               yCoord2 = -0.1;
            } else {
               yCoord2 = 0.0;
            }
         } else {
            yCoord2 -= 0.08;
         }

         yCoord2 *= 0.98F;
         xCoord2 *= f2;
         zCoord2 *= f2;
         list2.add(
            new double[]{
               xCoord,
               yCoord,
               zCoord,
               prevPosX,
               prevPosY,
               prevPosZ,
               xCoord2,
               yCoord2,
               zCoord2,
               onGround ? 1.0 : 0.0,
               isCollidedHorizontally ? 1.0 : 0.0,
               fallDistance
            }
         );
      }

      return list2;
   }

   public static double[] predictPlayerPosition(int n, C_57778754 player, boolean flag) {
      return predictPlayerPosition(n, player, player.f_80130373, flag);
   }

   public static double[] simulatePlayerSnapshotsFinal(C_57778754 player, ArrayList list, int n, boolean flag) {
      PlayerTickSnapshot playerTickSnapshot = (PlayerTickSnapshot)list.get(0);
      double xCoord = playerTickSnapshot.position.f_96140729;
      double yCoord = playerTickSnapshot.position.f_95060918;
      double zCoord = playerTickSnapshot.position.f_88390642;
      double xCoord2 = playerTickSnapshot.motion.f_96140729;
      double yCoord2 = playerTickSnapshot.motion.f_95060918;
      double zCoord2 = playerTickSnapshot.motion.f_88390642;
      boolean jumping = playerTickSnapshot.jumping;
      double prevPosX = player.f_59999765;
      double prevPosY = player.f_90348373;
      double prevPosZ = player.f_88346412;
      boolean onGround = playerTickSnapshot.onGround;
      float moveForward = playerTickSnapshot.moveForward;
      float moveStrafe = playerTickSnapshot.moveStrafe;
      C_82690114 boundingBox = playerTickSnapshot.boundingBox;
      C_82690114 box = new C_82690114(
         boundingBox.f_87518512, boundingBox.f_80314167, boundingBox.f_85940458, boundingBox.f_89130367, boundingBox.f_98553650, boundingBox.f_24562106
      );
      boolean isCollidedHorizontally = player.f_76585361;
      boolean isCollidedVertically = player.f_09676126;
      boolean sprinting = playerTickSnapshot.sprinting;
      float fallDistance = player.f_80036488;

      for (int i = 0; i <= n; i++) {
         playerTickSnapshot = (PlayerTickSnapshot)list.get(Math.min(list.size() - 1, i));
         prevPosX = xCoord;
         prevPosY = yCoord;
         prevPosZ = zCoord;
         moveForward = playerTickSnapshot.moveForward;
         moveStrafe = playerTickSnapshot.moveStrafe;
         sprinting = playerTickSnapshot.sprinting;
         jumping = playerTickSnapshot.jumping;
         boolean sneaking = playerTickSnapshot.sneaking;
         EventSlowDown event = SlowDownListener.onSlowDown(0.2F, 0.2F);
         if (player.m_14571956() && !player.m_38054694()) {
            moveForward *= event.getStrafeMultiplier();
            moveStrafe *= event.getForwardMultiplier();
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(xCoord2) < motionZeroThreshold) {
            xCoord2 = 0.0;
         }

         if (Math.abs(yCoord2) < motionZeroThreshold) {
            yCoord2 = 0.0;
         }

         if (Math.abs(zCoord2) < motionZeroThreshold) {
            zCoord2 = 0.0;
         }

         if (jumping && onGround) {
            yCoord2 = player.m_59322099();
            if (player.m_27258118(C_26934808.f_92758341)) {
               yCoord2 += (player.m_71815087(C_26934808.f_92758341).m_93377630() + 1) * 0.1F;
            }

            if (sprinting) {
               float f = playerTickSnapshot.yaw * (float) (Math.PI / 180.0);
               xCoord2 -= C_45510667.m_61414107(f) * 0.2F;
               zCoord2 += C_45510667.m_64246150(f) * 0.2F;
            }
         }

         moveForward *= 0.98F;
         moveStrafe *= 0.98F;
         float f2 = 0.91F;
         if (onGround) {
            f2 = player.f_94306729
                  .m_77852500(new C_32594356(C_45510667.m_80489169(xCoord), C_45510667.m_80489169(yCoord) - 1, C_45510667.m_80489169(zCoord)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         float f3 = 0.16277136F / (f2 * f2 * f2);
         float f4;
         if (onGround) {
            f4 = playerTickSnapshot.aiMoveSpeed * f3;
         } else {
            f4 = player.getSpeedInAir();
            if (sprinting) {
               f4 = (float)(f4 + player.getSpeedInAir() * 0.3);
            }
         }

         float f5 = moveForward * moveForward + moveStrafe * moveStrafe;
         if (f5 >= 1.0E-4F) {
            f5 = C_45510667.m_51290972(f5);
            if (f5 < 1.0F) {
               f5 = 1.0F;
            }

            f5 = f4 / f5;
            moveForward *= f5;
            moveStrafe *= f5;
            float f6 = C_45510667.m_61414107(playerTickSnapshot.yaw * (float) Math.PI / 180.0F);
            float f7 = C_45510667.m_64246150(playerTickSnapshot.yaw * (float) Math.PI / 180.0F);
            xCoord2 += moveForward * f7 - moveStrafe * f6;
            zCoord2 += moveStrafe * f7 + moveForward * f6;
         }

         f2 = 0.91F;
         if (onGround) {
            f2 = mc.f_26407825
                  .m_77852500(new C_32594356(C_45510667.m_80489169(xCoord), C_45510667.m_80489169(yCoord) - 1, C_45510667.m_80489169(zCoord)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         double d = xCoord2;
         double d2 = yCoord2;
         double d3 = zCoord2;
         double d4 = xCoord2;
         double d5 = zCoord2;
         boolean flag2 = sneaking && !flag;
         if (onGround && flag2) {
            double d6;
            for (d6 = 0.05; d != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(d, -1.0, 0.0)).isEmpty(); d4 = d) {
               if (d < d6 && d >= -d6) {
                  d = 0.0;
               } else if (d > 0.0) {
                  d -= d6;
               } else {
                  d += d6;
               }
            }

            for (; d3 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(0.0, -1.0, d3)).isEmpty(); d5 = d3) {
               if (d3 < d6 && d3 >= -d6) {
                  d3 = 0.0;
               } else if (d3 > 0.0) {
                  d3 -= d6;
               } else {
                  d3 += d6;
               }
            }

            for (; d != 0.0 && d3 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_64578311(d, -1.0, d3)).isEmpty(); d5 = d3) {
               if (d < d6 && d >= -d6) {
                  d = 0.0;
               } else if (d > 0.0) {
                  d -= d6;
               } else {
                  d += d6;
               }

               d4 = d;
               if (d3 < d6 && d3 >= -d6) {
                  d3 = 0.0;
               } else if (d3 > 0.0) {
                  d3 -= d6;
               } else {
                  d3 += d6;
               }
            }
         }

         List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(player, box.m_92810883(d, yCoord2, d3));
         C_82690114 box2 = box;

         for (C_82690114 box3 : list2) {
            d2 = box3.m_08070438(box, d2);
         }

         box = box.m_64578311(0.0, d2, 0.0);
         boolean flag4 = onGround || yCoord2 != d2 && yCoord2 < 0.0;

         for (C_82690114 box4 : list2) {
            d = box4.m_02398608(box, d);
         }

         box = box.m_64578311(d, 0.0, 0.0);

         for (C_82690114 box5 : list2) {
            d3 = box5.m_03668526(box, d3);
         }

         box = box.m_64578311(0.0, 0.0, d3);
         EventStep event2 = StepListener.onStep(player.f_02077150, StateTypes.PRE);
         if (event2.getStepHeight() > 0.0F && flag4 && (d4 != d || d5 != d3)) {
            double d7 = d;
            double d8 = d2;
            double d9 = d3;
            C_82690114 box6 = box;
            d2 = event2.getStepHeight();
            List<C_82690114> list3 = mc.f_26407825.getCollidingBoundingBoxesCapped(player, box2.m_92810883(d4, d2, d5));
            C_82690114 box7 = box2.m_92810883(d4, 0.0, d5);
            double d10 = d2;

            for (C_82690114 box8 : list3) {
               d10 = box8.m_08070438(box7, d10);
            }

            C_82690114 box9 = box2.m_64578311(0.0, d10, 0.0);
            double d11 = d4;

            for (C_82690114 box10 : list3) {
               d11 = box10.m_02398608(box9, d11);
            }

            box9 = box9.m_64578311(d11, 0.0, 0.0);
            double d12 = d5;

            for (C_82690114 box11 : list3) {
               d12 = box11.m_03668526(box9, d12);
            }

            box9 = box9.m_64578311(0.0, 0.0, d12);
            C_82690114 box12 = box2;
            double d13 = d2;

            for (C_82690114 box13 : list3) {
               d13 = box13.m_08070438(box12, d13);
            }

            box12 = box12.m_64578311(0.0, d13, 0.0);
            double d14 = d4;

            for (C_82690114 box14 : list3) {
               d14 = box14.m_02398608(box12, d14);
            }

            box12 = box12.m_64578311(d14, 0.0, 0.0);
            double d15 = d5;

            for (C_82690114 box15 : list3) {
               d15 = box15.m_03668526(box12, d15);
            }

            box12 = box12.m_64578311(0.0, 0.0, d15);
            if (d11 * d11 + d12 * d12 > d14 * d14 + d15 * d15) {
               d = d11;
               d3 = d12;
               d2 = -d10;
               box = box9;
            } else {
               d = d14;
               d3 = d15;
               d2 = -d13;
               box = box12;
            }

            for (C_82690114 box16 : list3) {
               d2 = box16.m_08070438(box, d2);
            }

            box = box.m_64578311(0.0, d2, 0.0);
            if (d7 * d7 + d9 * d9 >= d * d + d3 * d3) {
               d = d7;
               d2 = d8;
               d3 = d9;
               box = box6;
            }
         }

         xCoord = (box.f_87518512 + box.f_89130367) / 2.0;
         yCoord = box.f_80314167;
         zCoord = (box.f_85940458 + box.f_24562106) / 2.0;
         isCollidedHorizontally = d4 != d || d5 != d3;
         isCollidedVertically = yCoord2 != d2;
         onGround = isCollidedVertically && yCoord2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean flag3 = false;
         }

         int n2 = C_45510667.m_80489169(xCoord);
         int n3 = C_45510667.m_80489169(yCoord - 0.2F);
         int n4 = C_45510667.m_80489169(zCoord);
         C_32594356 pos = new C_32594356(n2, n3, n4);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (onGround) {
            if (fallDistance > 0.0F) {
               fallDistance = 0.0F;
            }
         } else if (d2 < 0.0) {
            fallDistance = (float)(fallDistance - d2);
         }

         if (d4 != d) {
            xCoord2 = 0.0;
         }

         if (d5 != d3) {
            zCoord2 = 0.0;
         }

         if (yCoord2 != d2) {
            if (block instanceof C_35870192) {
               if (playerTickSnapshot.sneaking) {
                  yCoord2 = 0.0;
               } else if (yCoord2 < 0.0) {
                  yCoord2 = -yCoord2;
               }
            } else {
               yCoord2 = 0.0;
            }
         }

         if (player.f_94306729.f_50876584
            && (
               !player.f_94306729.m_09893682(new C_32594356((int)xCoord, 0, (int)zCoord))
                  || !player.f_94306729.m_41814513(new C_32594356((int)xCoord, 0, (int)zCoord)).m_78175674()
            )) {
            if (yCoord > 0.0) {
               yCoord2 = -0.1;
            } else {
               yCoord2 = 0.0;
            }
         } else {
            yCoord2 -= 0.08;
         }

         yCoord2 *= 0.98F;
         xCoord2 *= f2;
         zCoord2 *= f2;
      }

      return new double[]{
         xCoord,
         yCoord,
         zCoord,
         prevPosX,
         prevPosY,
         prevPosZ,
         xCoord2,
         yCoord2,
         zCoord2,
         onGround ? 1.0 : 0.0,
         isCollidedHorizontally ? 1.0 : 0.0,
         fallDistance
      };
   }
}
