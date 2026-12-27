package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventMotion;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;

public class ReverseVelocityMode extends VelocityMode implements UpdateListener, MotionListener, PacketListener {
   public final DoubleValue xzVelocityStrength = new DoubleValue(this.parentModule, "XZ-Velocity Strength", 100.0, 0.0, 100.0, 0)
      .visibleWhen(() -> this.isSelected());
   public final DoubleValue yVelocityStrength = new DoubleValue(this.parentModule, "Y-Velocity Strength", 100.0, 0.0, 100.0, 0)
      .visibleWhen(() -> this.isSelected());
   public final DoubleValue reverseStart = new DoubleValue(this.parentModule, "ReverseStart", 9.0, 1.0, 10.0, 0, this.modeSetting)
      .visibleWhen(() -> this.isSelected());
   public final BooleanValue reverseStrafe = (BooleanValue)new BooleanValue(this.parentModule, "ReverseStrafe", false, this.modeSetting)
      .withVisibility(() -> this.isSelected());
   public final RangeSetting reverseStrafeEnd = new RangeSetting(
         this.parentModule, "ReverseStrafeEnd", "ReverseStrafeStart", 9.0, 7.0, 1.0, 10.0, 0, this.modeSetting
      )
      .withMaxFirst()
      .visibleWhen(() -> this.isReverseStrafeRangeVisible());

   public ReverseVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "Reverse");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(43);
      this.toggleEventSubscription(18);
      this.toggleEventSubscription(26);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new ReverseVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.canApplyVelocity() && !event.isCancelled()) {
         Packet packet = event.getPacket();
         if (mc.player != null && packet instanceof EntityVelocityS2CPacket) {
            EntityVelocityS2CPacket packet2 = (EntityVelocityS2CPacket)packet;
            if (packet2.getId() == mc.player.getNetworkId()) {
               packet2.setMotionX((int)(packet2.getVelocityX() * (this.xzVelocityStrength.getValue(true) / 100.0)));
               packet2.setMotionY((int)(packet2.getVelocityX() * (this.yVelocityStrength.getValue(true) / 100.0)));
               packet2.setMotionZ((int)(packet2.getVelocityZ() * (this.xzVelocityStrength.getValue(true) / 100.0)));
            }
         }
      }
   }

   @Override
   public void onPreUpdate() {
      if (this.canApplyVelocity() && mc.player.damagedTimer == this.reverseStart.getValue()) {
         mc.player.velocityX *= -1.0;
         mc.player.velocityZ *= -1.0;
         if (this.shouldReverseStrafe()) {
            MoveUtil.setSpeed((float)MoveUtil.getSpeed());
         }
      }
   }

   @Override
   public void onPreMotion(EventMotion event) {
   }

   @Override
   public void onPostMotion() {
      if (this.canApplyVelocity() && this.shouldReverseStrafe()) {
         MoveUtil.strafe();
      }
   }

   private boolean shouldReverseStrafe() {
      return this.reverseStrafe.getValue()
         && mc.player.damagedTimer <= this.reverseStrafeEnd.getMaxValue()
         && mc.player.damagedTimer >= this.reverseStrafeEnd.getMinValue()
         && mc.player.damagedTimer > 0;
   }

   private boolean isReverseStrafeRangeVisible() {
      return this.isSelected() && this.reverseStrafe.getValue();
   }
}
