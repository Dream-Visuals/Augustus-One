package net.augustus.modules.modes.kbdisplacement;

import java.util.function.BiFunction;
import net.augustus.modules.combat.KBDisplacement;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class ConstantKBDisplacementMode extends KBDisplacementMode {
   public final RandomizedRangeSettings yawOffset = (RandomizedRangeSettings)new RandomizedRangeSettings(
         this.parentModule, "YawOffset", 80.0, 100.0, -180.0, 180.0, 0, this.modeSetting
      )
      .withVisibility(() -> this.isSelected());

   public ConstantKBDisplacementMode(KBDisplacement kbDisplacement, SettingGroup doubleValue) {
      super(kbDisplacement, doubleValue, "Constant");
   }

   @Override
   public Float computeDisplacementYaw(LivingEntity entity, Vec3d vec) {
      return MathHelper.wrapDegrees(mc.player.yaw + (float)this.yawOffset.nextValue());
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new ConstantKBDisplacementMode((KBDisplacement)obj, (SettingGroup)obj2);
   }
}
