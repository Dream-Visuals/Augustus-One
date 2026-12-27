package net.augustus.modules.modes.criticals;

import java.util.function.BiFunction;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.modules.combat.Criticals;
import net.augustus.settings.SettingGroup;

public class IntaveLowHopCriticalsMode extends CriticalsMode implements AttackEntityListener {
   public IntaveLowHopCriticalsMode(Criticals criticals, SettingGroup doubleValue) {
      super(criticals, doubleValue, "IntaveLowHop");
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
      return (obj, obj2) -> new IntaveLowHopCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.shouldCrit() && mc.f_28396371.f_47825615 && !mc.f_28396371.m_52552341() && mc.f_28396371.f_51635995 != 10 && mc.f_28396371.f_51635995 != 9) {
         mc.f_28396371.f_35148123 = 0.085;
      }
   }
}
