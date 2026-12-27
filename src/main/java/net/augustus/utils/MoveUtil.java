package net.augustus.utils;

import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventMoveEntity;
import net.augustus.utils.interfaces.MC;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.util.math.MathHelper;

public class MoveUtil implements MC {
   public static final double JUMP_MOTION_Y = 0.42F;

   public static double getJumpMotion(double d) {
      return mc.player.hasStatusEffect(StatusEffect.JUMP_BOOST) ? d + (mc.player.getEffectInstance(StatusEffect.JUMP_BOOST).getAmplifier() + 1) * 0.1F : d;
   }

   public static float getMovementYaw() {
      return ClientManagers.moduleManager.scaffold.isToggled() && ClientManagers.moduleManager.scaffold.moveFix.getSelectedValue().equals("None")
         ? Augustus.getInstance().getYawPitchHelper().realYaw
         : (
            ClientManagers.moduleManager.targetStrafe.target != null && ClientManagers.moduleManager.targetStrafe.isToggled()
               ? ClientManagers.moduleManager.targetStrafe.strafeYaw
               : Augustus.getInstance().getYawPitchHelper().realYaw
         );
   }

   public static boolean isMoving() {
      return mc.player.forwardSpeed != 0.0F || mc.player.sidewaysSpeed != 0.0F && !mc.player.collidingHorizontally;
   }

   public static void strafe(double d, float f) {
      if (isMoving()) {
         double d2 = d * f;
         double d3 = 1.0F - f;
         double d4 = mc.player.velocityX * d3;
         double d5 = mc.player.velocityZ * d3;
         double direction = getDirection();
         mc.player.velocityX = d4 - Math.sin(direction) * d2;
         mc.player.velocityZ = d5 + Math.cos(direction) * d2;
      }
   }

   public static void setSpeed(double speed) {
      setSpeed(speed, mc.player.yaw, mc.player.input.movementSideways, mc.player.input.movementForward);
   }

   public static void setMotionWithOffsetAndSprint(double d, double d2, float f, boolean flag) {
      float rawMoveStrafe = mc.player.input.rawMoveStrafe;
      float rawMoveForward = mc.player.input.rawMoveForward;
      float f2 = (float)d;
      if (rawMoveStrafe != 0.0F && rawMoveForward != 0.0F) {
         if (rawMoveStrafe > 0.0F) {
            f = (float)(rawMoveForward > 0.0F ? f - d2 : f + d2);
         } else {
            f = (float)(rawMoveForward > 0.0F ? f + d2 : f - d2);
         }

         rawMoveStrafe = 0.0F;
      }

      float f3 = MathHelper.sin(f * (float) Math.PI / 180.0F);
      float f4 = MathHelper.cos(f * (float) Math.PI / 180.0F);
      mc.player.velocityX = rawMoveStrafe * f2 * f4 - rawMoveForward * f2 * f3;
      mc.player.velocityZ = rawMoveForward * f2 * f4 + rawMoveStrafe * f2 * f3;
      if (flag && mc.player.isSprinting()) {
         float f5 = f * (float) (Math.PI / 180.0);
         mc.player.velocityX = mc.player.velocityX - MathHelper.sin(f5) * 0.2F;
         mc.player.velocityZ = mc.player.velocityZ + MathHelper.cos(f5) * 0.2F;
      }
   }

   public static void strafe() {
      strafe(1.0F);
   }

   public static void setSpeed(double d, float f, double d2, double d3) {
      if (d3 != 0.0) {
         if (d2 > 0.0) {
            f += d3 > 0.0 ? -45 : 45;
         } else if (d2 < 0.0) {
            f += d3 > 0.0 ? 45 : -45;
         }

         d2 = 0.0;
         if (d3 > 0.0) {
            d3 = 1.0;
         } else if (d3 < 0.0) {
            d3 = -1.0;
         }
      }

      if (d2 > 0.0) {
         d2 = 1.0;
      } else if (d2 < 0.0) {
         d2 = -1.0;
      }

      double d4 = Math.cos(Math.toRadians(f + 90.0F));
      double d5 = Math.sin(Math.toRadians(f + 90.0F));
      mc.player.velocityX = d3 * d * d4 + d2 * d * d5;
      mc.player.velocityZ = d3 * d * d5 - d2 * d * d4;
   }

