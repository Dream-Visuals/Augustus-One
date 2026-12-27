package net.augustus.utils.combat;

import java.util.ArrayList;
import java.util.HashMap;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.rotation.EntityBoundsUtil;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

public class CombatOptimizationUtil implements MC {
   public static C_94584382 getPredictedEntityPosition(C_42232651 entity) {
      if (entity instanceof C_74425583) {
         C_74425583 entity2 = (C_74425583)entity;
         return entity2.f_30673679 > 0
            ? new C_94584382(
               entity2.f_78826675 + (entity2.f_50328601 - entity2.f_78826675) / entity2.f_30673679,
               entity2.f_31030949 + (entity2.f_76898687 - entity2.f_31030949) / entity2.f_30673679,
               entity2.f_97691941 + (entity2.f_20716028 - entity2.f_97691941) / entity2.f_30673679
            )
            : entity.getInterpolatedPos(1.0F);
      } else {
         return entity.getInterpolatedPos(1.0F);
      }
   }

   private static int computeMaxZeroTicks(int n, double d, double d2) {
      byte b = 1;
      double d3 = n * (1.0 - d2 / b);
      double d4 = n / 2.0 * (1.0 - Math.sqrt(1.0 - 4.0 * d * d / (b * b)));
      if (!Double.isFinite(d4)) {
         d4 = n / 2.0;
      }

      return (int)Math.ceil(Math.max(d3, d4));
   }

   public static boolean shouldReduceSprintKnockback(C_42232651 entity, float f) {
      C_94584382 vec = PlayerUtil.predictNextTickWithAttack(true, entity, f).m_88858529(0.0, mc.f_28396371.m_75246573(), 0.0);
      C_94584382 vec2 = PlayerUtil.predictNextTickWithAttack(false, entity, f).m_88858529(0.0, mc.f_28396371.m_75246573(), 0.0);
      float collisionBorderSize = entity.m_27118460();
      C_82690114 box = EntityBoundsUtil.createPlayerBoundingBox(getPredictedEntityPosition(entity), false)
         .m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
      C_94584382 vec4 = new C_94584382(
         C_45510667.m_07556073(vec.f_96140729, box.f_87518512, box.f_89130367),
         C_45510667.m_07556073(vec.f_95060918, box.f_80314167, box.f_98553650),
         C_45510667.m_07556073(vec.f_88390642, box.f_85940458, box.f_24562106)
      );
      C_94584382 vec5 = new C_94584382(
         C_45510667.m_07556073(vec2.f_96140729, box.f_87518512, box.f_89130367),
         C_45510667.m_07556073(vec2.f_95060918, box.f_80314167, box.f_98553650),
         C_45510667.m_07556073(vec2.f_88390642, box.f_85940458, box.f_24562106)
      );
      return vec.m_74339345(vec4) >= vec2.m_74339345(vec5);
   }

   public static int chooseOptimalClickCount(ArrayList<Integer> list, int n, double d, double d2) {
      double d3 = d2 / 20.0;
      int n2 = (Integer)list.get(0);
      int n3 = computeMaxZeroTicks(list.size(), d, d3);
      int n4 = 0;
      int n5 = 0;
      int n6 = 0;
      int n7 = 0;
      double d4 = 0.0;
      double d5 = 0.0;

      for (int n8 : list) {
         switch (n8) {
            case 0:
               n4++;
               break;
            case 1:
               n5++;
               break;
            case 2:
               n6++;
         }

         n7 += n8;
      }

      if (list.size() > n) {
         switch (n2) {
            case 0:
               n4--;
               break;
            case 1:
               n5--;
               break;
            case 2:
               n6--;
         }

         n7 -= n2;
         list.remove(0);
      }

      d4 = (double)n7 / list.size();

      for (int n9 : list) {
         d5 += Math.pow(n9 - d4, 2.0);
      }

      d5 = Math.sqrt(d5 / list.size());
      n3++;
      ArrayList<Integer> list2 = new ArrayList();
      HashMap<Integer, Object> map = new HashMap();

      for (int i = 0; i < 3; i++) {
         if (i != 0 || n4 < n3) {
            switch (i) {
               case 0:
                  n4++;
                  break;
               case 1:
                  n5++;
                  break;
               case 2:
                  n6++;
            }

            n7 += i;
            list.add(i);
            double d6 = (double)n7 / list.size();
            double d7 = 0.0;

            for (int n10 : list) {
               d7 += Math.pow(n10 - d6, 2.0);
            }

            d7 = Math.sqrt(d7 / list.size());
            if (d6 <= d3 && d7 >= d) {
               list2.add(i);
            }

            double d8 = d4 - d6;
            double d9 = d7 - d5;
            if (d4 > d3 && d5 < d) {
               if (d6 < d3) {
                  map.put(i, (d8 + d9) * 2.0);
               } else {
                  map.put(i, d8 + d9);
               }
            } else if (d4 > d3) {
               map.put(i, d9);
            } else {
               map.put(i, d8);
            }

            switch (i) {
               case 0:
                  n4--;
                  break;
               case 1:
                  n5--;
                  break;
               case 2:
                  n6--;
            }

            n7 -= i;
            list.remove(list.size() - 1);
         }
      }

      if (list2.isEmpty()) {
         System.out.println("Try to find best number");
         double d10 = -1337.0;
         int n11 = 1;
         boolean flag = true;

         for (int n12 : map.keySet()) {
            double d11 = (Double)map.get(n12);
            if (d11 > 0.0 && d11 > d10) {
               d10 = d11;
               n11 = n12;
               flag = false;
            }
         }

         if (flag) {
            System.out.println("Fucking no number found!");
         }

         return n11;
      } else {
         ArrayList<Integer> list3 = new ArrayList();
         if (list2.size() > 1) {
            for (int j = 0; j < list2.size(); j++) {
               int n13 = (Integer)list2.get(j);
               if (n13 == 0) {
                  list2.remove(j);
               }
            }
         }

         for (int n14 : list2) {
            if (n14 != 0 || list2.size() == 1) {
               list3.add(n14);
            }
         }

         if (list3.size() > 1) {
            for (int n15 : list3) {
               if (n2 != n15) {
                  return n15;
               }
            }
         }

         return (Integer)list3.get(0);
      }
   }
}
