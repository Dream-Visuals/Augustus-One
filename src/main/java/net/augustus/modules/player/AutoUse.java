package net.augustus.modules.player;

import java.awt.Color;
import java.util.Arrays;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.options.AutoUsePotionTriggerOption;
import net.augustus.utils.TickCounter;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.player.SilentSlotManager;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_98888256;

public class AutoUse extends Module implements SilentSlotListener, ClickListener {
   private final RandomizedRangeSettings minimumDelayBetweenUsages = new RandomizedRangeSettings(
      this, "Minimum delay between usages", 10.0, 20.0, 0.0, 200.0, 2
   );
   private final RandomizedRangeSettings tickDelayAfterSlotSwitch = new RandomizedRangeSettings(this, "Tick delay after slot switch", 2.0, 4.0, 0.0, 10.0, 0);
   private final RandomizedRangeSettings tickDelayBeforeBackswitch = new RandomizedRangeSettings(this, "Tick delay before backswitch", 2.0, 4.0, 0.0, 10.0, 0);
   private final DoubleValue itemId = new DoubleValue(this, "Item ID", 26.0, 0.0, 300.0, 0);
   private final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private final MultiOptionSetting potionEffectToTriggerUsage = new MultiOptionSetting(
      this, "Potion effect to trigger usage", Arrays.stream(AutoUsePotionTriggerOption.values()).sorted().toArray(AutoUsePotionTriggerOption[]::new)
   );
   private final TickCounter ticksAfterSwitch = new TickCounter();
   private final TickCounter totalUsageTicks = new TickCounter();
   private final TimeHelper timeHelper = new TimeHelper();
   private int itemHotbarSlot = -1;
   private boolean usingItem = false;

   public AutoUse() {
      super("AutoUse", "AutomatischeBenutzung", new Color(162, 242, 184), Categorys.PLAYER);
      AutoUsePotionTriggerOption.initSettings(this);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(34);
   }

   @Override
   public void onClick(EventClick event) {
      this.ticksAfterSwitch.increment();
      this.totalUsageTicks.increment();
      if (mc.f_70816363 != null) {
         this.ticksAfterSwitch.reset();
         this.totalUsageTicks.reset();
      }

      if (this.shouldUseItem()) {
         if (this.ticksAfterSwitch.getTicks() == this.tickDelayAfterSlotSwitch.getLastIntValue()) {
            event.addRightClicks(1);
         }

         if (this.totalUsageTicks.hasReached(this.tickDelayBeforeBackswitch.getLastIntValue() + this.tickDelayAfterSlotSwitch.getLastIntValue())) {
            this.timeHelper.reset();
            this.totalUsageTicks.reset();
            this.ticksAfterSwitch.reset();
            this.tickDelayBeforeBackswitch.nextValue();
            this.tickDelayAfterSlotSwitch.nextValue();
            this.minimumDelayBetweenUsages.nextValue();
         }
      }

      if (!this.isTriggerConditionMet()) {
         this.totalUsageTicks.reset();
         this.ticksAfterSwitch.reset();
      }
   }

   @Override
   public void onPostSilentSlot() {
      this.itemHotbarSlot = this.findTargetItemHotbarSlot();
      if (this.shouldUseItem()) {
         SilentSlotManager.requestSlot(this, 19, 1, this.silentSlotSwitching.getValue());
      }
   }

   private boolean isTriggerConditionMet() {
      boolean flag = false;
      boolean flag2 = false;

      for (AutoUsePotionTriggerOption option : AutoUsePotionTriggerOption.values()) {
         if (option.isSelected()) {
            flag2 = true;
            int id = AutoUsePotionTriggerOption.getPotion(option).m_09929622();
            if (!mc.f_28396371.m_29643372(id)) {
               flag = true;
               break;
            }

            if (mc.f_28396371.m_71815087(AutoUsePotionTriggerOption.getPotion(option)).m_58936292() / 20
               < AutoUsePotionTriggerOption.getMinDurationSetting(option).getValue()) {
               flag = true;
               break;
            }
         }
      }

      return this.timeHelper.reached(this.minimumDelayBetweenUsages.getLastValue() * 1000.0) && (flag || !flag2);
   }

   private boolean shouldUseItem() {
      return this.itemHotbarSlot >= 0 && mc.isNotInGui() && this.isTriggerConditionMet();
   }

   private int findTargetItemHotbarSlot() {
      C_98888256 itemById = C_98888256.m_06629599((int)this.itemId.getValue());
      if (itemById != null) {
         for (int i = 0; i < 9; i++) {
            C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i + 36).m_96527510();
            if (stack != null && stack.m_23235460().equals(itemById)) {
               return i;
            }
         }
      }

      return -1;
   }
}