   public static double getDirection() {
      return getDirection(getMovementYaw());
   }

   public static int[] getCorrectedMoveInputs() {
      int rawMoveStrafe = (int)mc.player.input.rawMoveStrafe;
      int rawMoveForward = (int)mc.player.input.rawMoveForward;
      float f = MathHelper.wrapDegrees(Augustus.getInstance().getYawPitchHelper().realYaw - Minecraft.getInstance().player.yaw);
      int n = 0;
      int n2 = 0;
      if (f >= 22.5 && f < 67.5) {
         n2 += rawMoveStrafe;
         n += rawMoveForward;
         n2 -= rawMoveForward;
         n += rawMoveStrafe;
      } else if (f >= 67.5 && f < 112.5) {
         n2 -= rawMoveForward;
         n += rawMoveStrafe;
      } else if (f >= 112.5 && f < 157.5) {
         n2 -= rawMoveStrafe;
         n -= rawMoveForward;
         n2 -= rawMoveForward;
         n += rawMoveStrafe;
      } else if (f >= 157.5 || f <= -157.5) {
         n2 -= rawMoveStrafe;
         n -= rawMoveForward;
      } else if (f > -157.5 && f <= -112.5) {
         n2 -= rawMoveStrafe;
         n -= rawMoveForward;
         n2 += rawMoveForward;
         n -= rawMoveStrafe;
      } else if (f > -112.5 && f <= -67.5) {
         n2 += rawMoveForward;
         n -= rawMoveStrafe;
      } else if (f > -67.5 && f <= -22.5) {
         n2 += rawMoveStrafe;
         n += rawMoveForward;
         n2 += rawMoveForward;
         n -= rawMoveStrafe;
      } else {
         n2 += rawMoveStrafe;
         n += rawMoveForward;
      }

      return new int[]{MathHelper.clamp(n, -1, 1), MathHelper.clamp(n2, -1, 1)};
   }

   public static double getBaseMoveSpeed() {
      double d = mc.player.abilities.getWalkSpeed() * 2.873;
      if (mc.player.hasStatusEffect(StatusEffect.SLOWNESS)) {
         d /= 1.0 + 0.2 * (mc.player.getEffectInstance(StatusEffect.SLOWNESS).getAmplifier() + 1);
      }

      if (mc.player.hasStatusEffect(StatusEffect.SPEED)) {
         d *= 1.0 + 0.2 * (mc.player.getEffectInstance(StatusEffect.SPEED).getAmplifier() + 1);
      }

      return d;
   }

   public static void setMoveSpeed(double moveSpeed) {
      LocalClientPlayerEntity thePlayer = mc.player;
      double movementYaw = getMovementYaw();
      boolean flag = thePlayer.input.rawMoveForward != 0.0F || thePlayer.input.rawMoveStrafe != 0.0F;
      boolean flag2 = thePlayer.input.rawMoveForward > 0.0F;
      boolean flag3 = thePlayer.input.rawMoveForward < 0.0F;
      boolean flag4 = thePlayer.input.rawMoveStrafe > 0.0F;
      boolean flag5 = thePlayer.input.rawMoveStrafe < 0.0F;
      boolean flag6 = flag5 || flag4;
      boolean flag7 = flag2 || flag3;
      if (flag) {
         if (flag2 && !flag6) {
            movementYaw += 0.0;
         } else if (flag3 && !flag6) {
            movementYaw += 180.0;
         } else if (flag2 && flag5) {
            movementYaw += 45.0;
         } else if (flag2) {
            movementYaw -= 45.0;
         } else if (!flag7 && flag5) {
            movementYaw += 90.0;
         } else if (!flag7 && flag4) {
            movementYaw -= 90.0;
         } else if (flag3 && flag5) {
            movementYaw += 135.0;
         } else if (flag3) {
            movementYaw -= 135.0;
         }

         movementYaw = Math.toRadians(movementYaw);
         thePlayer.velocityX = -Math.sin(movementYaw) * moveSpeed;
         thePlayer.velocityZ = Math.cos(movementYaw) * moveSpeed;
      }
   }

