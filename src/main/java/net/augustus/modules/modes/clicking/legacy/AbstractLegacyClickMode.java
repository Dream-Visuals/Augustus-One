package net.augustus.modules.modes.clicking.legacy;

import net.augustus.modules.Module;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.settings.SettingGroup;
import net.minecraft.entity.living.LivingEntity;

public abstract class AbstractLegacyClickMode extends AbstractSubMode {
   public AbstractLegacyClickMode(Module module, SettingGroup doubleValue, String str) {
      super(module, doubleValue, str);
   }

   public abstract int computeClicks(LivingEntity var1);

   public abstract void onClickPerformed(LivingEntity var1);

   public abstract void onTickUpdate();
}
