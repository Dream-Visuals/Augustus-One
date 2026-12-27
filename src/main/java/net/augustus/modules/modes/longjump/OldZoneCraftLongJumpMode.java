package net.augustus.modules.modes.longjump;

import java.util.function.BiFunction;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.movement.LongJump;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.player.PlayerUtil;

public class OldZoneCraftLongJumpMode extends AbstractLongJumpMode implements UpdateListener {
   private boolean boosted = false;

   public OldZoneCraftLongJumpMode(LongJump longJump, SettingGroup doubleValue) {
      super(longJump, doubleValue, "OldZoneCraft");
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(43);
   }

   @Override
   public void onEnable() {
      this.boosted = false;
      if (mc.f_28396371 != null) {
         PlayerUtil.damageSelfShort();
      }
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new OldZoneCraftLongJumpMode((LongJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      event.setMoveForward(this.boosted ? 1.0F : 0.0F);
   }

   @Override
   public void onPreUpdate() {
      if (mc.f_28396371.f_51635995 > 0) {
         mc.getTimer().f_18308006 = 1.2F;
         MoveUtil.setSpeed(0.48F);
         mc.f_28396371.f_35148123 = 0.62F;
         this.boosted = true;
      } else {
         mc.getTimer().f_18308006 = 1.0F;
      }

      if (this.boosted && mc.f_28396371.f_80036488 > 0.0F) {
         mc.f_28396371.f_35148123 = -0.1;
      }
   }
}
