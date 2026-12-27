package net.augustus.utils.simulation;

import java.util.HashMap;
import java.util.Map.Entry;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.math.FastTrigTable;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

public class PlayerInputPredictor implements MC {
   public static boolean isLikelyOnGround(C_74425583 entity) {
      double d = entity.realPosY - entity.predictedPosY;
      double d2 = entity.realPosX - entity.predictedPosX;
      double d3 = entity.realPosZ - entity.predictedPosZ;
      d -= 0.08;
      d *= 0.98F;
      float f = entity.f_89295741 / 2.0F;
      C_82690114 box = new C_82690114(
         entity.realPosX - f, entity.realPosY, entity.realPosZ - f, entity.realPosX + f, entity.realPosY + entity.f_80245663, entity.realPosZ + f
      );
      double d4 = d;

      for (C_82690114 box2 : mc.f_26407825.getCollidingBoundingBoxesCapped(entity, box.m_92810883(d2, d, d3))) {
         d = box2.m_08070438(box, d);
      }

      box = box.m_64578311(0.0, d, 0.0);
      return d4 != d && d4 < 0.0 || d == d;
   }

   public static C_94584382 estimateMovementInput(C_23527099 clientPlayer) {
      if (EntityMovementPredictor.hasInvalidPositionHistory(clientPlayer)) {
         return null;
      } else {
         HashMap map = computeCandidateVelocities(clientPlayer, 0.2F);
         C_94584382 vec = new C_94584382(
            C_45510667.m_07556073(clientPlayer.realPosX - clientPlayer.predictedPosX, -20.0, 20.0),
            C_45510667.m_07556073(clientPlayer.f_31030949 - clientPlayer.f_93723721, -20.0, 20.0),
            C_45510667.m_07556073(clientPlayer.realPosY - clientPlayer.predictedPosY, -20.0, 20.0)
         );
         double d = Double.MAX_VALUE;
         C_94584382 vec2 = null;
         Object obj = null;

         for (Entry entry : (Iterable<Entry>)map.entrySet()) {
            double d2 = ((C_94584382)entry.getKey()).distanceToXZ(vec);
            if (d2 < d) {
               d = d2;
               vec2 = (C_94584382)entry.getValue();
               obj = (C_94584382)entry.getKey();
            }
         }

         if (vec2 == null) {
            System.err.println("Sth went really wrong in prediction...");
            return null;
         } else {
            return vec2;
         }
      }
   }

   public static C_94584382 normalizeMoveInput(C_23527099 clientPlayer, C_94584382 vec) {
      float f;
      float f2;
      if (clientPlayer.m_40164672()) {
         f = (float)(vec.f_96140729 * 0.3F);
         f2 = (float)(vec.f_88390642 * 0.3F);
      } else {
         f = Math.min(Math.max(-1.0F, (float)Math.round(vec.f_96140729)), 1.0F);
         f2 = Math.min(Math.max(-1.0F, (float)Math.round(vec.f_88390642)), 1.0F);
      }

      if (clientPlayer.m_12809585()) {
         f *= 0.2F;
         f2 *= 0.2F;
      }

      C_94584382 vec2 = new C_94584382(f, 0.0, f2);
      vec2 = vec2.scale(0.98F);
      vec2 = new C_94584382((float)vec2.f_96140729, (float)vec2.f_95060918, (float)vec2.f_88390642);
      if (vec2.lengthSquared() > 1.0) {
         double d = Math.sqrt(vec2.f_96140729 * vec2.f_96140729 + vec2.f_95060918 * vec2.f_95060918 + vec2.f_88390642 * vec2.f_88390642);
         vec2 = new C_94584382(vec2.f_96140729 / d, vec2.f_95060918 / d, vec2.f_88390642 / d);
      }

      return vec2;
   }

   public static C_94584382 rotateInputVector(C_94584382 vec, float f, float f2) {
      float f3 = FastTrigTable.sin(f2 * (float) (Math.PI / 180.0));
      float f4 = FastTrigTable.cos(f2 * (float) (Math.PI / 180.0));
      double d = vec.f_96140729 * f4 - vec.f_88390642 * f3;
      double d2 = vec.f_88390642 * f4 + vec.f_96140729 * f3;
      return new C_94584382(d * f, 0.0, d2 * f);
   }

   public static HashMap computeCandidateVelocities(C_23527099 clientPlayer, float f) {
      HashMap map = new HashMap();

      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            C_94584382 vec = new C_94584382(i, 0.0, j);
            map.put(rotateInputVector(normalizeMoveInput(clientPlayer, vec), f, clientPlayer.f_80130373), vec);
         }
      }

      return map;
   }
}
