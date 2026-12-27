package net.augustus.utils.combat;

import java.util.ArrayList;
import java.util.HashMap;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.rotation.EntityBoundsUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class CombatOptimizationUtil implements MC {
   public static Vec3d getPredictedEntityPosition(Entity entity) {
      if (entity instanceof LivingEntity) {
         LivingEntity entity2 = (LivingEntity)entity;
         return entity2.lerpSteps > 0
            ? new Vec3d(
               entity2.x + (entity2.lerpX - entity2.x) / entity2.lerpSteps,
               entity2.y + (entity2.lerpY - entity2.y) / entity2.lerpSteps,
               entity2.z + (entity2.lerpZ - entity2.z) / entity2.lerpSteps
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

   public static boolean shouldReduceSprintKnockback(Entity entity, float f) {
      Vec3d vec = PlayerUtil.predictNextTickWithAttack(true, entity, f).add(0.0, mc.player.getEyeHeight(), 0.0);
      Vec3d vec2 = PlayerUtil.predictNextTickWithAttack(false, entity, f).add(0.0, mc.player.getEyeHeight(), 0.0);
      float collisionBorderSize = entity.getPickRadius();
      Box box = EntityBoundsUtil.createPlayerBoundingBox(getPredictedEntityPosition(entity), false)
         .grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
      Vec3d vec4 = new Vec3d(
         MathHelper.clamp(vec.x, box.minX, box.maxX), MathHelper.clamp(vec.y, box.minY, box.maxY), MathHelper.clamp(vec.z, box.minZ, box.maxZ)
      );
      Vec3d vec5 = new Vec3d(
         MathHelper.clamp(vec2.x, box.minX, box.maxX), MathHelper.clamp(vec2.y, box.minY, box.maxY), MathHelper.clamp(vec2.z, box.minZ, box.maxZ)
      );
      return vec.distanceTo(vec4) >= vec2.distanceTo(vec5);
   }

   public static int chooseOptimalClickCount(ArrayList list, int n, double d, double d2) {
      double d3 = d2 / 20.0;
      int n2 = (Integer)list.get(0);
      int n3 = computeMaxZeroTicks(list.size(), d, d3);
      int n4 = 0;
      int n5 = 0;
      int n6 = 0;
      int n7 = 0;
      double d4 = 0.0;
      double d5 = 0.0;

      for (int n8 : (Iterable<Integer>)(Iterable)list) {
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

      for (int n9 : (Iterable<Integer>)(Iterable)list) {
         d5 += Math.pow(n9 - d4, 2.0);
      }

      d5 = Math.sqrt(d5 / list.size());
      n3++;
      ArrayList list2 = new ArrayList();
      HashMap map = new HashMap();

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

            for (int n10 : (Iterable<Integer>)(Iterable)list) {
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

         for (int n12 : (Iterable<Integer>)(Iterable)map.keySet()) {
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
         ArrayList list3 = new ArrayList();
         if (list2.size() > 1) {
            for (int j = 0; j < list2.size(); j++) {
               int n13 = (Integer)list2.get(j);
               if (n13 == 0) {
                  list2.remove(j);
               }
            }
         }

         for (int n14 : (Iterable<Integer>)(Iterable)list2) {
            if (n14 != 0 || list2.size() == 1) {
               list3.add(n14);
            }
         }

         if (list3.size() > 1) {
            for (int n15 : (Iterable<Integer>)(Iterable)list3) {
               if (n2 != n15) {
                  return n15;
               }
            }
         }

         return (Integer)list3.get(0);
      }
   }
}
