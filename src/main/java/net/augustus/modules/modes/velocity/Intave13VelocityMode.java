package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;

public class Intave13VelocityMode extends VelocityMode implements UpdateListener {
   public Intave13VelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "Intave13");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(43);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new Intave13VelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPreUpdate() {
      if (this.canApplyVelocity() && mc.f_28396371.f_51635995 != 0 && mc.f_28396371.f_80036488 < 3.0F && mc.f_28396371.f_76585361) {
         MoveUtil.setSpeed(0.195F);
      }
   }
}
