package net.augustus.modules.modes.clicking;

import net.augustus.events.EventClick;
import net.augustus.modules.Module;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.settings.SettingGroup;
import net.minecraft.world.HitResult.Type;

public abstract class AbstractClickPatternMode extends AbstractSubMode {
   public AbstractClickPatternMode(Module module, SettingGroup doubleValue, String str) {
      super(module, doubleValue, str);
   }

   public abstract int computeClicks(EventClick var1);

   public abstract void onTick();

   public boolean simulatesMousePress() {
      return false;
   }

   public boolean isNotLookingAtEntity() {
      return mc.crosshairTarget == null || mc.crosshairTarget.type != Type.ENTITY;
   }

   public Module getParentModule() {
      return this.parentModule;
   }
}
