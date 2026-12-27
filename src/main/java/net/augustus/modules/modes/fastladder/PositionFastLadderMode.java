package net.augustus.modules.modes.fastladder;

import net.augustus.events.EventMotion;
import net.augustus.events.listeners.MotionListener;
import net.augustus.modules.movement.FastLadder;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_20099658.C_12465969;

public class PositionFastLadderMode extends FastLadderMode implements MotionListener {
   public final DoubleValue positionSpeed;
   public final DoubleValue positionTickDelay;

   public PositionFastLadderMode(FastLadder fastLadder, SettingGroup doubleValue) {
      super(fastLadder, doubleValue, "Position");
      DoubleValue positionSpeedSetting = new DoubleValue(this.parentModule, "PositionSpeed", 0.4, 0.2, 2.0, 3, this.modeSetting);
      positionSpeedSetting = positionSpeedSetting.named("Speed");
      this.positionSpeed = positionSpeedSetting.visibleWhen(() -> this.isSelected());
      this.positionTickDelay = new DoubleValue(this.parentModule, "PositionTickDelay", 0.0, 0.0, 20.0, 0, this.modeSetting)
         .named("TickDelay")
         .visibleWhen(() -> this.isSelected());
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

   @Override
   public void onPreMotion(EventMotion event) {
      if (((FastLadder)this.parentModule).isClimbing() && mc.f_28396371.f_41909716 % (this.positionTickDelay.getValue() + 1.0) == 0.0) {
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
