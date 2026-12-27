package net.augustus.utils.rotation;

import net.augustus.utils.math.Vec2d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class DynamicAimState {
   private Vec3d targetPos;
   private Vec2d angularVelocity;
   private double lastYawError;
   private boolean trackingLocked = false;
   private Vec3d eyePos;
   private Vec2d previousAngularVelocity;
   private double pitch;
   private boolean inRecovery;
   private double yaw;

   public DynamicAimState(Vec3d vec, Vec3d vec2, Vec2d vec2d, Vec2d vec2d2, double d, double d2) {
      this.eyePos = vec;
      this.targetPos = vec2;
      this.previousAngularVelocity = vec2d;
      this.angularVelocity = vec2d2;
      this.yaw = MathHelper.wrapDegrees(d);
      this.pitch = d2;
   }

   public Vec2d getPreviousAngularVelocity() {
      return this.previousAngularVelocity;
   }

   public double getLastYawError() {
      return this.lastYawError;
   }

   public double getPitch() {
      return this.pitch;
   }

   public void setAngles(double d, double d2) {
      this.yaw = MathHelper.wrapDegrees(d);
      this.pitch = d2;
   }

   public Vec3d getEyePos() {
      return this.eyePos;
   }

   public void setInRecovery(boolean flag) {
      this.inRecovery = flag;
   }

   public void setTrackingLocked(boolean flag) {
      this.trackingLocked = flag;
   }

   public boolean isTrackingLocked() {
      return this.trackingLocked;
   }

   public Vec3d getTargetPos() {
      return this.targetPos;
   }

   public Vec2d getAngularVelocity() {
      return this.angularVelocity;
   }

   public void setLastYawError(double d) {
      this.lastYawError = d;
   }

   public double getYaw() {
      return this.yaw;
   }

   public boolean isInRecovery() {
      return this.inRecovery;
   }

   public void setAngularVelocity(Vec2d vec2d) {
      this.angularVelocity = vec2d;
   }
}
