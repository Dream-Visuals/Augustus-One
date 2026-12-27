package net.augustus.modules.modes.noweb;

import net.augustus.events.EventUpdate;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.modules.movement.NoWeb;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.TimeHelper;

public abstract class AbstractNoWebMode extends AbstractSubMode implements UpdateListener {
   public boolean wasInWeb = false;
   public final TimeHelper timeHelper = new TimeHelper();

   public AbstractNoWebMode(NoWeb noWeb, SettingGroup doubleValue, String str) {
      super(noWeb, doubleValue, str);
   }

   @Override
   public void onEnable() {
      this.wasInWeb = false;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(43);
   }

   @Override
   public void onPreUpdate(EventUpdate event) {
      if (!mc.f_28396371.isInWeb()) {
         this.timeHelper.reset();
      }

      if (mc.f_28396371.isInWeb() && ((NoWeb)this.parentModule).upDown.getValue() && this.timeHelper.reached(200L)) {
         if (mc.f_58088711.f_94470987.m_70603120()) {
            mc.f_28396371.f_35148123 = ((NoWeb)this.parentModule).upSpeed.getValue();
         } else if (mc.f_58088711.f_89071996.m_70603120()) {
            mc.f_28396371.f_35148123 = -((NoWeb)this.parentModule).downSpeed.getValue();
         }
      }

      if (!mc.f_28396371.isInWeb() && this.wasInWeb) {
         if (mc.f_28396371.getSpeedInAir() != 0.2) {
            mc.f_28396371.setSpeedInAir(0.02F);
         }

         if (mc.f_28396371.f_12506421 > 0.03) {
            mc.f_28396371.f_12506421 = 0.02F;
         }
      }

      this.wasInWeb = mc.f_28396371.isInWeb();
   }
}
