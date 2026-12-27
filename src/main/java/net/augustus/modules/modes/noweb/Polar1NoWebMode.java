package net.augustus.modules.modes.noweb;

import net.augustus.events.EventMoveInput;
import net.augustus.events.EventWebSlowDown;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.events.listeners.WebSlowDownListener;
import net.augustus.modules.movement.NoWeb;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TickCounter;

public class Polar1NoWebMode extends AbstractNoWebMode implements UpdateListener, WebSlowDownListener, MoveInputListener {
   private final TickCounter tickCounter = new TickCounter();

   public Polar1NoWebMode(NoWeb noWeb, SettingGroup doubleValue) {
      super(noWeb, doubleValue, "Polar1");
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(49);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
      this.tickCounter.increment();
      if (!mc.f_28396371.isInWeb()) {
         this.tickCounter.reset();
      } else if (mc.f_28396371.f_47825615 && this.tickCounter.hasReached(2) && mc.f_58088711.f_15607202.m_70603120()) {
         mc.f_28396371.f_35148123 = 1.0E-5;
         MoveUtil.addMotion(0.34, false);
      }
   }

   @Override
   public void onWebSlowDown(EventWebSlowDown event) {
      if (this.tickCounter.hasReached(2) && !mc.f_28396371.f_47825615) {
         if (mc.f_28396371.airTicks > 1) {
            event.setHorizontalFactor(1.0);
         } else {
            event.setHorizontalFactor(0.45);
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (mc.f_28396371.isInWeb() && !this.tickCounter.hasReached(2)) {
      }
   }
}
