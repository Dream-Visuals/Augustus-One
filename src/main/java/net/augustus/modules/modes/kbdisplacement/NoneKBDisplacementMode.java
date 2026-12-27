package net.augustus.modules.modes.kbdisplacement;

import java.util.function.BiFunction;
import net.augustus.modules.combat.KBDisplacement;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;

public class NoneKBDisplacementMode extends KBDisplacementMode {
   public NoneKBDisplacementMode(KBDisplacement kbDisplacement, SettingGroup doubleValue) {
      super(kbDisplacement, doubleValue, "None");
   }

   @Override
   public Float computeDisplacementYaw(C_74425583 entity, C_94584382 vec) {
      return null;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new NoneKBDisplacementMode((KBDisplacement)obj, (SettingGroup)obj2);
   }
}
