package net.augustus.modules.modes.noweb;

import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.movement.NoWeb;
import net.augustus.settings.SettingGroup;

public class IntaveNoWebMode extends AbstractNoWebMode implements UpdateListener, MoveInputListener {
   public IntaveNoWebMode(NoWeb noWeb, SettingGroup doubleValue) {
      super(noWeb, doubleValue, "Intave");
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(21);
   }

   @Override
   public void onPreUpdate() {
      if (mc.f_28396371.isInWeb() && ((NoWeb)this.parentModule).blockPlaceTimer.reached(600L)) {
         mc.f_28396371.f_47825615 = false;
         if (mc.f_28396371.f_92990329.f_54482307 == 0.0F && mc.f_58088711.f_15607202.m_70603120()) {
            mc.f_28396371.f_12506421 = mc.f_28396371.f_09676126 ? 0.74F : 0.68F;
            return;
         }

         mc.f_28396371.f_12506421 = 0.02F;
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (((NoWeb)this.parentModule).blockPlaceTimer.reached(600L)
         && mc.f_28396371.isInWeb()
         && event.getMoveStrafe() == 0.0F
         && mc.f_58088711.f_15607202.m_70603120()) {
         event.setMoveForward(mc.f_28396371.f_41909716 % 5 == 0 ? 0.0F : 1.0F);
      }
   }
}
