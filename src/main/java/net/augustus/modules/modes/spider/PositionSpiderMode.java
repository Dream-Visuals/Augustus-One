package net.augustus.modules.modes.spider;

import java.util.function.BiFunction;
import net.augustus.events.EventMotion;
import net.augustus.events.listeners.MotionListener;
import net.augustus.modules.movement.Spider;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_20099658.C_12465969;

public class PositionSpiderMode extends AbstractSpiderMode implements MotionListener {
   public final DoubleValue positionSpeed = new DoubleValue(this.parentModule, "PositionSpeed", 0.4, 0.2, 2.0, 3, this.modeSetting)
      .named("Speed")
      .visibleWhen(() -> this.isSelected());
   public final DoubleValue tickDelayPosition = new DoubleValue(this.parentModule, "TickDelayPosition", 0.0, 0.0, 20.0, 0, this.modeSetting)
      .named("TickDelay")
      .visibleWhen(() -> this.isSelected());

   public PositionSpiderMode(Spider spider, SettingGroup doubleValue) {
      super(spider, doubleValue, "Position");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(18);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new PositionSpiderMode((Spider)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPreMotion(EventMotion event) {
      if (this.canClimbWall() && mc.f_28396371.f_41909716 % (this.tickDelayPosition.getValue() + 1.0) == 0.0) {
         mc.f_28396371
            .f_92520382
            .m_43500316(
               new C_12465969(
                  mc.f_28396371.f_78826675,
                  mc.f_28396371.f_31030949 + (float)this.positionSpeed.getValue(),
                  mc.f_28396371.f_97691941,
                  mc.f_28396371.f_80130373,
                  mc.f_28396371.f_03549461,
                  false
               )
            );
         mc.f_28396371.m_70517412(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + (float)this.positionSpeed.getValue(), mc.f_28396371.f_97691941);
      }
   }
}
