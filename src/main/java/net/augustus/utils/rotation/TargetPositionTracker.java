package net.augustus.utils.rotation;

import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;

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
   public C_74425583 targetEntity;
   public double trackedPosX;

   public void updateTrackedPosition(double d) {
      this.lastUpdateTick = this.targetEntity.f_41909716;
      double d2 = 1.0;
      C_94584382 interpolatedPos = this.targetEntity.getInterpolatedPos(1.0F);
      C_94584382 vec = interpolatedPos.m_70240096(this.targetEntity.getInterpolatedPos(0.0F)).scale(d2);
      C_94584382 interpolatedPos2 = this.targetEntity.getInterpolatedPos(0.0F);
      double d3 = (this.trackedPosX - interpolatedPos2.f_96140729) / (interpolatedPos.f_96140729 - interpolatedPos2.f_96140729);
      double d4 = (this.trackedPosY - interpolatedPos2.f_95060918) / (interpolatedPos.f_95060918 - interpolatedPos2.f_95060918);
      double d5 = (this.trackedPosZ - interpolatedPos2.f_88390642) / (interpolatedPos.f_88390642 - interpolatedPos2.f_88390642);
      if (!Double.isFinite(d3)) {
         d3 = 0.0;
      }

      if (!Double.isFinite(d4)) {
         d4 = 0.0;
      }

      if (!Double.isFinite(d5)) {
         d5 = 0.0;
      }

      d = Math.max(d, C_45510667.m_07556073(Math.max(Math.max(Math.max(d3, d4), d5), -0.5), -1.0, 1.0) + Math.random() * 0.1);
      this.lastPosX = this.trackedPosX;
      this.lastPosY = this.trackedPosY;
      this.lastPosZ = this.trackedPosZ;
      this.trackedPosX = C_45510667.m_07556073(
         interpolatedPos2.f_96140729 + (interpolatedPos.f_96140729 - interpolatedPos2.f_96140729) * d,
         interpolatedPos.f_96140729 - 1.0,
         interpolatedPos.f_96140729 + 1.0
      );
      this.trackedPosY = C_45510667.m_07556073(
         interpolatedPos2.f_95060918 + (interpolatedPos.f_95060918 - interpolatedPos2.f_95060918) * d,
         interpolatedPos.f_95060918 - 1.0,
         interpolatedPos.f_95060918 + 1.0
      );
      this.trackedPosZ = C_45510667.m_07556073(
         interpolatedPos2.f_88390642 + (interpolatedPos.f_88390642 - interpolatedPos2.f_88390642) * d,
         interpolatedPos.f_88390642 - 1.0,
         interpolatedPos.f_88390642 + 1.0
      );
      this.lastPosX = interpolatedPos.f_96140729;
      this.lastPosY = interpolatedPos.f_95060918;
      this.lastPosZ = interpolatedPos.f_88390642;
   }

   public C_94584382 getLastPosition() {
      return new C_94584382(this.lastPosX, this.lastPosY, this.lastPosZ);
   }

   public TargetPositionTracker(C_74425583 entity) {
      this.targetEntity = entity;
      this.trackedPosX = entity.f_78826675;
      this.trackedPosY = entity.f_31030949;
      this.trackedPosZ = entity.f_97691941;
   }

   public C_94584382 getTrackedPosition() {
      return new C_94584382(this.trackedPosX, this.trackedPosY, this.trackedPosZ);
   }
}
