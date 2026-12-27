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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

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
      if (mc.screen != null) {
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
            int id = AutoUsePotionTriggerOption.getPotion(option).getId();
            if (!mc.player.hasStatusEffect(id)) {
               flag = true;
               break;
            }

            if (mc.player.getEffectInstance(AutoUsePotionTriggerOption.getPotion(option)).getDuration() / 20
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
      Item itemById = Item.byId((int)this.itemId.getValue());
      if (itemById != null) {
         for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.playerMenu.getSlot(i + 36).getItem();
            if (stack != null && stack.getItem().equals(itemById)) {
               return i;
            }
         }
      }

      return -1;
   }
}
