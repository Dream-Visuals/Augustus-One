package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventSafeWalk;
import net.augustus.events.listeners.SafeWalkListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_63816781;

public class SafeWalkVelocityMode extends VelocityMode implements SafeWalkListener {
   public SafeWalkVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "SafeWalk");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(33);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new SafeWalkVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPreSafeWalk(EventSafeWalk event) {
      if (this.canApplyVelocity()
         && mc.f_26407825.getBlockState(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 0.2, mc.f_28396371.f_97691941).m_41958956() instanceof C_63816781
         && mc.f_28396371.f_51635995 > 0) {
         event.setSafeWalk(true);
      }
   }
}
