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
      if (!mc.player.isInWeb()) {
         this.timeHelper.reset();
      }

      if (mc.player.isInWeb() && ((NoWeb)this.parentModule).upDown.getValue() && this.timeHelper.reached(200L)) {
         if (mc.options.jumpKey.isPressed()) {
            mc.player.velocityY = ((NoWeb)this.parentModule).upSpeed.getValue();
         } else if (mc.options.sneakKey.isPressed()) {
            mc.player.velocityY = -((NoWeb)this.parentModule).downSpeed.getValue();
         }
      }

      if (!mc.player.isInWeb() && this.wasInWeb) {
         if (mc.player.getSpeedInAir() != 0.2) {
            mc.player.setSpeedInAir(0.02F);
         }

         if (mc.player.speedInAir > 0.03) {
            mc.player.speedInAir = 0.02F;
         }
      }

      this.wasInWeb = mc.player.isInWeb();
   }
}
