package net.augustus.modules.modes.speed;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.player.PlayerUtil;
import net.minecraft.unmapped.C_26934808;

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
      if (mc.f_28396371.f_51635995 <= 0) {
         if (this.canStartLowHop()) {
            mc.f_28396371.m_47773948();
            double d;
            if (mc.f_28396371.f_21699669 != 0.0F && mc.f_28396371.f_33223369 == 0.0F) {
               d = 0.521;
            } else if (mc.f_28396371.f_33223369 != 0.0F) {
               d = 0.46;
            } else {
               d = this.getBaseMoveSpeed() * 1.8;
            }

            if (PlayerUtil.hasPotionEffect(C_26934808.f_83121517)) {
               d *= 1.0 + 0.11 * (mc.f_28396371.m_71815087(C_26934808.f_83121517).m_93377630() + 1);
            }

            if (PlayerUtil.hasPotionEffect(C_26934808.f_48331901)) {
               d *= 0.9F;
            }

            this.setMoveSpeed(d);
            this.airTicks = 0;
         } else {
            mc.getTimer().f_18308006 = 1.0F;
            if (this.getHorizontalSpeed() > 0.332) {
               this.setMoveSpeed(0.331);
            }

            if (this.airTicks == 4) {
               mc.f_28396371.f_35148123 = -0.315;
            }

            if (this.airTicks > 3) {
               mc.f_28396371.f_35148123 -= 4.0E-4;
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
      double moveStrafe = mc.f_28396371.f_92990329.f_54482307;
      double moveForward = mc.f_28396371.f_92990329.f_81168741;
      this.applyHorizontalMotion(moveSpeed, mc.f_28396371.f_80130373, moveStrafe, moveForward);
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
      mc.f_28396371.f_24826402 = d3 * d * d4 + d2 * d * d5;
      mc.f_28396371.f_21201587 = d3 * d * d5 - d2 * d * d4;
   }

   private float getHorizontalSpeed() {
      return (float)Math.sqrt(mc.f_28396371.f_24826402 * mc.f_28396371.f_24826402 + mc.f_28396371.f_21201587 * mc.f_28396371.f_21201587);
   }

   private double getBaseMoveSpeed() {
      double d = 0.2875;
      if (mc.f_28396371.m_27258118(C_26934808.f_83121517)) {
         d *= 1.0 + 0.2 * (mc.f_28396371.m_71815087(C_26934808.f_83121517).m_93377630() + 1);
      }

      return d;
   }

   private boolean canStartLowHop() {
      return this.isMoving() && mc.f_28396371.f_47825615;
   }
}
