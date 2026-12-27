package net.augustus.modules.modes.kbdisplacement;

import java.util.function.BiFunction;
import net.augustus.modules.combat.KBDisplacement;
import net.augustus.modules.combat.KnockbackSimulationResult;
import net.augustus.modules.combat.helper.KnockbackTrajectoryUtil;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.ModeSetting;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;

public class DynamicKBDisplacementMode extends KBDisplacementMode {
   public final DoubleValue minFallDownDistance = new DoubleValue(this.parentModule, "MinFallDownDistance", 20.0, 0.0, 100.0, 0, this.modeSetting)
      .visibleWhen(() -> this.isSelected());
   public final DoubleValue candidates = new DoubleValue(this.parentModule, "Candidates", 16.0, 4.0, 36.0, 0, this.modeSetting)
      .visibleWhen(() -> this.isSelected());
   public final ModeSetting dynamicFallbackMode = new ModeSetting(
         this.parentModule,
         "DynamicFallbackMode",
         "Constant",
         this.modeSetting,
         new BiFunction[]{ConstantKBDisplacementMode.factory(), NoneKBDisplacementMode.factory()}
      )
      .named("FallbackMode")
      .visibleWhen(() -> this.isSelected());

   public DynamicKBDisplacementMode(KBDisplacement kbDisplacement, SettingGroup doubleValue) {
      super(kbDisplacement, doubleValue, "Dynamic");
   }

   @Override
   public Float computeDisplacementYaw(C_74425583 entity, C_94584382 vec) {
      int value = (int)this.minFallDownDistance.getValue();
      int value2 = (int)this.candidates.getValue();
      float f = 0.0F;
      double negativeinfinity = Double.NEGATIVE_INFINITY;
      float f2 = 360.0F / value2;

      for (int i = 0; i < value2; i++) {
         float f3 = i * f2;
         KnockbackSimulationResult result = KnockbackTrajectoryUtil.simulateKnockback(entity, vec, f3, value);
         if (result.dropScore > negativeinfinity && result.fallsOffEdge) {
            negativeinfinity = result.dropScore;
            System.out.println(entity.f_31030949 - result.endPosition.f_95060918);
            f = f3;
         }
      }

      return negativeinfinity <= 0.0
         ? ((KBDisplacementMode)this.dynamicFallbackMode.getAbstractSubMode()).computeDisplacementYaw(entity, vec)
         : C_45510667.m_83449261(f);
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new DynamicKBDisplacementMode((KBDisplacement)obj, (SettingGroup)obj2);
   }
}
