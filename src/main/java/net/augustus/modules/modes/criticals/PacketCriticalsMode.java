package net.augustus.modules.modes.criticals;

import java.util.function.BiFunction;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.modules.combat.Criticals;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_20099658.C_80598010;

public class PacketCriticalsMode extends CriticalsMode implements AttackEntityListener {
   public PacketCriticalsMode(Criticals criticals, SettingGroup doubleValue) {
      super(criticals, doubleValue, "Packet");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(1);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new PacketCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.shouldCrit()) {
         mc.f_28396371.f_92520382.m_43500316(new C_80598010(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + 6.0E-15, mc.f_28396371.f_97691941, false));
         mc.f_28396371.f_92520382.m_43500316(new C_20099658(false));
      }
   }
}
