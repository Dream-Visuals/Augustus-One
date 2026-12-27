package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_27971442;

public class HypixelTestVelocityMode extends VelocityMode implements PacketListener {
   public HypixelTestVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "HypixelTest");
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
      return (obj, obj2) -> new HypixelTestVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_27971442 && this.canApplyVelocity()) {
         C_27971442 packet2 = (C_27971442)packet;
         if (packet2.m_74342766() == mc.f_28396371.m_27036738()) {
            event.cancel();
            if (mc.f_28396371.f_47825615 && packet2.m_20197962() / 8000.0 < 0.2 && packet2.m_20197962() / 8000.0 > 0.41995) {
               mc.f_28396371.f_35148123 = packet2.m_20197962() / 8000.0;
            }
         }
      }
   }
}
