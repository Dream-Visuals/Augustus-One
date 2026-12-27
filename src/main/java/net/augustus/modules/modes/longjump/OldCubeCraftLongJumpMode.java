package net.augustus.modules.modes.longjump;

import java.util.function.BiFunction;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.movement.LongJump;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.player.PlayerUtil;

public class OldCubeCraftLongJumpMode extends AbstractLongJumpMode implements UpdateListener {
   private int airTicks = 0;

   public OldCubeCraftLongJumpMode(LongJump longJump, SettingGroup doubleValue) {
      super(longJump, doubleValue, "OldCubeCraft");
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(43);
   }

   @Override
   public void onEnable() {
      if (mc.f_28396371 != null && mc.f_28396371.f_47825615) {
         PlayerUtil.damageSelfPacket();
      }
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new OldCubeCraftLongJumpMode((LongJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPreUpdate() {
      mc.f_28396371.f_12506421 = 0.028F;
      if (mc.f_28396371.f_47825615) {
         if (mc.f_28396371.f_51635995 != 0) {
            this.airTicks = 0;
            mc.f_28396371.f_35148123 = 0.6;
            MoveUtil.addMotion(0.3, false);
         }
      } else {
         if (this.airTicks == 1) {
            MoveUtil.addMotion(0.2, false);
         }

         mc.getTimer().f_18308006 = 0.7F;
         if (mc.f_28396371.f_35148123 > 0.0) {
            mc.f_28396371.f_35148123 += 0.06F;
         } else if (mc.f_28396371.f_35148123 > -0.4) {
            mc.f_28396371.f_35148123 += 0.042;
         }
      }

      this.airTicks++;
   }
}
