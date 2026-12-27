package net.augustus.modules.modes.clicking;

import java.util.ArrayList;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.modules.Module;
import net.augustus.modules.combat.helper.ClickModuleContext;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.ActionRateAccumulator;
import net.augustus.utils.TickCounter;
import net.augustus.utils.combat.CombatOptimizationUtil;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public class DragClickPatternMode extends AbstractClickPatternMode {
   private final RandomizedRangeSettings dragCPSInAir;
   private final RandomizedRangeSettings dragCPSInAirRecalculateTickDelay;
   private final RandomizedRangeSettings maxCPS;
   private final RandomizedRangeSettings maxCPSRecalculateTickDelay;
   private final DoubleValue minStandardDeviation;
   private final ArrayList recentClickCounts = new ArrayList();
   private final ActionRateAccumulator actionRateAccumulator = new ActionRateAccumulator(20, 0.0);
   private final TickCounter airCpsRecalcCounter = new TickCounter();
   private final TickCounter maxCpsRecalcCounter = new TickCounter();

   public DragClickPatternMode(Module module, SettingGroup doubleValue) {
      super(module, doubleValue, "DragClick");
      this.dragCPSInAir = (RandomizedRangeSettings)((RandomizedRangeSettings)new RandomizedRangeSettings(
               module, "DragCPSInAir", 4.0, 8.0, 0.0, 20.0, 0, doubleValue
            )
            .withDisplayNamePrefix("CPSInAir"))
         .withVisibility(() -> this.isSelected());
      this.dragCPSInAirRecalculateTickDelay = (RandomizedRangeSettings)((RandomizedRangeSettings)new RandomizedRangeSettings(
               module, "DragCPSInAirRecalculateTickDelay", 10.0, 30.0, 0.0, 60.0, 0, doubleValue
            )
            .withDisplayNamePrefix("CPSInAirRecalculateTickDelay"))
         .withoutNotInARow()
         .withVisibility(() -> this.isSelected());
      this.maxCPS = (RandomizedRangeSettings)new RandomizedRangeSettings(module, "MaxCPS", 18.0, 20.0, 1.0, 40.0, 0, doubleValue)
         .withVisibility(() -> this.isSelected());
      this.maxCPSRecalculateTickDelay = (RandomizedRangeSettings)new RandomizedRangeSettings(
            module, "MaxCPSRecalculateTickDelay", 3.0, 8.0, 1.0, 40.0, 0, doubleValue
         )
         .withoutNotInARow()
         .withVisibility(() -> this.isSelected());
      this.minStandardDeviation = new DoubleValue(module, "MinStandardDeviation", 0.5, 0.0, 1.0, 2, doubleValue).visibleWhen(() -> this.isSelected());
   }

   @Override
   public int computeClicks(EventClick event) {
      HitResult objectMouseOver = mc.crosshairTarget;
      int n;
      if (this.recentClickCounts.size() < 5) {
         n = 1;
      } else {
         if (this.maxCpsRecalcCounter.hasReached(this.maxCPSRecalculateTickDelay.getLastIntValue())) {
            this.maxCpsRecalcCounter.reset();
            this.maxCPSRecalculateTickDelay.nextSecureValue();
            this.maxCPS.nextSecureValue();
         }

         n = CombatOptimizationUtil.chooseOptimalClickCount(this.recentClickCounts, 21, this.minStandardDeviation.getValue(), this.maxCPS.getLastIntValue());
      }

      if (ClientManagers.moduleManager.smartClicking.isSuppressingClicks()) {
         n = 0;
      }

      if (objectMouseOver == null || objectMouseOver.type != Type.ENTITY) {
         if (this.airCpsRecalcCounter.hasReached(this.dragCPSInAirRecalculateTickDelay.getLastIntValue())) {
            this.airCpsRecalcCounter.reset();
            this.dragCPSInAirRecalculateTickDelay.nextSecureValue();
            this.dragCPSInAir.nextSecureValue();
         }

         n = this.actionRateAccumulator.accumulate(this.dragCPSInAir.getLastIntValue());
      } else if (n == 0 && ((ClickModuleContext)this.parentModule).isCritFixEnabled() && mc.crosshairTarget != null) {
         boolean flag = ClientManagers.moduleManager.criticals.isToggled()
            || mc.player.fallDistance > 0.0F
               && !mc.player.onGround
               && !mc.player.isClimbing()
               && !mc.player.isInWater()
               && !mc.player.hasStatusEffect(StatusEffect.BLINDNESS)
               && mc.player.vehicle == null
               && mc.crosshairTarget.entity instanceof LivingEntity;
         if (!((ClickModuleContext)this.parentModule).hasLandedCrit() && flag) {
            n = 1;
         }
      }

      this.recentClickCounts.add(n);

      while (this.recentClickCounts.size() > 21) {
         this.recentClickCounts.remove(0);
      }

      return n;
   }

   @Override
   public void onTick() {
      this.airCpsRecalcCounter.increment();
      this.maxCpsRecalcCounter.increment();
   }

   @Override
   public void updateEventSubscriptions() {
   }

   @Override
   public void onEnable() {
      this.recentClickCounts.clear();
   }

   @Override
   public void onDisable() {
      this.recentClickCounts.clear();
   }
}
