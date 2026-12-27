package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_20099658.C_80598010;

public class SpoofVelocityMode extends VelocityMode implements PacketListener {
   public SpoofVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "Spoof");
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
      return (obj, obj2) -> new SpoofVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_27971442 && this.canApplyVelocity()) {
         C_27971442 packet2 = (C_27971442)packet;
         if (packet2.m_74342766() == mc.f_28396371.m_27036738()) {
            event.cancel();
            mc.m_55181026()
               .m_43500316(
                  new C_80598010(
                     mc.f_28396371.f_78826675 + packet2.m_07745354() / 8000.0,
                     mc.f_28396371.f_31030949 + packet2.m_20197962() / 8000.0,
                     mc.f_28396371.f_97691941 + packet2.m_21923455() / 8000.0,
                     false
                  )
               );
         }
      }
   }
}
