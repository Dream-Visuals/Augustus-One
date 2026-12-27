package net.augustus.modules.legit;

import java.awt.Color;
import net.augustus.events.EventInventoryClick;
import net.augustus.events.listeners.InventoryClickListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.ActionRateAccumulator;
import net.augustus.utils.TickCounter;
import net.augustus.utils.input.KeyboardInputUtil;
import net.augustus.utils.input.MouseInputUtil;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_88708284;
import org.lwjgl.input.Mouse;

public class InventoryClicker extends Module implements TickListener, InventoryClickListener {
   private final RandomizedRangeSettings cps = new RandomizedRangeSettings(this, " CPS", 16.0, 17.0, 0.0, 40.0, 0);
   private final RandomizedRangeSettings cpsRecalculateDelay = new RandomizedRangeSettings(this, " CPS recalculate delay", 3.0, 8.0, 0.0, 30.0, 0)
      .withoutNotInARow();
   private final RandomizedRangeSettings dcps = new RandomizedRangeSettings(this, " DCPS", 3.0, 5.0, 0.0, 20.0, 0);
   private final RandomizedRangeSettings dcpsRecalculateDelay = new RandomizedRangeSettings(this, " DCPS recalculate delay", 3.0, 8.0, 0.0, 30.0, 0)
      .withoutNotInARow();
   private final ActionRateAccumulator cpsAccumulator = new ActionRateAccumulator(20, 0.0);
   private final ActionRateAccumulator dcpsAccumulator = new ActionRateAccumulator(20, 0.0);
   private final TickCounter cpsRecalculateCounter = new TickCounter();
   private final TickCounter dcpsRecalculateCounter = new TickCounter();
   private final BooleanValue rightClick = new BooleanValue(this, "RightClick", false);
   private final BooleanValue forceClickOnItem = new BooleanValue(this, "ForceClickOnItem", false);
   private final BooleanValue onlyOnShiftClick = new BooleanValue(this, "OnlyOnShiftClick", true);
   private final BooleanValue onlyOnLeftClick;
   private boolean wasHotbarFullForHoveredItem;

   public InventoryClicker() {
      super("InventoryClicker", "AutomatischesInventarKlicken", new Color(119, 234, 247), Categorys.LEGIT);
      BooleanValue booleanValue = new BooleanValue(this, "OnlyOnLeftClick", true);
      BooleanValue onlyOnShiftClick2 = this.onlyOnShiftClick;
      this.onlyOnLeftClick = (BooleanValue)booleanValue.withVisibility(() -> onlyOnShiftClick2.getValue());
      this.wasHotbarFullForHoveredItem = false;
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(51);
   }

   @Override
   public void onLateTick() {
      this.cpsRecalculateCounter.increment();
      this.dcpsRecalculateCounter.increment();
   }

   public void onPreClick() {
   }

   public void onPostClick() {
   }

   @Override
   public void onInventoryClick(EventInventoryClick event) {
      if (mc.f_70816363 instanceof C_87711245
         && (!this.onlyOnShiftClick.getValue() || KeyboardInputUtil.isKeyDown(42) || KeyboardInputUtil.isKeyDown(54))
         && (!this.onlyOnShiftClick.getValue() || !this.onlyOnLeftClick.getValue() || MouseInputUtil.isButtonDown(0))) {
         if (this.onlyOnShiftClick.getValue() && this.onlyOnLeftClick.getValue()) {
            event.setOverrideMouseInput(true);
         }

         C_87711245 currentScreen = (C_87711245)mc.f_70816363;
         TickCounter cpsRecalculateCounter2 = this.cpsRecalculateCounter;
         if (cpsRecalculateCounter2.hasReached(this.cpsRecalculateDelay.getLastIntValue())) {
            this.cpsRecalculateCounter.reset();
            this.cpsRecalculateDelay.nextValue();
            this.cps.nextValue();
         }

         cpsRecalculateCounter2 = this.dcpsRecalculateCounter;
         if (cpsRecalculateCounter2.hasReached(this.dcpsRecalculateDelay.getLastIntValue())) {
            this.dcpsRecalculateCounter.reset();
            this.dcpsRecalculateDelay.nextValue();
            this.dcps.nextValue();
         }

         C_12356698 slotUnderMouse = this.getSlotUnderMouse(currentScreen, Mouse.getX(), Mouse.getY());
         boolean isHotbarFullForSlot = this.isHotbarFullForSlot(currentScreen, slotUnderMouse);
         if (!isHotbarFullForSlot && !this.wasHotbarFullForHoveredItem) {
            this.wasHotbarFullForHoveredItem = false;
            int n = this.cpsAccumulator.accumulate(this.cps.getLastIntValue());
            if (n > 0) {
               ActionRateAccumulator dcpsAccumulator2 = this.dcpsAccumulator;
               int lastIntValue4 = this.dcps.getLastIntValue();
               n += dcpsAccumulator2.accumulate(lastIntValue4);
            }

            if (n == 0 && this.forceClickOnItem.getValue() && slotUnderMouse != null && slotUnderMouse.m_66326040()) {
               n++;
            }

            for (int i = 0; i < n; i++) {
               if (this.rightClick.getValue()) {
                  event.incrementRightClicks();
               } else {
                  event.incrementLeftClicks();
               }
            }
         } else {
            this.wasHotbarFullForHoveredItem = isHotbarFullForSlot;
         }
      }
   }

   private C_12356698 getSlotUnderMouse(C_87711245 guiContainer, int n, int n2) {
      C_43718703 sr = new C_43718703(mc);

      for (int i = 0; i < guiContainer.f_76651046.f_84566804.size(); i++) {
         C_12356698 slot = guiContainer.f_76651046.m_89372629(i);
         int scaledWidth = sr.m_39119333();
         int scaledHeight = sr.m_16103615();
         if (guiContainer.m_42710124(slot, n * scaledWidth / mc.f_31800787, scaledHeight - n2 * scaledHeight / mc.f_74192110 - 1)) {
            return slot;
         }
      }

      return null;
   }

   private boolean isHotbarFullForSlot(C_87711245 guiContainer, C_12356698 slot) {
      if (guiContainer instanceof C_85589673 && slot != null && !this.rightClick.getValue()) {
         C_88708284 stack = slot.m_96527510();
         if (stack == null) {
            return false;
         } else {
            for (int i = 36; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
               if (slot.equals(mc.f_28396371.f_67740326.m_89372629(i))) {
                  return false;
               }
            }

            for (int j = 36; j < mc.f_28396371.f_67740326.f_84566804.size(); j++) {
               C_88708284 stack2 = mc.f_28396371.f_67740326.m_89372629(j).m_96527510();
               if (stack2 == null) {
                  return false;
               }

               if (stack2.m_23235460().getClass().equals(stack.m_23235460().getClass()) && stack.m_72175305() && stack2.f_60602012 < stack2.m_02549920()) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }
}
