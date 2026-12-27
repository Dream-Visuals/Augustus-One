package net.augustus.modules.modes.clicking.legacy;

import net.augustus.modules.Module;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_74425583;

public abstract class AbstractLegacyClickMode extends AbstractSubMode {
   public AbstractLegacyClickMode(Module module, SettingGroup doubleValue, String str) {
      super(module, doubleValue, str);
   }

   public abstract int computeClicks(C_74425583 value);

   public abstract void onClickPerformed(C_74425583 value);

   public abstract void onTickUpdate();
}
