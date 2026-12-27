package net.augustus.modules.legit;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.augustus.events.EventInventoryClose;
import net.augustus.events.listeners.InventoryCloseListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.settings.options.RefillItemTypeOption;
import net.augustus.utils.ActionRateAccumulator;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.player.ContainerSlotQuery;
import net.augustus.utils.player.ContainerUtil;
import net.augustus.utils.player.InventoryUtil;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.client.gui.screen.game.inventory.SurvivalInventoryScreen;
import net.minecraft.client.render.Window;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class Refill extends Module implements SilentSlotListener, InventoryCloseListener, RenderListener {
   private final BooleanValue autoOpen = new BooleanValue(this, "AutoOpen", false);
   private final RandomizedRangeSettings autoOpenDelay;
   private final BooleanValue autoClose;
   private final RandomizedRangeSettings autoCloseDelay;
   private final RandomizedRangeSettings startDelay;
   private final MultiOptionSetting types;
   private final BooleanValue blockInvActions;
   private final SettingGroup craftGroup;
   private final BooleanValue craft;
   private final DoubleValue reCraftIfSoupsLowerThan;
   private final BooleanValue craftInstant;
   private final DoubleValue maxMouseMoveSpeedCraft;
   private final RandomizedRangeSettings craftCPS;
   private final SettingGroup refillGroup;
   private final BooleanValue refillInstant;
   private final DoubleValue maxMouseMoveSpeedRefill;
   private final RandomizedRangeSettings refillCPS;
   private final RandomizedRangeSettings missClickRate;
   private final RandomizedRangeSettings failRate;
   private final RandomizedRangeSettings doubleClickRate;
   private final StringValue sequence;
   private final TimeHelper inventoryOpenTimer;
   private final ActionRateAccumulator missClickAccumulator;
   private final ActionRateAccumulator failClickAccumulator;
   private final ActionRateAccumulator doubleClickAccumulator;
   private int lastClickedSlot;
   private final ActionRateAccumulator clickRateAccumulator;
   private double refillMouseMoveBudget;
   private double craftMouseMoveBudget;
   private boolean performedAction;
   private final TimeHelper autoOpenTimer;
   private final TimeHelper autoCloseTimer;
   private boolean awaitingAutoCloseStart;
   private final TimeHelper lastInventoryActionTimer;

   public Refill() {
      super("Refill", "Auffüllen", new Color(66, 203, 245), Categorys.LEGIT);
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(this, "AutoOpenDelay", 150.0, 250.0, 0.0, 1000.0, 0).withoutNotInARow();
      BooleanValue autoOpen2 = this.autoOpen;
      BooleanValue booleanValue = autoOpen2;
      this.autoOpenDelay = (RandomizedRangeSettings)randomizedRangeSettings.withVisibility(() -> booleanValue.getValue());
      this.autoClose = new BooleanValue(this, "AutoClose", true);
      RandomizedRangeSettings randomizedRangeSettings2 = new RandomizedRangeSettings(this, "AutoCloseDelay", 150.0, 250.0, 0.0, 1000.0, 0).withoutNotInARow();
      autoOpen2 = this.autoClose;
      BooleanValue booleanValue2 = autoOpen2;
      this.autoCloseDelay = (RandomizedRangeSettings)randomizedRangeSettings2.withVisibility(() -> booleanValue2.getValue());
      this.startDelay = new RandomizedRangeSettings(this, "StartDelay", 200.0, 260.0, 0.0, 1000.0, 0).withoutNotInARow();
      this.types = new MultiOptionSetting(this, "Types", RefillItemTypeOption.values());
      this.blockInvActions = new BooleanValue(this, "BlockInvActions", false);
      this.craftGroup = ((SettingGroup)new SettingGroup(this, "CraftGroup", true).withDisplayName("Craft")).visibleWhen(RefillItemTypeOption.SOUPS::isSelected);
      this.craft = new BooleanValue(this, "Craft", true, this.craftGroup);
      DoubleValue reCraftIfSoupsLowerThan2 = new DoubleValue(this, "ReCraftIfSoupsLowerThan", 4.0, 0.0, 20.0, 0, this.craftGroup);
      autoOpen2 = this.craft;
      BooleanValue booleanValue3 = autoOpen2;
      this.reCraftIfSoupsLowerThan = reCraftIfSoupsLowerThan2.visibleWhen(() -> booleanValue3.getValue());
      BooleanValue booleanValue4 = new BooleanValue(this, "CraftInstant", false, this.craftGroup);
      autoOpen2 = this.craft;
      BooleanValue booleanValue5 = autoOpen2;
      this.craftInstant = (BooleanValue)booleanValue4.withVisibility(() -> booleanValue5.getValue());
      this.maxMouseMoveSpeedCraft = new DoubleValue(this, "MaxMouseMoveSpeedCraft", 19.0, 0.0, 200.0, 0, this.craftGroup)
         .named("MaxMouseMoveSpeed")
         .visibleWhen(() -> this.isCraftMouseSpeedVisible());
      RandomizedRangeSettings randomizedRangeSettings3 = new RandomizedRangeSettings(this, "CraftCPS", 13.0, 16.0, 0.0, 20.0, 0, this.craftGroup)
         .withoutNotInARow();
      SettingVisibilityCondition condition7 = () -> this.craft.getValue() && !this.craftInstant.getValue();
      this.craftCPS = (RandomizedRangeSettings)randomizedRangeSettings3.withVisibility(condition7);
      this.refillGroup = (SettingGroup)new SettingGroup(this, "RefillGroup", true).withDisplayName("Refill");
      this.refillInstant = new BooleanValue(this, "RefillInstant", false, this.refillGroup);
      this.maxMouseMoveSpeedRefill = new DoubleValue(this, "MaxMouseMoveSpeedRefill", 19.0, 0.0, 200.0, 0, this.refillGroup)
         .named("MaxMouseMoveSpeed")
         .visibleWhen(() -> this.isRefillMouseSpeedVisible());
      this.refillCPS = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "RefillCPS", 10.0, 15.0, 0.0, 20.0, 0, this.refillGroup)
         .withoutNotInARow()
         .withVisibility(() -> this.isRefillCpsVisible());
      this.missClickRate = new RandomizedRangeSettings(this, "MissClickRate", 5.0, 10.0, 0.0, 100.0, 0, this.refillGroup).withoutNotInARow();
      this.failRate = new RandomizedRangeSettings(this, "FailRate", 5.0, 10.0, 0.0, 100.0, 0, this.refillGroup).withoutNotInARow();
      this.doubleClickRate = new RandomizedRangeSettings(this, "DoubleClickRate", 5.0, 10.0, 0.0, 100.0, 0, this.refillGroup).withoutNotInARow();
      this.sequence = new StringValue(this, "Sequence", "Basic", new String[]{"Basic", "Nearest", "Random"}, this.refillGroup);
      this.inventoryOpenTimer = new TimeHelper();
      this.missClickAccumulator = new ActionRateAccumulator(100, 0.0);
      this.failClickAccumulator = new ActionRateAccumulator(100, 0.0);
      this.doubleClickAccumulator = new ActionRateAccumulator(100, 0.0);
      this.lastClickedSlot = -1;
      this.clickRateAccumulator = new ActionRateAccumulator(20, 0.0);
      this.refillMouseMoveBudget = 0.0;
      this.craftMouseMoveBudget = 0.0;
      this.performedAction = false;
      this.autoOpenTimer = new TimeHelper();
      this.autoCloseTimer = new TimeHelper();
      this.awaitingAutoCloseStart = true;
      this.lastInventoryActionTimer = new TimeHelper();
   }

   @Override
   public void onEnable() {
      this.performedAction = false;
      this.awaitingAutoCloseStart = true;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(52, 2);
      this.toggleEventSubscription(34);
   }

   @Override
   public void onPostSilentSlot() {
      if (this.autoOpen.getValue() && mc.screen == null && !mc.interactionManager.hasCreativeInventory()) {
         RefillItemTypeOption soups = RefillItemTypeOption.SOUPS;
         int size2 = soups.findMatchingSlots(36, mc.player.playerMenu.slots.size()).size();
         soups = RefillItemTypeOption.HEAL_POTS;
         int size4 = soups.findMatchingSlots(36, mc.player.playerMenu.slots.size()).size();
         int n;
         if (RefillItemTypeOption.SOUPS.isSelected()) {
            n = RefillItemTypeOption.SOUPS.findMatchingSlots(9, 36).size();
         } else {
            n = 0;
         }

         int n2 = n;
         int n3;
         if (RefillItemTypeOption.HEAL_POTS.isSelected()) {
            n3 = RefillItemTypeOption.HEAL_POTS.findMatchingSlots(9, 36).size();
         } else {
            n3 = 0;
         }

         int n4 = n3;
         long l;
         if (RefillItemTypeOption.SOUPS.isSelected()) {
            l = ContainerSlotQuery.of(mc.player.playerMenu).filterItemExact(Items.BOWL).count();
         } else {
            l = 0L;
         }

         long l2 = l;
         long l3;
         if (RefillItemTypeOption.SOUPS.isSelected()) {
            l3 = ContainerSlotQuery.of(mc.player.playerMenu).filterItemExact(Item.byId(40)).count();
         } else {
            l3 = 0L;
         }

         long l4 = l3;
         long l5;
         if (RefillItemTypeOption.SOUPS.isSelected()) {
            l5 = ContainerSlotQuery.of(mc.player.playerMenu).filterItemExact(Item.byId(39)).count();
         } else {
            l5 = 0L;
         }

         long l6 = l5;
         if (size2 == 0 && (n2 > 0 || l6 > 0L && l4 > 0L && l2 > 0L && this.craft.getValue()) || size4 == 0 && n4 > 0) {
            boolean flag = false;

            for (int i = 36; i < mc.player.playerMenu.slots.size(); i++) {
               ItemStack stack = mc.player.playerMenu.getSlot(i).getItem();
               if (stack == null || stack.getItem() == Items.BOWL) {
                  flag = true;
                  break;
               }
            }

            if (flag && this.autoOpenTimer.reached(this.autoOpenDelay.getLastIntValue())) {
               ViaAugustus.sendOpenInventoryPacketIfLegacy();
               mc.openScreen(new SurvivalInventoryScreen(mc.player));
               this.autoOpenTimer.reset();
               this.autoOpenDelay.nextValue();
            }
         } else {
            this.autoOpenTimer.reset();
         }
      } else {
         this.autoOpenTimer.reset();
      }
   }

   @Override
   public boolean onPreInventoryClose() {
      if (!ContainerUtil.isInventoryOpen()) {
         this.awaitingAutoCloseStart = true;
         this.performedAction = false;
         this.lastClickedSlot = -1;
         this.inventoryOpenTimer.reset();
         this.resetMouseMoveBudgets();
         if (mc.previousScreen != null) {
            this.startDelay.nextValue();
         }

         return false;
      } else {
         if (!this.inventoryOpenTimer.reached(this.startDelay.getLastIntValue())) {
            this.lastInventoryActionTimer.reset();
            return true;
         }

         boolean flag = this.processRefill();
         if (flag) {
            this.lastInventoryActionTimer.reset();
         }

         return flag;
      }
   }

   @Override
   public void onPostInventoryClose(EventInventoryClose event) {
      if (!mc.isNotInGui() && this.autoClose.getValue() && this.performedAction && event.canCloseAfterDelay(this.autoCloseDelay.getLastIntValue())) {
         mc.player.closeMenu();
         this.awaitingAutoCloseStart = true;
      }
   }

   private boolean processRefill() {
      this.craftMouseMoveBudget = this.craftMouseMoveBudget + this.maxMouseMoveSpeedCraft.getValue();
      if (!this.processSoupCrafting()) {
         return true;
      }

      this.refillMouseMoveBudget = this.refillMouseMoveBudget + this.maxMouseMoveSpeedRefill.getValue();
      boolean flag = false;

      for (int i = 9; i < 36; i++) {
         ItemStack stack = mc.player.playerMenu.getSlot(i).getItem();
         if (stack == null || stack.getItem().equals(Items.BOWL) && stack.size < stack.getMaxSize()) {
            flag = true;
            break;
         }
      }

      if (flag) {
         for (int j = 36; j < mc.player.playerMenu.slots.size(); j++) {
            ItemStack stack2 = mc.player.playerMenu.getSlot(j).getItem();
            if (stack2 != null && stack2.getItem().equals(Items.BOWL)) {
               if (this.isRefillClickDelayed(j)) {
                  return true;
               }

               this.clickRefillSlot(j);
            }
         }
      }

      int n = 0;

      for (int k = 36; k < mc.player.playerMenu.slots.size(); k++) {
         if (mc.player.playerMenu.getSlot(k).getItem() == null) {
            n++;
         }
      }

      ArrayList list = new ArrayList();
      int n2 = n;

      for (RefillItemTypeOption refillItemTypeOption : RefillItemTypeOption.values()) {
         for (int n3 : (Iterable<Integer>)(Iterable)refillItemTypeOption.findMatchingSlots(9, 36)) {
            n2--;
            list.add(n3);
         }

         if (n2 != n) {
            break;
         }
      }

      List list2 = InventoryUtil.sortSlotsByMode(mc.player.playerMenu, list, this.sequence.getSelectedValue());

      for (int m = 0; m < list2.size() && n > 0; m++) {
         int n4 = (Integer)list2.get(m);
         if (this.isRefillClickDelayed(n4)) {
            return true;
         }

         this.clickRefillSlot(n4);
         n--;
      }

      if (this.autoClose.getValue() && !mc.isNotInGui() && this.performedAction) {
         if (this.awaitingAutoCloseStart) {
            this.autoCloseTimer.reset();
            this.awaitingAutoCloseStart = false;
            this.autoCloseDelay.nextValue();
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean processSoupCrafting() {
      if (!RefillItemTypeOption.SOUPS.isSelected()) {
         return true;
      }

      if (mc.screen instanceof SurvivalInventoryScreen && this.craft.getValue()) {
         int[] ints = this.countSoupIngredients(mc.player.playerMenu);
         if (ints[1] != 0 && ints[2] != 0 && ints[3] != 0) {
            int n = Math.min(ints[1], Math.min(ints[2], ints[3]));
            int n2 = ints[0];
            if (n <= 0) {
               return true;
            }

            int n3 = n > n2 ? 1 : 0;
            Item[] items = new Item[]{Items.BOWL, Item.byId(40), Item.byId(39)};
            boolean[] flags = new boolean[]{false, false, false};
            boolean flag = false;

            for (int i = 1; i < mc.player.playerMenu.slots.size(); i++) {
               if (i == 1) {
                  flags = new boolean[]{false, false, false};
                  n2 = this.countSoupIngredients(mc.player.playerMenu)[0];
               }

               ItemStack stack = mc.player.playerMenu.getSlot(i).getItem();
               if (stack != null) {
                  Item item = stack.getItem();
                  if (i < 5) {
                     for (int j = 0; j < items.length; j++) {
                        if (items[j].equals(item)) {
                           flags[j] = true;
                        }
                     }
                  }

                  if (n2 > 0 && ints[4] <= this.reCraftIfSoupsLowerThan.getValue()) {
                     if (mc.player.inventory.getCursorItem() != null) {
                        Item item2 = mc.player.inventory.getCursorItem().getItem();

                        for (int k = 0; k < 3; k++) {
                           if (item2.equals(items[k]) && !flags[k]) {
                              if (this.isCraftClickDelayed(k + 1)) {
                                 return false;
                              }

                              int n5 = k + 1;
                              this.clickContainerSlot(mc.player.playerMenu, n5, 0);
                              flag = true;
                              i = 0;
                           }
                        }
                     } else {
                        if (i > 8 && (item.equals(items[0]) && !flags[0] || item.equals(items[1]) && !flags[1] || item.equals(items[2]) && !flags[2])) {
                           if (this.isCraftClickDelayed(i)) {
                              return false;
                           }

                           this.clickContainerSlot(mc.player.playerMenu, i, n3);
                           flag = true;
                           i = 0;
                        }

                        if (flags[0] && flags[1] && flags[2]) {
                           if (this.isCraftClickDelayed(0)) {
                              return false;
                           }

                           this.simulateInventorySlotClick(0);
                           flag = true;
                           i = 0;
                        }
                     }
                  } else if (i > 5) {
                     for (int m = 0; m < items.length; m++) {
                        if (flags[m]) {
                           ItemStack stack2 = null;
                           int n7 = 0;

                           for (int idx = 0; idx < 5; idx++) {
                              ItemStack stack3 = mc.player.playerMenu.getSlot(idx).getItem();
                              if (stack3 != null && stack3.getItem().equals(items[m])) {
                                 stack2 = stack3;
                                 n7 = idx;
                                 break;
                              }
                           }

                           for (int index = 9; index < mc.player.playerMenu.slots.size(); index++) {
                              ItemStack stack4 = mc.player.playerMenu.getSlot(index).getItem();
                              if (stack2 != null && (stack4 == null || stack4.getItem().equals(stack2.getItem()) && stack4.size < stack2.getMaxSize())) {
                                 if (this.isCraftClickDelayed(n7)) {
                                    return false;
                                 }

                                 this.simulateInventorySlotClick(n7);
                                 flag = true;
                                 i = 0;
                                 break;
                              }
                           }
                        }
                     }
                  }
               }
            }

            return !flag;
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   private int[] countSoupIngredients(InventoryMenu container) {
      int[] ints = new int[5];

      for (int i = -1; i < container.slots.size(); i++) {
         ItemStack stack = i == -1 ? mc.player.inventory.getCursorItem() : container.getSlot(i).getItem();
         if (stack == null) {
            if (i > 8) {
               ints[0]++;
            }
         } else {
            Item item = stack.getItem();
            if (item.equals(Items.BOWL)) {
               ints[1] += stack.size;
            } else if (item.equals(Item.byId(40))) {
               ints[2] += stack.size;
            } else if (item.equals(Item.byId(39))) {
               ints[3] += stack.size;
            } else if (item.equals(Items.MUSHROOM_STEW) && i != 0) {
               ints[4]++;
            }
         }
      }

      return ints;
   }

   private boolean isCraftClickDelayed(int n) {
      if (this.craftInstant.getValue()) {
         return false;
      }

      int n2 = this.clickRateAccumulator.accumulate(this.craftCPS.getLastIntValue());
      InventoryMenu inventoryContainer = mc.player.playerMenu;
      n2 = this.filterClicksByMouseSpeed(this.craftMouseMoveBudget, inventoryContainer, n, n2);
      if (n2 > 0) {
         this.craftCPS.nextValue();
      }

      return n2 <= 0;
   }

   private boolean isRefillClickDelayed(int n) {
      if (this.refillInstant.getValue()) {
         return false;
      }

      int n2 = this.clickRateAccumulator.accumulate(this.refillCPS.getLastIntValue());
      InventoryMenu inventoryContainer = mc.player.playerMenu;
      n2 = this.filterClicksByMouseSpeed(this.refillMouseMoveBudget, inventoryContainer, n, n2);
      if (n2 > 0) {
         this.refillCPS.nextValue();
      }

      return n2 <= 0;
   }

   private int filterClicksByMouseSpeed(double d, InventoryMenu container, int n, int n2) {
      InventorySlot slot = container.getSlot(n);
      Window sr = new Window(mc);
      int n3 = (sr.getWidth() - 176) / 2;
      int n4 = (sr.getHeight() - this.getContainerGuiHeight(container)) / 2;
      double d2 = Math.abs(slot.x + 2 + n3 - InventoryUtil.getLastCursorPos().x);
      double d3 = Math.abs(slot.y + 2 + n4 - InventoryUtil.getLastCursorPos().y);
      return d > Math.sqrt(d2 * d2 + d3 * d3) ? n2 : 0;
   }

   private int getContainerGuiHeight(InventoryMenu container) {
      return 114 + (container.slots.size() - 36) / 9 * 18;
   }

   private void clickContainerSlot(InventoryMenu container, int n, int n2) {
      mc.interactionManager.clickSlot(container.networkId, n, n2, 0, mc.player);
      this.updateVirtualCursorToSlot(container, n);
      this.performedAction = true;
   }

   private void clickRefillSlot(int n) {
      this.performedAction = true;
      if (!this.rollFailClick() || this.refillInstant.getValue()) {
         if (!this.refillInstant.getValue() && this.rollMissClick() && this.lastClickedSlot > 0) {
            InventorySlot slot = mc.player.playerMenu.getSlot(this.lastClickedSlot);
            int xDisplayPosition = slot.x;
            int yDisplayPosition = slot.y;
            double maxvalue = Double.MAX_VALUE;
            int n2 = -1;

            for (int i = 9; i < mc.player.playerMenu.slots.size(); i++) {
               if (mc.player.playerMenu.getSlot(i).getItem() == null && i != this.lastClickedSlot && i != n2) {
                  InventorySlot slot2 = mc.player.playerMenu.getSlot(i);
                  int n3 = xDisplayPosition - slot2.x;
                  int n4 = yDisplayPosition - slot2.y;
                  double d = Math.sqrt(n3 * n3 + n4 * n4);
                  if (d < maxvalue) {
                     maxvalue = d;
                     n2 = i;
                  }
               }
            }

            if (maxvalue < 36.0) {
               this.simulateInventorySlotClick(n2);
               this.lastClickedSlot = n;
               return;
            }
         }

         for (int j = this.rollDoubleClick() ? 2 : 1; j > 0; j--) {
            this.simulateInventorySlotClick(n);
            this.lastClickedSlot = n;
         }
      }
   }

   private void simulateInventorySlotClick(int n) {
      this.updateVirtualCursorToSlot(mc.player.playerMenu, n);

      try {
         InventorySlot slot = mc.player.playerMenu.getSlot(n);
         SurvivalInventoryScreen currentScreen = (SurvivalInventoryScreen)mc.screen;
         currentScreen.forceShiftClick = true;
         currentScreen.mouseClicked(slot.x + 2 + currentScreen.x, slot.y + 2 + currentScreen.y, 0);
      } catch (IOException e) {
         e.printStackTrace();
      }

      this.performedAction = true;
   }

   private boolean rollFailClick() {
      boolean shouldTrigger = this.failClickAccumulator.shouldTrigger(this.failRate.getLastIntValue());
      if (shouldTrigger) {
         this.failRate.nextValue();
      }

      return shouldTrigger;
   }

   private boolean rollMissClick() {
      boolean shouldTrigger = this.missClickAccumulator.shouldTrigger(this.missClickRate.getLastIntValue());
      if (shouldTrigger) {
         this.missClickRate.nextValue();
      }

      return shouldTrigger;
   }

   private boolean rollDoubleClick() {
      boolean shouldTrigger = this.doubleClickAccumulator.shouldTrigger(this.doubleClickRate.getLastIntValue());
      if (shouldTrigger) {
         this.doubleClickRate.nextValue();
      }

      return shouldTrigger;
   }

   private void resetMouseMoveBudgets() {
      this.craftMouseMoveBudget = 0.0;
      this.refillMouseMoveBudget = 0.0;
   }

   private void updateVirtualCursorToSlot(InventoryMenu container, int n) {
      this.resetMouseMoveBudgets();
      Window sr = new Window(mc);
      int n2 = (sr.getWidth() - 176) / 2;
      int n3 = (sr.getHeight() - this.getContainerGuiHeight(container)) / 2;
      InventorySlot slot = container.getSlot(n);
      InventoryUtil.setLastCursorPos(slot.x + 2 + n2, slot.y + 2 + n3);
      InventoryUtil.setLastClickedSlot(n);
      this.lastInventoryActionTimer.reset();
   }

   public boolean shouldBlockInventoryActions() {
      return mc.player != null
         && mc.world != null
         && this.blockInvActions.getValue()
         && !this.lastInventoryActionTimer.reached(500L)
         && mc.screen instanceof SurvivalInventoryScreen;
   }

   private boolean isRefillCpsVisible() {
      return !this.refillInstant.getValue();
   }

   private boolean isRefillMouseSpeedVisible() {
      return !this.refillInstant.getValue();
   }

   private boolean isCraftMouseSpeedVisible() {
      return this.craft.getValue() && !this.craftInstant.getValue();
   }
}
