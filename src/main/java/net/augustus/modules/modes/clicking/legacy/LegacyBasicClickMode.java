package net.augustus.modules.modes.clicking.legacy;

import java.util.function.BiFunction;
import net.augustus.modules.Module;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.TimeHelper;
import net.minecraft.entity.living.LivingEntity;

public class LegacyBasicClickMode extends AbstractLegacyClickMode {
   private final RandomizedRangeSettings basicDelay = (RandomizedRangeSettings)new RandomizedRangeSettings(
         this.parentModule, "BasicDelay", 50.0, 100.0, 0.0, 400.0, 0, this.modeSetting
      )
      .withDisplayNamePrefix("Delay");
   private final TimeHelper timeHelper = new TimeHelper();

   public LegacyBasicClickMode(Module module, SettingGroup doubleValue) {
      super(module, doubleValue, "Basic");
   }

   @Override
   public int computeClicks(LivingEntity entity) {
      boolean flag = this.timeHelper.reached(this.basicDelay.getLastIntValue());
      if (flag) {
         this.timeHelper.reset();
      }

      return flag ? 1 : 0;
   }

   @Override
   public void onClickPerformed(LivingEntity entity) {
      this.basicDelay.nextValue();
   }

   @Override
   public void onTickUpdate() {
   }

   @Override
   public void updateEventSubscriptions() {
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new LegacyBasicClickMode((Module)obj, (SettingGroup)obj2);
   }
}
