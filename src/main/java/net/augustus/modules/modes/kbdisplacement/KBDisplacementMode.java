package net.augustus.modules.modes.kbdisplacement;

import net.augustus.modules.combat.KBDisplacement;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;

public abstract class KBDisplacementMode extends AbstractSubMode {
   public KBDisplacementMode(KBDisplacement kbDisplacement, SettingGroup doubleValue, String str) {
      super(kbDisplacement, doubleValue, str);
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

   public abstract Float computeDisplacementYaw(C_74425583 value, C_94584382 value2);
}
