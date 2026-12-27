package net.augustus.utils.rotation;

import net.augustus.utils.math.Vec2d;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_94584382;

public class DynamicAimState {
   private C_94584382 targetPos;
   private Vec2d angularVelocity;
   private double lastYawError;
   private boolean trackingLocked = false;
   private C_94584382 eyePos;
   private Vec2d previousAngularVelocity;
   private double pitch;
   private boolean inRecovery;
   private double yaw;

   public DynamicAimState(C_94584382 vec, C_94584382 vec2, Vec2d vec2d, Vec2d vec2d2, double d, double d2) {
      this.eyePos = vec;
      this.targetPos = vec2;
      this.previousAngularVelocity = vec2d;
      this.angularVelocity = vec2d2;
      this.yaw = C_45510667.m_26112402(d);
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
      this.yaw = C_45510667.m_26112402(d);
      this.pitch = d2;
   }

   public C_94584382 getEyePos() {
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

   public C_94584382 getTargetPos() {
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
