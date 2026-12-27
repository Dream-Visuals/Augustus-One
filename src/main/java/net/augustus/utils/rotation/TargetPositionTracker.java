package net.augustus.utils.rotation;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class TargetPositionTracker {
   public double lastPosZ;
   public double offsetX;
   public double lastPosX;
   public double lastPosY;
   public int lastUpdateTick = 0;
   public double offsetY;
   public double trackedPosY;
   public double offsetZ;
   public double trackedPosZ;
   public LivingEntity targetEntity;
   public double trackedPosX;

   public void updateTrackedPosition(double d) {
      this.lastUpdateTick = this.targetEntity.ticks;
      double d2 = 1.0;
      Vec3d interpolatedPos = this.targetEntity.getInterpolatedPos(1.0F);
      Vec3d vec = interpolatedPos.subtract(this.targetEntity.getInterpolatedPos(0.0F)).scale(d2);
      Vec3d interpolatedPos2 = this.targetEntity.getInterpolatedPos(0.0F);
      double d3 = (this.trackedPosX - interpolatedPos2.x) / (interpolatedPos.x - interpolatedPos2.x);
      double d4 = (this.trackedPosY - interpolatedPos2.y) / (interpolatedPos.y - interpolatedPos2.y);
      double d5 = (this.trackedPosZ - interpolatedPos2.z) / (interpolatedPos.z - interpolatedPos2.z);
      if (!Double.isFinite(d3)) {
         d3 = 0.0;
      }

      if (!Double.isFinite(d4)) {
         d4 = 0.0;
      }

      if (!Double.isFinite(d5)) {
         d5 = 0.0;
      }

      d = Math.max(d, MathHelper.clamp(Math.max(Math.max(Math.max(d3, d4), d5), -0.5), -1.0, 1.0) + Math.random() * 0.1);
      this.lastPosX = this.trackedPosX;
      this.lastPosY = this.trackedPosY;
      this.lastPosZ = this.trackedPosZ;
      this.trackedPosX = MathHelper.clamp(interpolatedPos2.x + (interpolatedPos.x - interpolatedPos2.x) * d, interpolatedPos.x - 1.0, interpolatedPos.x + 1.0);
      this.trackedPosY = MathHelper.clamp(interpolatedPos2.y + (interpolatedPos.y - interpolatedPos2.y) * d, interpolatedPos.y - 1.0, interpolatedPos.y + 1.0);
      this.trackedPosZ = MathHelper.clamp(interpolatedPos2.z + (interpolatedPos.z - interpolatedPos2.z) * d, interpolatedPos.z - 1.0, interpolatedPos.z + 1.0);
      this.lastPosX = interpolatedPos.x;
      this.lastPosY = interpolatedPos.y;
      this.lastPosZ = interpolatedPos.z;
   }

   public Vec3d getLastPosition() {
      return new Vec3d(this.lastPosX, this.lastPosY, this.lastPosZ);
   }

   public TargetPositionTracker(LivingEntity entity) {
      this.targetEntity = entity;
      this.trackedPosX = entity.x;
      this.trackedPosY = entity.y;
      this.trackedPosZ = entity.z;
   }

   public Vec3d getTrackedPosition() {
      return new Vec3d(this.trackedPosX, this.trackedPosY, this.trackedPosZ);
   }
}
