package net.augustus.utils;

import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventMoveEntity;
import net.augustus.utils.interfaces.MC;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_57778754;

public class MoveUtil implements MC {
   public static final double JUMP_MOTION_Y = 0.42F;

   public static double getJumpMotion(double d) {
      return mc.f_28396371.m_27258118(C_26934808.f_92758341) ? d + (mc.f_28396371.m_71815087(C_26934808.f_92758341).m_93377630() + 1) * 0.1F : d;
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
      return mc.f_28396371.f_21699669 != 0.0F || mc.f_28396371.f_33223369 != 0.0F && !mc.f_28396371.f_76585361;
   }

   public static void strafe(double d, float f) {
      if (isMoving()) {
         double d2 = d * f;
         double d3 = 1.0F - f;
         double d4 = mc.f_28396371.f_24826402 * d3;
         double d5 = mc.f_28396371.f_21201587 * d3;
         double direction = getDirection();
         mc.f_28396371.f_24826402 = d4 - Math.sin(direction) * d2;
         mc.f_28396371.f_21201587 = d5 + Math.cos(direction) * d2;
      }
   }

   public static void setSpeed(double speed) {
      setSpeed(speed, mc.f_28396371.f_80130373, mc.f_28396371.f_92990329.f_54482307, mc.f_28396371.f_92990329.f_81168741);
   }

   public static void setMotionWithOffsetAndSprint(double d, double d2, float f, boolean flag) {
      float rawMoveStrafe = mc.f_28396371.f_92990329.rawMoveStrafe;
      float rawMoveForward = mc.f_28396371.f_92990329.rawMoveForward;
      float f2 = (float)d;
      if (rawMoveStrafe != 0.0F && rawMoveForward != 0.0F) {
         if (rawMoveStrafe > 0.0F) {
            f = (float)(rawMoveForward > 0.0F ? f - d2 : f + d2);
         } else {
            f = (float)(rawMoveForward > 0.0F ? f + d2 : f - d2);
         }

         rawMoveStrafe = 0.0F;
      }

      float f3 = C_45510667.m_61414107(f * (float) Math.PI / 180.0F);
      float f4 = C_45510667.m_64246150(f * (float) Math.PI / 180.0F);
      mc.f_28396371.f_24826402 = rawMoveStrafe * f2 * f4 - rawMoveForward * f2 * f3;
      mc.f_28396371.f_21201587 = rawMoveForward * f2 * f4 + rawMoveStrafe * f2 * f3;
      if (flag && mc.f_28396371.m_27780286()) {
         float f5 = f * (float) (Math.PI / 180.0);
         mc.f_28396371.f_24826402 = mc.f_28396371.f_24826402 - C_45510667.m_61414107(f5) * 0.2F;
         mc.f_28396371.f_21201587 = mc.f_28396371.f_21201587 + C_45510667.m_64246150(f5) * 0.2F;
      }
   }

   public static void strafe() {
      strafe(1.0F);
   }

