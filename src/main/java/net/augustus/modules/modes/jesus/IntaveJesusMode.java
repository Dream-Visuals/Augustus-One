package net.augustus.modules.modes.jesus;

import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.movement.Jesus;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;

public class IntaveJesusMode extends AbstractJesusMode implements UpdateListener {
   public IntaveJesusMode(Jesus jesus, SettingGroup doubleValue) {
      super(jesus, doubleValue, "Intave");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(43);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
      if (this.shouldApplyJesus() && mc.player.isInWater() && MoveUtil.isMoving() && mc.player.ticks % 3 == 0 && mc.player.damagedTimer < 7) {
         MoveUtil.setSpeed(0.26F);
      }
   }
}
