package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04411667;
import net.minecraft.unmapped.C_27971442;

public class BasicVelocityMode extends VelocityMode implements PacketListener {
   private final SettingGroup velocityPacket = new SettingGroup(this.parentModule, "VelocityPacket", true, this.modeSetting)
      .visibleWhen(() -> this.isSelected());
   public final DoubleValue xzVelocityInAir = new DoubleValue(this.parentModule, "XZVelocityInAir", 0.0, -100.0, 100.0, 0, this.velocityPacket);
   public final DoubleValue yVelocityInAir = new DoubleValue(this.parentModule, "YVelocityInAir", 0.0, -100.0, 100.0, 0, this.velocityPacket);
   public final BooleanValue cancelAir = (BooleanValue)new BooleanValue(this.parentModule, "CancelAir", true, this.velocityPacket)
      .withVisibility(() -> this.isCancelAirVisible());
   public final DoubleValue xzVelocityOnGround = new DoubleValue(this.parentModule, "XZVelocityOnGround", 0.0, -100.0, 100.0, 0, this.velocityPacket);
   public final DoubleValue yVelocityOnGround = new DoubleValue(this.parentModule, "YVelocityOnGround", 0.0, -100.0, 100.0, 0, this.velocityPacket);
   public final BooleanValue cancelGround = (BooleanValue)new BooleanValue(this.parentModule, "CancelGround", true, this.velocityPacket)
      .withVisibility(() -> this.isCancelGroundVisible());
   private final SettingGroup explosionPacket = new SettingGroup(this.parentModule, "ExplosionPacket", true, this.modeSetting)
      .visibleWhen(() -> this.isSelected());
   public final BooleanValue explosion = new BooleanValue(this.parentModule, "Explosion", true, this.explosionPacket);
   public final DoubleValue xzVelocityInAirExplosion;
   public final DoubleValue yVelocityInAirExplosion;
   public final BooleanValue cancelAirExplosion;
   public final DoubleValue xzVelocityOnGroundExplosion;
   public final DoubleValue yVelocityOnGroundExplosion;
   public final BooleanValue cancelGroundExplosion;
   private final SettingGroup intervalOptions;
   private final BooleanValue intervals;
   private final DoubleValue intervalVelocity;
   private final DoubleValue intervalExplosion;
   private int velocityPacketCount;
   private int explosionPacketCount;