   public static void setSpeed(double d, float f, double d2, double d3) {
      if (d3 != 0.0) {
         if (d2 > 0.0) {
            f += d3 > 0.0 ? -45.0F : 45.0F;
         } else if (d2 < 0.0) {
            f += d3 > 0.0 ? 45.0F : -45.0F;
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
      mc.f_28396371.f_24826402 = d3 * d * d4 + d2 * d * d5;
      mc.f_28396371.f_21201587 = d3 * d * d5 - d2 * d * d4;
   }

   public static double getDirection() {
      return getDirection(getMovementYaw());
   }

   public static int[] getCorrectedMoveInputs() {
      int rawMoveStrafe = (int)mc.f_28396371.f_92990329.rawMoveStrafe;
      int rawMoveForward = (int)mc.f_28396371.f_92990329.rawMoveForward;
      float f = C_45510667.m_83449261(Augustus.getInstance().getYawPitchHelper().realYaw - Minecraft.m_20213497().f_28396371.f_80130373);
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

      return new int[]{C_45510667.m_42950628(n, -1, 1), C_45510667.m_42950628(n2, -1, 1)};
   }

   public static double getBaseMoveSpeed() {
      double d = mc.f_28396371.f_77844715.m_91400950() * 2.873;
      if (mc.f_28396371.m_27258118(C_26934808.f_48331901)) {
         d /= 1.0 + 0.2 * (mc.f_28396371.m_71815087(C_26934808.f_48331901).m_93377630() + 1);
      }

      if (mc.f_28396371.m_27258118(C_26934808.f_83121517)) {
         d *= 1.0 + 0.2 * (mc.f_28396371.m_71815087(C_26934808.f_83121517).m_93377630() + 1);
      }

      return d;
   }

   public static void setMoveSpeed(double moveSpeed) {
      C_57778754 thePlayer = mc.f_28396371;
      double movementYaw = getMovementYaw();
      boolean flag = thePlayer.f_92990329.rawMoveForward != 0.0F || thePlayer.f_92990329.rawMoveStrafe != 0.0F;
      boolean flag2 = thePlayer.f_92990329.rawMoveForward > 0.0F;
      boolean flag3 = thePlayer.f_92990329.rawMoveForward < 0.0F;
      boolean flag4 = thePlayer.f_92990329.rawMoveStrafe > 0.0F;
      boolean flag5 = thePlayer.f_92990329.rawMoveStrafe < 0.0F;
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
         thePlayer.f_24826402 = -Math.sin(movementYaw) * moveSpeed;
         thePlayer.f_21201587 = Math.cos(movementYaw) * moveSpeed;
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
      double motionX = mc.f_28396371.f_24826402;
      double motionZ = mc.f_28396371.f_21201587;
      double d = 0.05;

      while (
         motionX != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(mc.f_28396371, mc.f_28396371.m_41837471().m_64578311(motionX, -1.0, 0.0)).isEmpty()
      ) {
         if (motionX < d && motionX >= -d) {
            motionX = 0.0;
         } else if (motionX > 0.0) {
            motionX -= d;
         } else {
            motionX += d;
         }
      }

      while (
         motionZ != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(mc.f_28396371, mc.f_28396371.m_41837471().m_64578311(0.0, -1.0, motionZ)).isEmpty()
      ) {
         if (motionZ < d && motionZ >= -d) {
            motionZ = 0.0;
         } else if (motionZ > 0.0) {
            motionZ -= d;
         } else {
            motionZ += d;
         }
      }

      while (
         motionX != 0.0
            && motionZ != 0.0
            && mc.f_26407825.getCollidingBoundingBoxesCapped(mc.f_28396371, mc.f_28396371.m_41837471().m_64578311(motionX, -1.0, motionZ)).isEmpty()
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

      return mc.f_28396371.f_24826402 != motionX || mc.f_28396371.f_21201587 != motionZ;
   }

   public static double getJumpMotion() {
      return getJumpMotion(0.42F);
   }

   public static void setSpeed(float speed) {
      double direction = getDirection();
      mc.f_28396371.f_24826402 = -(Math.sin(direction) * speed);
      mc.f_28396371.f_21201587 = Math.cos(direction) * speed;
   }

   public static double getDirection(float f) {
      return getDirection(mc.f_28396371.f_92990329.rawMoveForward, mc.f_28396371.f_92990329.rawMoveStrafe, f);
   }

   public static float getDirectionDegrees(boolean flag) {
      return flag ? (float)Math.toDegrees(getDirection()) : getMovementYaw();
   }

   public static double[] calculateForwardMotion(double d, float f) {
      float f2 = 0.0F;
      float moveForward = mc.f_28396371.f_21699669;
      float f3 = (float)d;
      float f4 = f2 * f2 + moveForward * moveForward;
      if (f4 >= 1.0E-4F) {
         f4 = C_45510667.m_51290972(f4);
         if (f4 < 1.0F) {
            f4 = 1.0F;
         }

         f4 = f3 / f4;
         f2 *= f4;
         moveForward *= f4;
         float f5 = C_45510667.m_61414107(f * (float) Math.PI / 180.0F);
         float f6 = C_45510667.m_64246150(f * (float) Math.PI / 180.0F);
         return new double[]{f2 * f6 - moveForward * f5, moveForward * f6 + f2 * f5};
      } else {
         return new double[]{0.0, 0.0};
      }
   }

   public static void strafeCurrentSpeed() {
      double speed = getSpeed();
      if (isMoving()) {
         float movementYaw = getMovementYaw();
         if (mc.f_28396371.f_92990329.rawMoveForward < 0.0F) {
            movementYaw += 180.0F;
         } else {
            float f = 1.0F;
            if (mc.f_28396371.f_92990329.rawMoveForward < 0.0F) {
               f = -0.5F;
            } else if (mc.f_28396371.f_92990329.rawMoveForward > 0.0F) {
               f = 0.5F;
            }

            if (mc.f_28396371.f_92990329.rawMoveStrafe > 0.0F) {
               movementYaw -= 90.0F * f;
            }

            if (mc.f_28396371.f_92990329.rawMoveStrafe < 0.0F) {
               movementYaw += 90.0F * f;
            }
         }

         double d = Math.toRadians(movementYaw);
         mc.f_28396371.f_24826402 = -Math.sin(d) * speed;
         mc.f_28396371.f_21201587 = Math.cos(d) * speed;
      }
   }

   public static void strafe(double d) {
      strafe(d, 1.0F);
   }

   public static double[] calculateMotion(double d, float f, float f2, float f3) {
      float f4 = (float)d;
      float f5 = C_45510667.m_61414107(f3 * (float) Math.PI / 180.0F);
      float f6 = C_45510667.m_64246150(f3 * (float) Math.PI / 180.0F);
      double d2 = f * f4 * f6 - f2 * f4 * f5;
      double d3 = f2 * f4 * f6 + f * f4 * f5;
      return new double[]{d2, d3};
   }

   public static void setMotionWithOffset(double d, double d2, float f) {
      float rawMoveStrafe = mc.f_28396371.f_92990329.rawMoveStrafe;
      float rawMoveForward = mc.f_28396371.f_92990329.rawMoveForward;
      float f2 = (float)d;
      if (rawMoveStrafe != 0.0F && rawMoveForward != 0.0F) {
         if (rawMoveStrafe > 0.0F) {
            f = (float)(rawMoveForward > 0.0F ? f - d2 : f + d2);
         } else {
            f = (float)(rawMoveForward > 0.0F ? f + d2 : f - d2);
         }

         rawMoveStrafe = 0.0F;
      }

      float f3 = C_45510667.m_61414107(f * (float) Math.PI / 180.0F);
      float f4 = C_45510667.m_64246150(f * (float) Math.PI / 180.0F);
      mc.f_28396371.f_24826402 = rawMoveStrafe * f2 * f4 - rawMoveForward * f2 * f3;
      mc.f_28396371.f_21201587 = rawMoveForward * f2 * f4 + rawMoveStrafe * f2 * f3;
   }

   public static void setEventSpeed(double d, boolean flag, EventMoveEntity event) {
      double d2 = Math.toRadians(getDirectionDegrees(flag));
      event.setX(-(Math.sin(d2) * d));
      event.setZ(Math.cos(d2) * d);
   }

   public static void setSpeed(float f, boolean flag) {
      double d = Math.toRadians(getDirectionDegrees(flag));
      mc.f_28396371.f_24826402 = -(Math.sin(d) * f);
      mc.f_28396371.f_21201587 = Math.cos(d) * f;
   }

   public static void addEventMotion(double d, boolean flag, EventMoveEntity event) {
      float f = getDirectionDegrees(flag) * (float) (Math.PI / 180.0);
      event.setX(event.getX() - C_45510667.m_61414107(f) * d);
      event.setZ(event.getZ() + C_45510667.m_64246150(f) * d);
   }

   public static boolean hasHorizontalMotion() {
      return mc.f_28396371.f_24826402 != 0.0 || mc.f_28396371.f_21201587 != 0.0;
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
      mc.f_28396371.f_24826402 = mc.f_28396371.f_24826402 - C_45510667.m_61414107(f) * d;
      mc.f_28396371.f_21201587 = mc.f_28396371.f_21201587 + C_45510667.m_64246150(f) * d;
   }

   public static double getSpeed() {
      return Math.sqrt(mc.f_28396371.f_24826402 * mc.f_28396371.f_24826402 + mc.f_28396371.f_21201587 * mc.f_28396371.f_21201587);
   }
}
