package net.augustus.modules.modes.highjump;

import java.util.function.BiFunction;
import net.augustus.events.EventMotion;
import net.augustus.events.listeners.MotionListener;
import net.augustus.modules.movement.HighJump;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.player.PlayerUtil;

public class DamageHighJumpMode extends HighJumpMode implements MotionListener {
   public final DoubleValue damageHeight = new DoubleValue(this.parentModule, "DamageHeight", 1.0, 0.42, 5.0, 2, this.modeSetting)
      .named("Height")
      .visibleWhen(() -> this.isSelected());

   public DamageHighJumpMode(HighJump highJump, SettingGroup doubleValue) {
      super(highJump, doubleValue, "Damage");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new DamageHighJumpMode((HighJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      if (mc.f_28396371 != null) {
         PlayerUtil.damageSelfShort();
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(18);
   }

   @Override
   public void onPreMotion(EventMotion event) {
      if (mc.f_28396371.f_47825615 && mc.f_28396371.f_51635995 != 0) {
         mc.f_28396371.f_35148123 = this.damageHeight.getValue();
         this.groundTicks = 1;
      } else {
         this.groundTicks = 0;
      }
   }
}
