package net.augustus.modules.modes.anticheat;

import fr.augustusfabric.compat.Ctors;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;

public final class AntiCheatPlayerData implements MC {
   private double lastAttackRange;
   private C_94584382 prevPlayerPos;
   private C_94584382 targetMoveDelta;
   public double trackedPosX;
   private C_74425583 targetEntity;
   private int targetEntityId = -1;
   private float prevYawToTarget;
   private float serverYawToTarget;
   private float pitchToTarget;
   public double trackedPosY;
   private float yawToTarget;
   private long lastActionTime;
   private long lastAttackTime;
   public double trackedPosZ;
   private float serverPitchToTarget;
   private long lastTargetSwitchTime;
   private C_94584382 lastPlayerPos = new C_94584382(0.0, 0.0, 0.0);
   public boolean trackedOnGround;
   private float prevPitchToTarget;

   public float getPitchToTarget() {
      return this.pitchToTarget;
   }

   private static float computeServerPitchToEntity(C_42232651 entity, double d, double d2, double d3) {
      C_94584382 nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(entity);
      double d4 = nearestPointOnEntity.f_95060918 + 1.62F - (d2 + 1.62F);
      double d5 = nearestPointOnEntity.f_96140729 - d;
      double d6 = nearestPointOnEntity.f_88390642 - d3;
      return (float)(-Math.atan2(d4, Math.sqrt(d5 * d5 + d6 * d6)) * 180.0 / Math.PI);
   }

   public int getTargetEntityId() {
      return this.targetEntityId;
   }

   private static float computeYawToPos(C_94584382 vec, double d, double d2) {
      double d3 = vec.f_96140729 - d;
      return (float)Math.toDegrees(Math.atan2(vec.f_88390642 - d2, d3)) - 90.0F;
   }

   public boolean hasAttackedWithin(long l) {
      long l3;
      int n = (l3 = System.currentTimeMillis() - this.lastAttackTime - l) == 0L ? 0 : (l3 < 0L ? -1 : 1);
      return n <= 0;
   }

   public AntiCheatPlayerData() {
      this.prevPlayerPos = new C_94584382(0.0, 0.0, 0.0);
      this.targetMoveDelta = new C_94584382(0.0, 0.0, 0.0);
      this.lastAttackTime = 0L;
      this.lastTargetSwitchTime = 0L;
      this.lastActionTime = 0L;
   }

   public void setLastAttackRange(double d) {
      this.lastAttackRange = d;
   }

   public float getYawToTarget() {
      return this.yawToTarget;
   }

   public C_74425583 getTargetEntity() {
      return this.targetEntity;
   }

   public void recordActionTime() {
      this.lastActionTime = System.currentTimeMillis();
   }

   public void resetTarget() {
      this.targetEntityId = 0;
      this.targetEntity = null;
   }

   private static float computeServerYawToEntity(C_42232651 entity, double d, double d2) {
      C_94584382 nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(entity);
      double d3 = nearestPointOnEntity.f_96140729 - d;
      return (float)Math.toDegrees(Math.atan2(nearestPointOnEntity.f_88390642 - d2, d3)) - 90.0F;
   }

   public void updateTracking() {
      double xCoord = this.lastPlayerPos.f_96140729;
      double yCoord = this.lastPlayerPos.f_95060918;
      double zCoord = this.lastPlayerPos.f_88390642;
      double xCoord2 = this.prevPlayerPos.f_96140729;
      double yCoord2 = this.prevPlayerPos.f_95060918;
      double zCoord2 = this.prevPlayerPos.f_88390642;
      if (this.targetEntity != null) {
         C_94584382 vec = new C_94584382(this.targetEntity.f_78826675, this.targetEntity.f_31030949, this.targetEntity.f_97691941);
         C_94584382 vec2 = new C_94584382(this.targetEntity.f_09368719, this.targetEntity.f_93723721, this.targetEntity.f_84066837);
         this.yawToTarget = computeYawToPos(vec, xCoord, zCoord);
         this.pitchToTarget = computePitchToPos(vec, xCoord, yCoord, zCoord);
         this.prevYawToTarget = computeYawToPos(vec2, xCoord2, zCoord2);
         this.prevPitchToTarget = computePitchToPos(vec2, xCoord2, yCoord2, zCoord2);
         this.serverYawToTarget = computeServerYawToEntity(this.targetEntity, xCoord, zCoord);
         this.serverPitchToTarget = computeServerPitchToEntity(this.targetEntity, xCoord, yCoord, zCoord);
         this.targetMoveDelta = new C_94584382(
            this.targetEntity.f_59999765 - this.targetEntity.f_78826675,
            this.targetEntity.f_90348373 - this.targetEntity.f_31030949,
            this.targetEntity.f_88346412 - this.targetEntity.f_97691941
         );
      }

      this.prevPlayerPos = Ctors.new_Vec3d(this.lastPlayerPos);
      this.lastPlayerPos = new C_94584382(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941);
   }

   public float getServerPitchToTarget() {
      return this.serverPitchToTarget;
   }

   private static float computePitchToPos(C_94584382 vec, double d, double d2, double d3) {
      double d4 = vec.f_95060918 + 1.62F - (d2 + 1.62F);
      double d5 = vec.f_96140729 - d;
      double d6 = vec.f_88390642 - d3;
      return (float)(-Math.atan2(d4, Math.sqrt(d5 * d5 + d6 * d6)) * 180.0 / Math.PI);
   }

   public float getPrevYawToTarget() {
      return this.prevYawToTarget;
   }

   public boolean hasSwitchedTargetWithin(long l) {
      long l3;
      int n = (l3 = System.currentTimeMillis() - this.lastTargetSwitchTime - l) == 0L ? 0 : (l3 < 0L ? -1 : 1);
      return n <= 0;
   }

   public C_94584382 getTargetMoveDelta() {
      return this.targetMoveDelta;
   }

   public float getServerYawToTarget() {
      return this.serverYawToTarget;
   }

   public float getPrevPitchToTarget() {
      return this.prevPitchToTarget;
   }

   public boolean isActionRecent() {
      long l2;
      int n = (l2 = System.currentTimeMillis() - this.lastActionTime - 2000L) == 0L ? 0 : (l2 < 0L ? -1 : 1);
      return n < 0;
   }

   public void onAttackEntity(int n) {
      this.targetEntityId = n;
      if (this.targetEntity != null && this.targetEntity.m_27036738() != n) {
         this.lastTargetSwitchTime = System.currentTimeMillis();
      }

      this.targetEntity = (C_74425583)mc.f_26407825.m_99124674(n);
      this.lastAttackTime = System.currentTimeMillis();
   }

   public double getLastAttackRange() {
      return this.lastAttackRange;
   }
}