   public BasicVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "Basic");
      DoubleValue xZVelocityInAirExplosion = new DoubleValue(this.parentModule, "XZVelocityInAirExplosion", 0.0, -100.0, 100.0, 0, this.explosionPacket);
      BooleanValue explosion2 = this.explosion;
      BooleanValue booleanValue3 = explosion2;
      this.xzVelocityInAirExplosion = xZVelocityInAirExplosion.visibleWhen(() -> booleanValue3.getValue());
      DoubleValue yVelocityInAirExplosion2 = new DoubleValue(this.parentModule, "YVelocityInAirExplosion", 0.0, -100.0, 100.0, 0, this.explosionPacket);
      explosion2 = this.explosion;
      BooleanValue booleanValue4 = explosion2;
      this.yVelocityInAirExplosion = yVelocityInAirExplosion2.visibleWhen(() -> booleanValue4.getValue());
      this.cancelAirExplosion = (BooleanValue)new BooleanValue(this.parentModule, "CancelAirExplosion", true, this.explosionPacket)
         .withVisibility(() -> this.isCancelAirExplosionVisible());
      DoubleValue xZVelocityOnGroundExplosion = new DoubleValue(this.parentModule, "XZVelocityOnGroundExplosion", 0.0, -100.0, 100.0, 0, this.explosionPacket);
      explosion2 = this.explosion;
      BooleanValue booleanValue6 = explosion2;
      this.xzVelocityOnGroundExplosion = xZVelocityOnGroundExplosion.visibleWhen(() -> booleanValue6.getValue());
      DoubleValue yVelocityOnGroundExplosion2 = new DoubleValue(this.parentModule, "YVelocityOnGroundExplosion", 0.0, -100.0, 100.0, 0, this.explosionPacket);
      final BooleanValue explosion3 = this.explosion;
      this.yVelocityOnGroundExplosion = yVelocityOnGroundExplosion2.visibleWhen(() -> explosion3.getValue());
      this.cancelGroundExplosion = (BooleanValue)new BooleanValue(this.parentModule, "CancelGroundExplosion", true, this.explosionPacket)
         .withVisibility(() -> this.isCancelGroundExplosionVisible());
      this.intervalOptions = new SettingGroup(this.parentModule, "IntervalOptions", true, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.intervals = new BooleanValue(this.parentModule, "Intervals", false, this.intervalOptions);
      DoubleValue intervalVelocitySetting = new DoubleValue(this.parentModule, "IntervalVelocity", 1.0, 1.0, 10.0, 0, this.intervalOptions);
      final BooleanValue intervals2 = this.intervals;
      this.intervalVelocity = intervalVelocitySetting.visibleWhen(() -> intervals2.getValue());
      this.intervalExplosion = new DoubleValue(this.parentModule, "IntervalExplosion", 1.0, 1.0, 10.0, 0, this.intervalOptions)
         .visibleWhen(() -> this.isExplosionIntervalVisible());
      this.velocityPacketCount = 0;
      this.explosionPacketCount = 0;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new BasicVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.canApplyVelocity()) {
         C_03562565 packet = event.getPacket();
         if (packet instanceof C_27971442) {
            C_27971442 packet2 = (C_27971442)packet;
            if (packet2.m_74342766() == mc.f_28396371.m_27036738()) {
               this.velocityPacketCount++;
               if (this.velocityPacketCount % this.intervalVelocity.getValue() != 0.0 && this.intervals.getValue()) {
                  return;
               }

               if (mc.f_28396371.f_47825615) {
                  if (this.cancelGround.getValue()) {
                     if (this.xzVelocityOnGround.getValue() == 0.0) {
                        packet2.setApplyHorizontalVelocity(false);
                     }

                     if (this.yVelocityOnGround.getValue() == 0.0) {
                        packet2.setApplyVerticalVelocity(false);
                     }
                  }

                  packet2.setMotionX((int)(packet2.m_07745354() * this.xzVelocityOnGround.getValue() / 100.0));
                  packet2.setMotionY((int)(packet2.m_20197962() * this.yVelocityOnGround.getValue() / 100.0));
                  packet2.setMotionZ((int)(packet2.m_21923455() * this.xzVelocityOnGround.getValue() / 100.0));
               } else {
                  if (this.cancelAir.getValue()) {
                     if (this.xzVelocityInAir.getValue() == 0.0) {
                        packet2.setApplyHorizontalVelocity(false);
                     }

                     if (this.yVelocityInAir.getValue() == 0.0) {
                        packet2.setApplyVerticalVelocity(false);
                     }
                  }

                  packet2.setMotionX((int)(packet2.m_07745354() * this.xzVelocityInAir.getValue() / 100.0));
                  packet2.setMotionY((int)(packet2.m_20197962() * this.yVelocityInAir.getValue() / 100.0));
                  packet2.setMotionZ((int)(packet2.m_21923455() * this.xzVelocityInAir.getValue() / 100.0));
               }
            }
         } else if (packet instanceof C_04411667 && this.explosion.getValue()) {
            this.explosionPacketCount++;
            if (this.explosionPacketCount % this.intervalExplosion.getValue() != 0.0 && this.intervals.getValue()) {
               return;
            }

            C_04411667 packet3 = (C_04411667)packet;
            if (mc.f_28396371.f_47825615) {
               packet3.setMotionX((float)(packet3.getMotionX() * this.xzVelocityOnGroundExplosion.getValue() / 100.0));
               packet3.setMotionY((float)(packet3.getMotionY() * this.yVelocityOnGroundExplosion.getValue() / 100.0));
               packet3.setMotionZ((float)(packet3.getMotionZ() * this.xzVelocityOnGroundExplosion.getValue() / 100.0));
               if (!this.cancelGroundExplosion.getValue()) {
                  if (this.xzVelocityOnGroundExplosion.getValue() == 0.0) {
                     packet3.setResetHorizontalMotion(true);
                  }

                  if (this.yVelocityOnGroundExplosion.getValue() == 0.0) {
                     packet3.setResetVerticalMotion(true);
                  }
               }
            } else {
               packet3.setMotionX((float)(packet3.getMotionX() * this.xzVelocityInAirExplosion.getValue() / 100.0));
               packet3.setMotionY((float)(packet3.getMotionY() * this.yVelocityInAirExplosion.getValue() / 100.0));
               packet3.setMotionZ((float)(packet3.getMotionZ() * this.xzVelocityInAirExplosion.getValue() / 100.0));
               if (!this.cancelAirExplosion.getValue()) {
                  if (this.xzVelocityInAirExplosion.getValue() == 0.0) {
                     packet3.setResetHorizontalMotion(true);
                  }

                  if (this.yVelocityInAirExplosion.getValue() == 0.0) {
                     packet3.setResetVerticalMotion(true);
                  }
               }
            }
         }
      }
   }

   private boolean isExplosionIntervalVisible() {
      return this.intervals.getValue() && this.explosion.getValue();
   }

   private boolean isCancelGroundExplosionVisible() {
      return (this.xzVelocityOnGroundExplosion.getValue() == 0.0 || this.yVelocityOnGroundExplosion.getValue() == 0.0) && this.explosion.getValue();
   }

   private boolean isCancelAirExplosionVisible() {
      return (this.xzVelocityInAirExplosion.getValue() == 0.0 || this.yVelocityInAirExplosion.getValue() == 0.0) && this.explosion.getValue();
   }

   private boolean isCancelGroundVisible() {
      return this.xzVelocityOnGround.getValue() == 0.0 || this.yVelocityOnGround.getValue() == 0.0;
   }

   private boolean isCancelAirVisible() {
      return this.xzVelocityInAir.getValue() == 0.0 || this.yVelocityInAir.getValue() == 0.0;
   }
}
