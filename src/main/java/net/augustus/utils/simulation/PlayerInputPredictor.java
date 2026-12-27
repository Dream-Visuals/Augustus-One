package net.augustus.utils.simulation;

import java.util.HashMap;
import java.util.Map.Entry;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.math.FastTrigTable;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class PlayerInputPredictor implements MC {
   public static boolean isLikelyOnGround(LivingEntity entity) {
      double d = entity.realPosY - entity.predictedPosY;
      double d2 = entity.realPosX - entity.predictedPosX;
      double d3 = entity.realPosZ - entity.predictedPosZ;
      d -= 0.08;
      d *= 0.98F;
      float f = entity.width / 2.0F;
      Box box = new Box(entity.realPosX - f, entity.realPosY, entity.realPosZ - f, entity.realPosX + f, entity.realPosY + entity.height, entity.realPosZ + f);
      double d4 = d;

      for (Box box2 : (Iterable<Box>)(Iterable)mc.world.getCollidingBoundingBoxesCapped(entity, box.expanded(d2, d, d3))) {
         d = box2.intersectY(box, d);
      }

      box = box.moved(0.0, d, 0.0);
      return d4 != d && d4 < 0.0 || d == d;
   }

   public static Vec3d estimateMovementInput(ClientPlayerEntity clientPlayer) {
      if (EntityMovementPredictor.hasInvalidPositionHistory(clientPlayer)) {
         return null;
      }

      HashMap map = computeCandidateVelocities(clientPlayer, 0.2F);
      Vec3d vec = new Vec3d(
         MathHelper.clamp(clientPlayer.realPosX - clientPlayer.predictedPosX, -20.0, 20.0),
         MathHelper.clamp(clientPlayer.y - clientPlayer.prevY, -20.0, 20.0),
         MathHelper.clamp(clientPlayer.realPosY - clientPlayer.predictedPosY, -20.0, 20.0)
      );
      double d = Double.MAX_VALUE;
      Vec3d vec2 = null;
      Object obj = null;

      for (Entry entry : (Iterable<Entry>)(Iterable)map.entrySet()) {
         double d2 = ((Vec3d)entry.getKey()).distanceToXZ(vec);
         if (d2 < d) {
            d = d2;
            vec2 = (Vec3d)entry.getValue();
            obj = (Vec3d)entry.getKey();
         }
      }

      if (vec2 == null) {
         System.err.println("Sth went really wrong in prediction...");
         return null;
      } else {
         return vec2;
      }
   }

   public static Vec3d normalizeMoveInput(ClientPlayerEntity clientPlayer, Vec3d vec) {
      float f;
      float f2;
      if (clientPlayer.isSneaking()) {
         f = (float)(vec.x * 0.3F);
         f2 = (float)(vec.z * 0.3F);
      } else {
         f = Math.min(Math.max(-1.0F, (float)Math.round(vec.x)), 1.0F);
         f2 = Math.min(Math.max(-1.0F, (float)Math.round(vec.z)), 1.0F);
      }

      if (clientPlayer.isSwordBlocking()) {
         f *= 0.2F;
         f2 *= 0.2F;
      }

      Vec3d vec2 = new Vec3d(f, 0.0, f2);
      vec2 = vec2.scale(0.98F);
      vec2 = new Vec3d((float)vec2.x, (float)vec2.y, (float)vec2.z);
      if (vec2.lengthSquared() > 1.0) {
         double d = Math.sqrt(vec2.x * vec2.x + vec2.y * vec2.y + vec2.z * vec2.z);
         vec2 = new Vec3d(vec2.x / d, vec2.y / d, vec2.z / d);
      }

      return vec2;
   }

   public static Vec3d rotateInputVector(Vec3d vec, float f, float f2) {
      float f3 = FastTrigTable.sin(f2 * (float) (Math.PI / 180.0));
      float f4 = FastTrigTable.cos(f2 * (float) (Math.PI / 180.0));
      double d = vec.x * f4 - vec.z * f3;
      double d2 = vec.z * f4 + vec.x * f3;
      return new Vec3d(d * f, 0.0, d2 * f);
   }

   public static HashMap computeCandidateVelocities(ClientPlayerEntity clientPlayer, float f) {
      HashMap map = new HashMap();

      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            Vec3d vec = new Vec3d(i, 0.0, j);
            map.put(rotateInputVector(normalizeMoveInput(clientPlayer, vec), f, clientPlayer.yaw), vec);
         }
      }

      return map;
   }
}
