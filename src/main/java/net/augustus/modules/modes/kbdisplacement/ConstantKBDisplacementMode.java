package net.augustus.modules.modes.kbdisplacement;

import java.util.function.BiFunction;
import net.augustus.modules.combat.KBDisplacement;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;

public class ConstantKBDisplacementMode extends KBDisplacementMode {
   public final RandomizedRangeSettings yawOffset = (RandomizedRangeSettings)new RandomizedRangeSettings(
         this.parentModule, "YawOffset", 80.0, 100.0, -180.0, 180.0, 0, this.modeSetting
      )
      .withVisibility(() -> this.isSelected());

   public ConstantKBDisplacementMode(KBDisplacement kbDisplacement, SettingGroup doubleValue) {
      super(kbDisplacement, doubleValue, "Constant");
   }

   @Override
   public Float computeDisplacementYaw(C_74425583 entity, C_94584382 vec) {
      return C_45510667.m_83449261(mc.f_28396371.f_80130373 + (float)this.yawOffset.nextValue());
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new ConstantKBDisplacementMode((KBDisplacement)obj, (SettingGroup)obj2);
   }
}
