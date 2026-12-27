package net.augustus.modules.modes.clicking;

import net.augustus.events.EventClick;
import net.augustus.modules.Module;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_24654288.C_25850426;

public abstract class AbstractClickPatternMode extends AbstractSubMode {
   public AbstractClickPatternMode(Module module, SettingGroup doubleValue, String str) {
      super(module, doubleValue, str);
   }

   public abstract int computeClicks(EventClick eventClick);

   public abstract void onTick();

   public boolean simulatesMousePress() {
      return false;
   }

   public boolean isNotLookingAtEntity() {
      return mc.f_81460813 == null || mc.f_81460813.f_92820457 != C_25850426.f_19478796;
   }

   public Module getParentModule() {
      return this.parentModule;
   }
}
