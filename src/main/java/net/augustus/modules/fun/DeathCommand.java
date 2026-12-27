package net.augustus.modules.fun;

import java.awt.Color;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.DynamicSettingList;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.TextInputSetting;
import net.augustus.utils.TimeHelper;

public class DeathCommand extends Module implements TickListener {
   private final RandomizedRangeSettings delay = new RandomizedRangeSettings(this, "Delay", 0.0, 0.0, 0.0, 2000.0, 0).withoutNotInARow();
   public final DynamicSettingList messageAtDeath = new DynamicSettingList(
         this, "Message at death", n -> new TextInputSetting(this, "Message_" + n, "/warp ffa"), 1, 50
      )
      .withInitialCount(1);
   private final TimeHelper timeHelper = new TimeHelper();
   private boolean commandSent = false;
   private boolean wasDead = false;

   public DeathCommand() {
      super("DeathCommand", "Tötungsbefehl", new Color(156, 194, 255), Categorys.FUN);
   }

   @Override
   public void onEnable() {
      this.commandSent = false;
      this.wasDead = false;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   @Override
   public void onPostTick() {
      if (mc.f_28396371 != null) {
         if (mc.f_28396371.getCurrentHealth() <= 0.0F) {
            if (!this.wasDead) {
               this.commandSent = false;
               this.timeHelper.reset();
            }

            this.wasDead = true;
         } else {
            this.wasDead = false;
         }

         if (this.timeHelper.reached((long)this.delay.getLastIntValue()) && !this.commandSent) {
            this.messageAtDeath.nextEntry();
            TextInputSetting textInputSetting = (TextInputSetting)this.messageAtDeath.nextEntry();
            if (textInputSetting != null) {
               mc.f_28396371.m_83442988(textInputSetting.getValue());
            }

            this.commandSent = true;
         }
      }
   }
}
