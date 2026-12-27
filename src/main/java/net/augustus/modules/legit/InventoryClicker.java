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
import net.minecraft.client.gui.screen.game.inventory.InventoryMenuScreen;
import net.minecraft.client.gui.screen.game.inventory.SurvivalInventoryScreen;
import net.minecraft.client.render.Window;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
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
      if (mc.screen instanceof InventoryMenuScreen
         && (!this.onlyOnShiftClick.getValue() || KeyboardInputUtil.isKeyDown(42) || KeyboardInputUtil.isKeyDown(54))
         && (!this.onlyOnShiftClick.getValue() || !this.onlyOnLeftClick.getValue() || MouseInputUtil.isButtonDown(0))) {
         if (this.onlyOnShiftClick.getValue() && this.onlyOnLeftClick.getValue()) {
            event.setOverrideMouseInput(true);
         }

         InventoryMenuScreen currentScreen = (InventoryMenuScreen)mc.screen;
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

         InventorySlot slotUnderMouse = this.getSlotUnderMouse(currentScreen, Mouse.getX(), Mouse.getY());
         boolean isHotbarFullForSlot = this.isHotbarFullForSlot(currentScreen, slotUnderMouse);
         if (!isHotbarFullForSlot && !this.wasHotbarFullForHoveredItem) {
            this.wasHotbarFullForHoveredItem = false;
            int n = this.cpsAccumulator.accumulate(this.cps.getLastIntValue());
            if (n > 0) {
               ActionRateAccumulator dcpsAccumulator2 = this.dcpsAccumulator;
               int lastIntValue4 = this.dcps.getLastIntValue();
               n += dcpsAccumulator2.accumulate(lastIntValue4);
            }

            if (n == 0 && this.forceClickOnItem.getValue() && slotUnderMouse != null && slotUnderMouse.hasItem()) {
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

   private InventorySlot getSlotUnderMouse(InventoryMenuScreen guiContainer, int n, int n2) {
      Window sr = new Window(mc);

      for (int i = 0; i < guiContainer.menu.slots.size(); i++) {
         InventorySlot slot = guiContainer.menu.getSlot(i);
         int scaledWidth = sr.getWidth();
         int scaledHeight = sr.getHeight();
         if (guiContainer.isMouseOverSlot(slot, n * scaledWidth / mc.width, scaledHeight - n2 * scaledHeight / mc.height - 1)) {
            return slot;
         }
      }

      return null;
   }

   private boolean isHotbarFullForSlot(InventoryMenuScreen guiContainer, InventorySlot slot) {
      if (guiContainer instanceof SurvivalInventoryScreen && slot != null && !this.rightClick.getValue()) {
         ItemStack stack = slot.getItem();
         if (stack == null) {
            return false;
         }

         for (int i = 36; i < mc.player.playerMenu.slots.size(); i++) {
            if (slot.equals(mc.player.playerMenu.getSlot(i))) {
               return false;
            }
         }

         for (int j = 36; j < mc.player.playerMenu.slots.size(); j++) {
            ItemStack stack2 = mc.player.playerMenu.getSlot(j).getItem();
            if (stack2 == null) {
               return false;
            }

            if (stack2.getItem().getClass().equals(stack.getItem().getClass()) && stack.isStackable() && stack2.size < stack2.getMaxSize()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }
}
