package net.augustus.modules.modes.noweb;

import net.augustus.events.EventMoveInput;
import net.augustus.events.EventOrientCamera;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.OrientCameraListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.movement.NoWeb;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.SettingGroup;

public class IntaveOldNoWebMode extends AbstractNoWebMode implements UpdateListener, MoveInputListener, OrientCameraListener {
   public final BooleanValue intaveOldHideSneakAnimation;

   public IntaveOldNoWebMode(NoWeb noWeb, SettingGroup doubleValue) {
      super(noWeb, doubleValue, "IntaveOld");
      BooleanValue booleanValue = new BooleanValue(this.parentModule, "IntaveOldHideSneakAnimation", true, this.modeSetting);
      booleanValue = (BooleanValue)booleanValue.withDisplayName("HideSneakAnimation");
      this.intaveOldHideSneakAnimation = (BooleanValue)booleanValue.withVisibility(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(24);
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
      if (mc.f_28396371.isInWeb()) {
         mc.f_28396371.f_47825615 = false;
         if (mc.f_28396371.f_09676126) {
            if (mc.f_28396371.f_92990329.f_54482307 == 0.0F && mc.f_58088711.f_15607202.m_70603120()) {
               mc.f_28396371.f_12506421 = 0.74F;
               return;
            }

            mc.f_28396371.f_12506421 = 0.2F;
            mc.f_28396371.f_47825615 = true;
         } else {
            mc.f_28396371.f_12506421 = 1.0F;
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (mc.f_28396371.f_09676126) {
         if (mc.f_28396371.isInWeb() && event.getMoveStrafe() == 0.0F && mc.f_58088711.f_15607202.m_70603120()) {
            event.setMoveForward(mc.f_28396371.f_41909716 % 2 == 0 ? 0.0F : 1.0F);
         }
      } else if (mc.f_28396371.isInWeb()) {
         if (mc.f_28396371.m_27780286()) {
            event.setMoveForward(0.0F);
         }

         event.setSneak(true);
      }
   }

   @Override
   public void onOrientCamera(EventOrientCamera event) {
      if (mc.f_28396371.isInWeb() && this.intaveOldHideSneakAnimation.getValue()) {
         event.setEyeHeight(1.62F);
      }
   }
}
