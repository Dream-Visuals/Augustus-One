package net.augustus.modules.modes.clicking.legacy;

import java.util.ArrayList;
import java.util.function.BiFunction;
import net.augustus.ClientManagers;
import net.augustus.modules.Module;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.ActionRateAccumulator;
import net.augustus.utils.TickCounter;
import net.augustus.utils.combat.CombatOptimizationUtil;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class LegacyDragClickMode extends AbstractLegacyClickMode {
   private final RandomizedRangeSettings dragCPSInAir = (RandomizedRangeSettings)new RandomizedRangeSettings(
         this.parentModule, "DragCPSInAir", 4.0, 8.0, 0.0, 20.0, 0, this.modeSetting
      )
      .withDisplayNamePrefix("CPSInAir");
   private final RandomizedRangeSettings dragCPSInAirRecalculateTickDelay;
   private final RandomizedRangeSettings dragMaxCPS;
   private final RandomizedRangeSettings dragMaxCPSRecalculateTickDelay;
   private final DoubleValue dragMinStandardDeviation;
   private final ActionRateAccumulator actionRateAccumulator;
   private final ArrayList recentClickCounts;
   private final TickCounter maxCpsRecalcCounter;
   private final TickCounter airCpsRecalcCounter;

   public LegacyDragClickMode(Module module, SettingGroup doubleValue) {
      super(module, doubleValue, "DragClick");
      RandomizedRangeSettings randomizedRangeSettings2 = new RandomizedRangeSettings(
         this.parentModule, "DragCPSInAirRecalculateTickDelay", 10.0, 30.0, 0.0, 60.0, 0, this.modeSetting
      );
      this.dragCPSInAirRecalculateTickDelay = ((RandomizedRangeSettings)randomizedRangeSettings2.withDisplayNamePrefix("CPSInAirRecalculateTickDelay"))
         .withoutNotInARow();
      randomizedRangeSettings2 = new RandomizedRangeSettings(this.parentModule, "DragMaxCPS", 18.0, 20.0, 1.0, 40.0, 0, this.modeSetting);
      this.dragMaxCPS = (RandomizedRangeSettings)randomizedRangeSettings2.withDisplayNamePrefix("MaxCPS");
      randomizedRangeSettings2 = new RandomizedRangeSettings(this.parentModule, "DragMaxCPSRecalculateTickDelay", 3.0, 8.0, 1.0, 40.0, 0, this.modeSetting)
         .withoutNotInARow();
      this.dragMaxCPSRecalculateTickDelay = (RandomizedRangeSettings)randomizedRangeSettings2.withDisplayNamePrefix("MaxCPSRecalculateTickDelay");
      this.dragMinStandardDeviation = new DoubleValue(this.parentModule, "DragMinStandardDeviation", 0.5, 0.0, 1.0, 2, this.modeSetting)
         .named("MinStandardDeviation");
      this.actionRateAccumulator = new ActionRateAccumulator(20, 0.0);
      this.recentClickCounts = new ArrayList();
      this.maxCpsRecalcCounter = new TickCounter();
      this.airCpsRecalcCounter = new TickCounter();
   }

   @Override
   public int computeClicks(C_74425583 entity) {
      C_24654288 objectMouseOver = mc.f_81460813;
      int n;
      if (this.recentClickCounts.size() < 5) {
         n = 1;
      } else {
         if (this.maxCpsRecalcCounter.hasReached(this.dragMaxCPSRecalculateTickDelay.getLastIntValue())) {
            this.maxCpsRecalcCounter.reset();
            this.dragMaxCPSRecalculateTickDelay.nextSecureValue();
            this.dragMaxCPS.nextSecureValue();
         }

         n = CombatOptimizationUtil.chooseOptimalClickCount(
            this.recentClickCounts, 21, this.dragMinStandardDeviation.getValue(), this.dragMaxCPS.getLastIntValue()
         );
      }

      if (ClientManagers.moduleManager.smartClicking.isSuppressingClicks()) {
         n = 0;
      }

      if (objectMouseOver == null || objectMouseOver.f_92820457 != C_25850426.f_19478796) {
         if (this.airCpsRecalcCounter.hasReached(this.dragCPSInAirRecalculateTickDelay.getLastIntValue())) {
            this.airCpsRecalcCounter.reset();
            this.dragCPSInAirRecalculateTickDelay.nextSecureValue();
            this.dragCPSInAir.nextSecureValue();
         }

         n = this.actionRateAccumulator.accumulate(this.dragCPSInAir.getLastIntValue());
      }

      this.recentClickCounts.add(n);

      while (this.recentClickCounts.size() > 21) {
         this.recentClickCounts.remove(0);
      }

      return n;
   }

   @Override
   public void onClickPerformed(C_74425583 entity) {
   }

   @Override
   public void onTickUpdate() {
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

   public static BiFunction factory() {
      return (obj, obj2) -> new LegacyDragClickMode((Module)obj, (SettingGroup)obj2);
   }
}
