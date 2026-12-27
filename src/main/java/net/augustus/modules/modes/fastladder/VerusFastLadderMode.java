package net.augustus.modules.modes.fastladder;

import net.augustus.events.EventLadder;
import net.augustus.events.listeners.LadderListener;
import net.augustus.modules.movement.FastLadder;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;

public class VerusFastLadderMode extends FastLadderMode implements LadderListener {
   public final DoubleValue verusMotionY = new DoubleValue(this.parentModule, "VerusMotionY", 0.5, 0.2, 2.0, 3, this.modeSetting)
      .named("MotionY")
      .visibleWhen(() -> this.isSelected());

   public VerusFastLadderMode(FastLadder fastLadder, SettingGroup doubleValue) {
      super(fastLadder, doubleValue, "Verus");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(15);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onLadder(EventLadder event) {
      if (((FastLadder)this.parentModule).isOnClimbable() && mc.f_28396371.f_41909716 % 3 != 0) {
         event.setMotionY(this.verusMotionY.getValue());
      }
   }
}
