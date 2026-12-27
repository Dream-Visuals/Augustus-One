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
      if (this.shouldCrit() && mc.player.onGround && !mc.player.isOnFire() && mc.player.damagedTimer != 10 && mc.player.damagedTimer != 9) {
         mc.player.velocityY = 0.085;
      }
   }
}
