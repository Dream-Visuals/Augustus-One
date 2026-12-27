package net.augustus.modules.movement;

import java.awt.Color;
import java.util.function.BiFunction;
import net.augustus.events.EventMotion;
import net.augustus.events.listeners.MotionListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.modes.highjump.DamageHighJumpMode;
import net.augustus.modules.modes.highjump.MotionModifierHighJumpMode;
import net.augustus.modules.modes.highjump.VanillaHighJumpMode;
import net.augustus.settings.ModeSetting;
import net.augustus.utils.player.PlayerUtil;

public class HighJump extends Module implements MotionListener {
   public final ModeSetting modes;
   private int jumpTicks;

   public HighJump() {
      super("HighJump", "Hochsprung", new Color(131, 184, 222), Categorys.MOVEMENT);
      BiFunction[] biFunctions = new BiFunction[]{VanillaHighJumpMode.factory(), DamageHighJumpMode.factory()};
      this.modes = new ModeSetting(this, "Modes", "Vanilla", biFunctions).enableCustomModes(MotionModifierHighJumpMode.factory());
      this.jumpTicks = 0;
   }

   @Override
   public void onEnable() {
      this.jumpTicks = 0;
      if (mc.f_28396371 != null && this.modes.getSelectedValue().equals("Damage")) {
         PlayerUtil.damageSelfShort();
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(18);
   }

   @Override
   public void onPreMotion(EventMotion event) {
      this.setSuffix(this.modes.getSelectedValue());
   }
}