   public static double getDirection(float f, float f2, float f3) {
      if (f < 0.0F) {
         f3 += 180.0F;
      }

      float f4 = 1.0F;
      if (f < 0.0F) {
         f4 = -0.5F;
      } else if (f > 0.0F) {
         f4 = 0.5F;
      }

      if (f2 > 0.0F) {
         f3 -= 90.0F * f4;
      }

      if (f2 < 0.0F) {
         f3 += 90.0F * f4;
      }

      return Math.toRadians(f3);
   }

   public static void strafe(float f) {
      strafe(getSpeed(), f);
   }

   public static boolean isNearEdge() {
      double motionX = mc.player.velocityX;
      double motionZ = mc.player.velocityZ;
      double d = 0.05;

      while (motionX != 0.0 && mc.world.getCollidingBoundingBoxesCapped(mc.player, mc.player.getShape().moved(motionX, -1.0, 0.0)).isEmpty()) {
         if (motionX < d && motionX >= -d) {
            motionX = 0.0;
         } else if (motionX > 0.0) {
            motionX -= d;
         } else {
            motionX += d;
         }
      }

      while (motionZ != 0.0 && mc.world.getCollidingBoundingBoxesCapped(mc.player, mc.player.getShape().moved(0.0, -1.0, motionZ)).isEmpty()) {
         if (motionZ < d && motionZ >= -d) {
            motionZ = 0.0;
         } else if (motionZ > 0.0) {
            motionZ -= d;
         } else {
            motionZ += d;
         }
      }

      while (
         motionX != 0.0 && motionZ != 0.0 && mc.world.getCollidingBoundingBoxesCapped(mc.player, mc.player.getShape().moved(motionX, -1.0, motionZ)).isEmpty()
      ) {
         if (motionX < d && motionX >= -d) {
            motionX = 0.0;
         } else if (motionX > 0.0) {
            motionX -= d;
         } else {
            motionX += d;
         }

         if (motionZ < d && motionZ >= -d) {
            motionZ = 0.0;
         } else if (motionZ > 0.0) {
            motionZ -= d;
         } else {
            motionZ += d;
         }
      }

      return mc.player.velocityX != motionX || mc.player.velocityZ != motionZ;
   }

   public static double getJumpMotion() {
      return getJumpMotion(0.42F);
   }

   public static void setSpeed(float speed) {
      double direction = getDirection();
      mc.player.velocityX = -(Math.sin(direction) * speed);
      mc.player.velocityZ = Math.cos(direction) * speed;
   }

   public static double getDirection(float f) {
      return getDirection(mc.player.input.rawMoveForward, mc.player.input.rawMoveStrafe, f);
   }

   public static float getDirectionDegrees(boolean flag) {
      return flag ? (float)Math.toDegrees(getDirection()) : getMovementYaw();
   }

   public static double[] calculateForwardMotion(double d, float f) {
      float f2 = 0.0F;
      float moveForward = mc.player.forwardSpeed;
      float f3 = (float)d;
      float f4 = f2 * f2 + moveForward * moveForward;
      if (f4 >= 1.0E-4F) {
         f4 = MathHelper.sqrt(f4);
         if (f4 < 1.0F) {
            f4 = 1.0F;
         }

         f4 = f3 / f4;
         f2 *= f4;
         moveForward *= f4;
         float f5 = MathHelper.sin(f * (float) Math.PI / 180.0F);
         float f6 = MathHelper.cos(f * (float) Math.PI / 180.0F);
         return new double[]{f2 * f6 - moveForward * f5, moveForward * f6 + f2 * f5};
      } else {
         return new double[]{0.0, 0.0};
      }
   }

