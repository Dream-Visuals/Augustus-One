package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.events.EventTimer;
import net.augustus.events.listeners.TimerListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.KeybindSetting;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.input.KeyboardInputUtil;

public class Booster extends Module implements TimerListener {
   public final DoubleValue boostTicks = new DoubleValue(this, "BoostTicks", 2.0, 0.0, 20.0, 0);
   public final DoubleValue delay = new DoubleValue(this, "Delay", 2000.0, 0.0, 10000.0, 0);
   public final KeybindSetting keyToToggleBoost = new KeybindSetting(this, "Key to toggle boost");
   private final TimeHelper timeHelper = new TimeHelper();

   public Booster() {
      super("Booster", "Beschläuniger", new Color(214, 84, 186), Categorys.MOVEMENT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(41);
   }

   @Override
   public void onTimerSpeed(EventTimer event) {
   }

   @Override
   public void onTimerTick(EventTimer event) {
      if (KeyboardInputUtil.isKeyDown(this.keyToToggleBoost.getKeyCode()) && this.timeHelper.reached(this.delay.getValue())) {
         event.setExtraTicks((int)Math.max(0.0, this.boostTicks.getValue()));
         this.timeHelper.reset();
         this.sendChatMessage("Boosted");
      }
   }
}
