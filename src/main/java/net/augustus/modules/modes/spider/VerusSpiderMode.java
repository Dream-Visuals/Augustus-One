package net.augustus.modules.modes.spider;

import java.util.function.BiFunction;
import net.augustus.events.EventMotion;
import net.augustus.events.listeners.MotionListener;
import net.augustus.modules.movement.Spider;
import net.augustus.settings.SettingGroup;

public class VerusSpiderMode extends AbstractSpiderMode implements MotionListener {
   public VerusSpiderMode(Spider spider, SettingGroup doubleValue) {
      super(spider, doubleValue, "Verus");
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
      return (obj, obj2) -> new VerusSpiderMode((Spider)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPreMotion(EventMotion event) {
      if (this.canClimbWall() && mc.player.collidingHorizontally && mc.player.ticks % 4 != 0) {
         mc.player.velocityY = 0.5;
      }
   }
}
