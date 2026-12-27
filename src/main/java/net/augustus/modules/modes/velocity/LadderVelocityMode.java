package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_27971442;

public class LadderVelocityMode extends VelocityMode implements PacketListener {
   private final BooleanValue ladderXZOnly = (BooleanValue)new BooleanValue(this.parentModule, "LadderXZOnly", true, this.modeSetting)
      .withVisibility(() -> this.isSelected());

   public LadderVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "Ladder");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new LadderVelocityMode((Velocity)obj, (SettingGroup)obj2);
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

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.canApplyVelocity() && !event.isCancelled() && mc.f_28396371 != null && event.getPacket() instanceof C_27971442 && mc.f_28396371.m_05676876()) {
         C_27971442 packet2 = (C_27971442)event.getPacket();
         if (packet2.m_74342766() == mc.f_28396371.m_27036738()) {
            packet2.setMotionX(0);
            packet2.setMotionZ(0);
            if (!this.ladderXZOnly.getValue()) {
               packet2.setMotionY(0);
            }
         }
      }
   }
}
