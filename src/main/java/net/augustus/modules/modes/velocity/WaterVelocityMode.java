package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_27971442;

public class WaterVelocityMode extends VelocityMode implements PacketListener {
   private final DoubleValue waterInterval = new DoubleValue(this.parentModule, "WaterInterval", 1.0, 1.0, 3.0, 0, this.modeSetting)
      .visibleWhen(() -> this.isSelected());
   private int waterHitCount = 0;

   public WaterVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "Water");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new WaterVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
   }

   @Override
   public void onEnable() {
      this.waterHitCount = 0;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.canApplyVelocity() && !event.isCancelled() && mc.f_28396371 != null) {
         C_03562565 packet = event.getPacket();
         if (packet instanceof C_27971442) {
            C_27971442 packet2 = (C_27971442)packet;
            if (packet2.m_74342766() == mc.f_28396371.m_27036738()) {
               if (!mc.f_28396371.m_26067036()) {
                  this.waterHitCount = 0;
               } else {
                  int n = Math.max(1, (int)this.waterInterval.getValue());
                  if (this.waterHitCount % n == 0) {
                     packet2.setMotionX(0);
                     packet2.setMotionZ(0);
                  }

                  this.waterHitCount++;
               }
            }
         }
      }
   }
}
