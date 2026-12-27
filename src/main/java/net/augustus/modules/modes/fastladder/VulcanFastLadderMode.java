package net.augustus.modules.modes.fastladder;

import net.augustus.events.EventLadder;
import net.augustus.events.listeners.LadderListener;
import net.augustus.modules.movement.FastLadder;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_98608386;
import net.minecraft.unmapped.C_98608386.C_61305662;

public class VulcanFastLadderMode extends FastLadderMode implements LadderListener {
   public final DoubleValue vulcanMotionY = new DoubleValue(this.parentModule, "VulcanMotionY", 5.0, 0.2, 10.0, 3, this.modeSetting)
      .named("MotionY")
      .visibleWhen(() -> this.isSelected());

   public VulcanFastLadderMode(FastLadder fastLadder, SettingGroup doubleValue) {
      super(fastLadder, doubleValue, "Vulcan");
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
      if (((FastLadder)this.parentModule).isOnClimbable()) {
         double d = 0.0;
         double i = this.vulcanMotionY.getValue() % 1.0;

         while (i <= this.vulcanMotionY.getValue() && (this.isClimbableAtYOffset(i) || this.isClimbableAtYOffset(i - 1.0))) {
            d = i++;
         }

         event.setMotionY(d);
         mc.f_28396371
            .f_92520382
            .m_43500316(
               new C_98608386(
                  C_61305662.f_86491769,
                  new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + 1.0, mc.f_28396371.f_97691941),
                  C_28786548.f_49145803
               )
            );
      }
   }
}
