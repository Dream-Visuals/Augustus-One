package net.augustus.modules.modes.speed;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.player.PlayerUtil;
import net.minecraft.entity.living.effect.StatusEffect;

public class VulcanLowHopSpeedMode extends SpeedMode {
   private int airTicks;

   public VulcanLowHopSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      this.airTicks = 0;
   }

   @Override
   public void onDisable() {
      this.airTicks = 0;
   }

   @Override
   public void onPreUpdate() {
      this.airTicks++;
      if (mc.player.damagedTimer <= 0) {
         if (this.canStartLowHop()) {
            mc.player.jump();
            double d;
            if (mc.player.forwardSpeed != 0.0F && mc.player.sidewaysSpeed == 0.0F) {
               d = 0.521;
            } else if (mc.player.sidewaysSpeed != 0.0F) {
               d = 0.46;
            } else {
               d = this.getBaseMoveSpeed() * 1.8;
            }

            if (PlayerUtil.hasPotionEffect(StatusEffect.SPEED)) {
               d *= 1.0 + 0.11 * (mc.player.getEffectInstance(StatusEffect.SPEED).getAmplifier() + 1);
            }

            if (PlayerUtil.hasPotionEffect(StatusEffect.SLOWNESS)) {
               d *= 0.9F;
            }

            this.setMoveSpeed(d);
            this.airTicks = 0;
         } else {
            mc.getTimer().tpsScale = 1.0F;
            if (this.getHorizontalSpeed() > 0.332) {
               this.setMoveSpeed(0.331);
            }

            if (this.airTicks == 4) {
               mc.player.velocityY = -0.315;
            }

            if (this.airTicks > 3) {
               mc.player.velocityY -= 4.0E-4;
            }
         }
      }
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }

   private void setMoveSpeed(double moveSpeed) {
      double moveStrafe = mc.player.input.movementSideways;
      double moveForward = mc.player.input.movementForward;
      this.applyHorizontalMotion(moveSpeed, mc.player.yaw, moveStrafe, moveForward);
   }

   private void applyHorizontalMotion(double d, float f, double d2, double d3) {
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
      mc.player.velocityX = d3 * d * d4 + d2 * d * d5;
      mc.player.velocityZ = d3 * d * d5 - d2 * d * d4;
   }

   private float getHorizontalSpeed() {
      return (float)Math.sqrt(mc.player.velocityX * mc.player.velocityX + mc.player.velocityZ * mc.player.velocityZ);
   }

   private double getBaseMoveSpeed() {
      double d = 0.2875;
      if (mc.player.hasStatusEffect(StatusEffect.SPEED)) {
         d *= 1.0 + 0.2 * (mc.player.getEffectInstance(StatusEffect.SPEED).getAmplifier() + 1);
      }

      return d;
   }

   private boolean canStartLowHop() {
      return this.isMoving() && mc.player.onGround;
   }
}