   public static void strafeCurrentSpeed() {
      double speed = getSpeed();
      if (isMoving()) {
         float movementYaw = getMovementYaw();
         if (mc.player.input.rawMoveForward < 0.0F) {
            movementYaw += 180.0F;
         } else {
            float f = 1.0F;
            if (mc.player.input.rawMoveForward < 0.0F) {
               f = -0.5F;
            } else if (mc.player.input.rawMoveForward > 0.0F) {
               f = 0.5F;
            }

            if (mc.player.input.rawMoveStrafe > 0.0F) {
               movementYaw -= 90.0F * f;
            }

            if (mc.player.input.rawMoveStrafe < 0.0F) {
               movementYaw += 90.0F * f;
            }
         }

         double d = Math.toRadians(movementYaw);
         mc.player.velocityX = -Math.sin(d) * speed;
         mc.player.velocityZ = Math.cos(d) * speed;
      }
   }

   public static void strafe(double d) {
      strafe(d, 1.0F);
   }

   public static double[] calculateMotion(double d, float f, float f2, float f3) {
      float f4 = (float)d;
      float f5 = MathHelper.sin(f3 * (float) Math.PI / 180.0F);
      float f6 = MathHelper.cos(f3 * (float) Math.PI / 180.0F);
      double d2 = f * f4 * f6 - f2 * f4 * f5;
      double d3 = f2 * f4 * f6 + f * f4 * f5;
      return new double[]{d2, d3};
   }

   public static void setMotionWithOffset(double d, double d2, float f) {
      float rawMoveStrafe = mc.player.input.rawMoveStrafe;
      float rawMoveForward = mc.player.input.rawMoveForward;
      float f2 = (float)d;
      if (rawMoveStrafe != 0.0F && rawMoveForward != 0.0F) {
         if (rawMoveStrafe > 0.0F) {
            f = (float)(rawMoveForward > 0.0F ? f - d2 : f + d2);
         } else {
            f = (float)(rawMoveForward > 0.0F ? f + d2 : f - d2);
         }

         rawMoveStrafe = 0.0F;
      }

      float f3 = MathHelper.sin(f * (float) Math.PI / 180.0F);
      float f4 = MathHelper.cos(f * (float) Math.PI / 180.0F);
      mc.player.velocityX = rawMoveStrafe * f2 * f4 - rawMoveForward * f2 * f3;
      mc.player.velocityZ = rawMoveForward * f2 * f4 + rawMoveStrafe * f2 * f3;
   }

   public static void setEventSpeed(double d, boolean flag, EventMoveEntity event) {
      double d2 = Math.toRadians(getDirectionDegrees(flag));
      event.setX(-(Math.sin(d2) * d));
      event.setZ(Math.cos(d2) * d);
   }

   public static void setSpeed(float f, boolean flag) {
      double d = Math.toRadians(getDirectionDegrees(flag));
      mc.player.velocityX = -(Math.sin(d) * f);
      mc.player.velocityZ = Math.cos(d) * f;
   }

   public static void addEventMotion(double d, boolean flag, EventMoveEntity event) {
      float f = getDirectionDegrees(flag) * (float) (Math.PI / 180.0);
      event.setX(event.getX() - MathHelper.sin(f) * d);
      event.setZ(event.getZ() + MathHelper.cos(f) * d);
   }

   public static boolean hasHorizontalMotion() {
      return mc.player.velocityX != 0.0 || mc.player.velocityZ != 0.0;
   }

   public static void strafeEvent(double d, float f, EventMoveEntity event) {
      if (isMoving()) {
         double d2 = d * f;
         double d3 = 1.0F - f;
         double d4 = event.getX() * d3;
         double d5 = event.getZ() * d3;
         double direction = getDirection();
         event.setX(d4 - Math.sin(direction) * d2);
         event.setZ(d5 + Math.cos(direction) * d2);
      }
   }

   public static void addMotion(double d, boolean flag) {
      float f = getDirectionDegrees(flag) * (float) (Math.PI / 180.0);
      mc.player.velocityX = mc.player.velocityX - MathHelper.sin(f) * d;
      mc.player.velocityZ = mc.player.velocityZ + MathHelper.cos(f) * d;
   }

   public static double getSpeed() {
      return Math.sqrt(mc.player.velocityX * mc.player.velocityX + mc.player.velocityZ * mc.player.velocityZ);
   }
}
