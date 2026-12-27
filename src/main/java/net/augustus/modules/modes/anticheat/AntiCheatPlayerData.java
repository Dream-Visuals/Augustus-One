package net.augustus.modules.modes.anticheat;

import net.augustus.utils.interfaces.MC;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Vec3d;

public final class AntiCheatPlayerData implements MC {
   private double lastAttackRange;
   private Vec3d prevPlayerPos;
   private Vec3d targetMoveDelta;
   public double trackedPosX;
   private LivingEntity targetEntity;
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
   private Vec3d lastPlayerPos = new Vec3d(0.0, 0.0, 0.0);
   public boolean trackedOnGround;
   private float prevPitchToTarget;

   public float getPitchToTarget() {
      return this.pitchToTarget;
   }

   private static float computeServerPitchToEntity(Entity entity, double d, double d2, double d3) {
      Vec3d nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(entity);
      double d4 = nearestPointOnEntity.y + 1.62F - (d2 + 1.62F);
      double d5 = nearestPointOnEntity.x - d;
      double d6 = nearestPointOnEntity.z - d3;
      return (float)(-Math.atan2(d4, Math.sqrt(d5 * d5 + d6 * d6)) * 180.0 / Math.PI);
   }

   public int getTargetEntityId() {
      return this.targetEntityId;
   }

   private static float computeYawToPos(Vec3d vec, double d, double d2) {
      double d3 = vec.x - d;
      return (float)Math.toDegrees(Math.atan2(vec.z - d2, d3)) - 90.0F;
   }

   public boolean hasAttackedWithin(long l) {
      long l3;
      int n = (l3 = System.currentTimeMillis() - this.lastAttackTime - l) == 0L ? 0 : (l3 < 0L ? -1 : 1);
      if (null == null) {
         n = n <= 0 ? 1 : 0;
      }

      return n != 0;
   }

   public AntiCheatPlayerData() {
      this.prevPlayerPos = new Vec3d(0.0, 0.0, 0.0);
      this.targetMoveDelta = new Vec3d(0.0, 0.0, 0.0);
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

   public LivingEntity getTargetEntity() {
      return this.targetEntity;
   }

   public void recordActionTime() {
      this.lastActionTime = System.currentTimeMillis();
   }

   public void resetTarget() {
      this.targetEntityId = 0;
      this.targetEntity = null;
   }

   private static float computeServerYawToEntity(Entity entity, double d, double d2) {
      Vec3d nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(entity);
      double d3 = nearestPointOnEntity.x - d;
      return (float)Math.toDegrees(Math.atan2(nearestPointOnEntity.z - d2, d3)) - 90.0F;
   }

   public void updateTracking() {
      double xCoord = this.lastPlayerPos.x;
      double yCoord = this.lastPlayerPos.y;
      double zCoord = this.lastPlayerPos.z;
      double xCoord2 = this.prevPlayerPos.x;
      double yCoord2 = this.prevPlayerPos.y;
      double zCoord2 = this.prevPlayerPos.z;
      if (this.targetEntity != null) {
         Vec3d vec = new Vec3d(this.targetEntity.x, this.targetEntity.y, this.targetEntity.z);
         Vec3d vec2 = new Vec3d(this.targetEntity.prevX, this.targetEntity.prevY, this.targetEntity.prevZ);
         this.yawToTarget = computeYawToPos(vec, xCoord, zCoord);
         this.pitchToTarget = computePitchToPos(vec, xCoord, yCoord, zCoord);
         this.prevYawToTarget = computeYawToPos(vec2, xCoord2, zCoord2);
         this.prevPitchToTarget = computePitchToPos(vec2, xCoord2, yCoord2, zCoord2);
         this.serverYawToTarget = computeServerYawToEntity(this.targetEntity, xCoord, zCoord);
         this.serverPitchToTarget = computeServerPitchToEntity(this.targetEntity, xCoord, yCoord, zCoord);
         this.targetMoveDelta = new Vec3d(
            this.targetEntity.lastX - this.targetEntity.x, this.targetEntity.lastY - this.targetEntity.y, this.targetEntity.lastZ - this.targetEntity.z
         );
      }

      this.prevPlayerPos = new Vec3d(this.lastPlayerPos);
      this.lastPlayerPos = new Vec3d(mc.player.x, mc.player.y, mc.player.z);
   }

   public float getServerPitchToTarget() {
      return this.serverPitchToTarget;
   }

   private static float computePitchToPos(Vec3d vec, double d, double d2, double d3) {
      double d4 = vec.y + 1.62F - (d2 + 1.62F);
      double d5 = vec.x - d;
      double d6 = vec.z - d3;
      return (float)(-Math.atan2(d4, Math.sqrt(d5 * d5 + d6 * d6)) * 180.0 / Math.PI);
   }

   public float getPrevYawToTarget() {
      return this.prevYawToTarget;
   }

   public boolean hasSwitchedTargetWithin(long l) {
      long l3;
      int n = (l3 = System.currentTimeMillis() - this.lastTargetSwitchTime - l) == 0L ? 0 : (l3 < 0L ? -1 : 1);
      if (null == null) {
         n = n <= 0 ? 1 : 0;
      }

      return n != 0;
   }

   public Vec3d getTargetMoveDelta() {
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
      if (null == null) {
         n = n < 0 ? 1 : 0;
      }

      return n != 0;
   }

   public void onAttackEntity(int n) {
      this.targetEntityId = n;
      if (this.targetEntity != null && this.targetEntity.getNetworkId() != n) {
         this.lastTargetSwitchTime = System.currentTimeMillis();
      }

      this.targetEntity = (LivingEntity)mc.world.getEntity(n);
      this.lastAttackTime = System.currentTimeMillis();
   }

   public double getLastAttackRange() {
      return this.lastAttackRange;
   }
}
