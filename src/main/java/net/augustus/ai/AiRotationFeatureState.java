package net.augustus.ai;

import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.living.LivingEntity;

public final class AiRotationFeatureState {
   private boolean prevPlayerOnGround;
   private float lastYawDelta;
   private String jumpPhase;
   private int prevPlayerHurtTime;
   private int prevTargetHurtTime;
   private double prevTargetY;
   private float lastPitchDelta;
   private double prevTargetZ;
   private double prevTargetX;
   private boolean initialized;

   public void setLastRotationDelta(float f, float f2) {
      this.lastYawDelta = f;
      this.lastPitchDelta = f2;
   }

   public void reset() {
      this.initialized = false;
      this.prevTargetX = 0.0;
      this.prevTargetY = 0.0;
      this.prevTargetZ = 0.0;
      this.prevPlayerHurtTime = 0;
      this.prevTargetHurtTime = 0;
      this.prevPlayerOnGround = true;
      this.jumpPhase = "ground";
      this.lastYawDelta = 0.0F;
      this.lastPitchDelta = 0.0F;
   }

   public double getPrevTargetY() {
      return this.prevTargetY;
   }

   public void update(LocalClientPlayerEntity player, LivingEntity entity, String str) {
      this.prevTargetX = entity.x;
      this.prevTargetY = entity.y;
      this.prevTargetZ = entity.z;
      this.prevPlayerHurtTime = player.damagedTimer;
      this.prevTargetHurtTime = entity.damagedTimer;
      this.prevPlayerOnGround = player.onGround;
      this.jumpPhase = str;
   }

   public double getPrevTargetX() {
      return this.prevTargetX;
   }

   public int getPrevPlayerHurtTime() {
      return this.prevPlayerHurtTime;
   }

   public float getLastPitchDelta() {
      return this.lastPitchDelta;
   }

   public int getPrevTargetHurtTime() {
      return this.prevTargetHurtTime;
   }

   public void syncTarget(LivingEntity entity) {
      this.prevTargetX = entity.x;
      this.prevTargetY = entity.y;
      this.prevTargetZ = entity.z;
      this.prevTargetHurtTime = entity.damagedTimer;
   }

   public boolean isInitialized() {
      return this.initialized;
   }

   public boolean isPrevPlayerOnGround() {
      return this.prevPlayerOnGround;
   }

   public float getLastYawDelta() {
      return this.lastYawDelta;
   }

   public double getPrevTargetZ() {
      return this.prevTargetZ;
   }

   public AiRotationFeatureState() {
      this.reset();
   }

   public String getJumpPhase() {
      return this.jumpPhase;
   }

   public void initialize(LocalClientPlayerEntity player, LivingEntity entity) {
      this.prevTargetX = entity.x;
      this.prevTargetY = entity.y;
      this.prevTargetZ = entity.z;
      this.prevPlayerHurtTime = player.damagedTimer;
      this.prevTargetHurtTime = entity.damagedTimer;
      this.prevPlayerOnGround = player.onGround;
      this.jumpPhase = player.onGround ? "ground" : "descending";
      this.initialized = true;
   }
}
