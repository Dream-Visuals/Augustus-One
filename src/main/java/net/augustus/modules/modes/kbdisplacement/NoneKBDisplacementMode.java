package net.augustus.modules.modes.kbdisplacement;

import java.util.function.BiFunction;
import net.augustus.modules.combat.KBDisplacement;
import net.augustus.settings.SettingGroup;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Vec3d;

public class NoneKBDisplacementMode extends KBDisplacementMode {
   public NoneKBDisplacementMode(KBDisplacement kbDisplacement, SettingGroup doubleValue) {
      super(kbDisplacement, doubleValue, "None");
   }

   @Override
   public Float computeDisplacementYaw(LivingEntity entity, Vec3d vec) {
      return null;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new NoneKBDisplacementMode((KBDisplacement)obj, (SettingGroup)obj2);
   }
}
