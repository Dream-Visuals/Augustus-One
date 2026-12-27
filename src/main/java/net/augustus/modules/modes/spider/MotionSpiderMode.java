package net.augustus.modules.modes.spider;

import java.util.function.BiFunction;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.movement.Spider;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;

public class MotionSpiderMode extends AbstractSpiderMode implements TickListener {
   public final DoubleValue customMotion = new DoubleValue(this.parentModule, "CustomMotion", 0.3, 0.0, 2.0, 3, this.modeSetting)
      .visibleWhen(() -> this.isSelected());
   public final DoubleValue tickDelay = new DoubleValue(this.parentModule, "TickDelay", 0.0, 0.0, 20.0, 0, this.modeSetting)
      .visibleWhen(() -> this.isSelected());

   public MotionSpiderMode(Spider spider, SettingGroup doubleValue) {
      super(spider, doubleValue, "Motion");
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

   public static BiFunction factory() {
      return (obj, obj2) -> new MotionSpiderMode((Spider)obj, (SettingGroup)obj2);
   }

   @Override
   public void onTick() {
      if (this.canClimbWall() && mc.f_28396371.f_41909716 % (this.tickDelay.getValue() + 1.0) == 0.0) {
         mc.f_28396371.f_35148123 = (float)this.customMotion.getValue();
      }
   }
}
