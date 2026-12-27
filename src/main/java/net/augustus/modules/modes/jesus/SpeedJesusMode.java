package net.augustus.modules.modes.jesus;

import net.augustus.events.listeners.TickListener;
import net.augustus.modules.movement.Jesus;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;

public class SpeedJesusMode extends AbstractJesusMode implements TickListener {
   private final DoubleValue speedSpeed = new DoubleValue(this.parentModule, "SpeedSpeed", 1.0, 0.0, 20.0, 2, this.modeSetting)
      .named("Speed")
      .visibleWhen(() -> this.isSelected());
   private final BooleanValue speedModifyMotionY = (BooleanValue)((BooleanValue)new BooleanValue(
            this.parentModule, "SpeedModifyMotionY", true, this.modeSetting
         )
         .withDisplayName("ModifyMotionY"))
      .withVisibility(() -> this.isSelected());

   public SpeedJesusMode(Jesus jesus, SettingGroup doubleValue) {
      super(jesus, doubleValue, "Speed");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onTick() {
      if (this.shouldApplyJesus() && mc.f_28396371.m_26067036()) {
         if (!mc.f_58088711.f_94470987.m_70603120() && !mc.f_58088711.f_89071996.m_70603120() && this.speedModifyMotionY.getValue()) {
            mc.f_28396371.f_35148123 = 0.0;
         }

         mc.f_28396371.m_66390769(mc.f_28396371.f_33223369, mc.f_28396371.f_21699669, (float)(this.speedSpeed.getValue() / 100.0));
      }
   }
}
