package net.augustus.modules.modes.noweb;

import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.movement.NoWeb;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;

public class Intave2NoWebMode extends AbstractNoWebMode implements UpdateListener, MoveInputListener {
   public Intave2NoWebMode(NoWeb noWeb, SettingGroup doubleValue) {
      super(noWeb, doubleValue, "Intave2");
   }

   @Override
   public void onEnable() {
      super.onEnable();
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(21);
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
      if (mc.f_28396371.isInWeb()
         && MoveUtil.isMoving()
         && ((NoWeb)this.parentModule).blockPlaceTimer.reached(600L)
         && mc.f_28396371.f_41909716 % this.getSlowTickInterval() != 0) {
         MoveUtil.setSpeed(mc.f_28396371.m_27780286() ? 0.7F : 0.51F);
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (((NoWeb)this.parentModule).blockPlaceTimer.reached(600L)
         && mc.f_28396371.isInWeb()
         && event.getMoveStrafe() == 0.0F
         && mc.f_58088711.f_15607202.m_70603120()) {
         event.setMoveForward(mc.f_28396371.f_41909716 % this.getSlowTickInterval() == 0 ? 0.0F : 1.0F);
      }
   }

   private int getSlowTickInterval() {
      return mc.f_28396371.m_27780286() ? 5 : 7;
   }
}
