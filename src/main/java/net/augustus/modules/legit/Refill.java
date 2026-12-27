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
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;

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
      final BooleanValue craft2 = this.craft;
      this.reCraftIfSoupsLowerThan = reCraftIfSoupsLowerThan2.visibleWhen(() -> craft2.getValue());
      BooleanValue booleanValue4 = new BooleanValue(this, "CraftInstant", false, this.craftGroup);
      final BooleanValue craft3 = this.craft;
      this.craftInstant = (BooleanValue)booleanValue4.withVisibility(() -> craft3.getValue());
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
      if (this.autoOpen.getValue() && mc.f_70816363 == null && !mc.f_17639899.m_87073809()) {
         RefillItemTypeOption soups = RefillItemTypeOption.SOUPS;
         int size2 = soups.findMatchingSlots(36, mc.f_28396371.f_67740326.f_84566804.size()).size();
         soups = RefillItemTypeOption.HEAL_POTS;
         int size4 = soups.findMatchingSlots(36, mc.f_28396371.f_67740326.f_84566804.size()).size();
         int n;
         if (RefillItemTypeOption.SOUPS.isSelected()) {
            n = RefillItemTypeOption.SOUPS.findMatchingSlots(9, 36).size();
         } else {
            n = 0;
         }

         int n3;
         if (RefillItemTypeOption.HEAL_POTS.isSelected()) {
            n3 = RefillItemTypeOption.HEAL_POTS.findMatchingSlots(9, 36).size();
         } else {
            n3 = 0;
         }

         long l;
         if (RefillItemTypeOption.SOUPS.isSelected()) {
            l = ContainerSlotQuery.of(mc.f_28396371.f_67740326).filterItemExact(C_97448347.f_08672642).count();
         } else {
            l = 0L;
         }

         long l3;
         if (RefillItemTypeOption.SOUPS.isSelected()) {
            l3 = ContainerSlotQuery.of(mc.f_28396371.f_67740326).filterItemExact(C_98888256.m_06629599(40)).count();
         } else {
            l3 = 0L;
         }

         long l5;
         if (RefillItemTypeOption.SOUPS.isSelected()) {
            l5 = ContainerSlotQuery.of(mc.f_28396371.f_67740326).filterItemExact(C_98888256.m_06629599(39)).count();
         } else {
            l5 = 0L;
         }

         if (size2 == 0 && (n > 0 || l5 > 0L && l3 > 0L && l > 0L && this.craft.getValue()) || size4 == 0 && n3 > 0) {
            boolean flag = false;

            for (int i = 36; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
               C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
               if (stack == null || stack.m_23235460() == C_97448347.f_08672642) {
                  flag = true;
                  break;
               }
            }

            if (flag && this.autoOpenTimer.reached((long)this.autoOpenDelay.getLastIntValue())) {
               ViaAugustus.sendOpenInventoryPacketIfLegacy();
               mc.m_52715402(new C_85589673(mc.f_28396371));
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
      } else if (!this.inventoryOpenTimer.reached((long)this.startDelay.getLastIntValue())) {
         this.lastInventoryActionTimer.reset();
         return true;
      } else {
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
         mc.f_28396371.m_13107648();
         this.awaitingAutoCloseStart = true;
      }
   }

   private boolean processRefill() {
      this.craftMouseMoveBudget = this.craftMouseMoveBudget + this.maxMouseMoveSpeedCraft.getValue();
      if (!this.processSoupCrafting()) {
         return true;
      } else {
         this.refillMouseMoveBudget = this.refillMouseMoveBudget + this.maxMouseMoveSpeedRefill.getValue();
         boolean flag = false;

         for (int i = 9; i < 36; i++) {
            C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
            if (stack == null || stack.m_23235460().equals(C_97448347.f_08672642) && stack.f_60602012 < stack.m_02549920()) {
               flag = true;
               break;
            }
         }

         if (flag) {
            for (int j = 36; j < mc.f_28396371.f_67740326.f_84566804.size(); j++) {
               C_88708284 stack2 = mc.f_28396371.f_67740326.m_89372629(j).m_96527510();
               if (stack2 != null && stack2.m_23235460().equals(C_97448347.f_08672642)) {
                  if (this.isRefillClickDelayed(j)) {
                     return true;
                  }

                  this.clickRefillSlot(j);
               }
            }
         }

         int n = 0;

         for (int k = 36; k < mc.f_28396371.f_67740326.f_84566804.size(); k++) {
            if (mc.f_28396371.f_67740326.m_89372629(k).m_96527510() == null) {
               n++;
            }
         }

         ArrayList list = new ArrayList();
         int n2 = n;

         for (RefillItemTypeOption refillItemTypeOption : RefillItemTypeOption.values()) {
            for (int n3 : refillItemTypeOption.findMatchingSlots(9, 36)) {
               n2--;
               list.add(n3);
            }

            if (n2 != n) {
               break;
            }
         }

         List list2 = InventoryUtil.sortSlotsByMode(mc.f_28396371.f_67740326, list, this.sequence.getSelectedValue());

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
   }

   private boolean processSoupCrafting() {
      if (!RefillItemTypeOption.SOUPS.isSelected()) {
         return true;
      } else if (mc.f_70816363 instanceof C_85589673 && this.craft.getValue()) {
         int[] ints = this.countSoupIngredients(mc.f_28396371.f_67740326);
         if (ints[1] != 0 && ints[2] != 0 && ints[3] != 0) {
            int n = Math.min(ints[1], Math.min(ints[2], ints[3]));
            int n2 = ints[0];
            if (n <= 0) {
               return true;
            } else {
               int n3 = n > n2 ? 1 : 0;
               C_98888256[] items = new C_98888256[]{C_97448347.f_08672642, C_98888256.m_06629599(40), C_98888256.m_06629599(39)};
               boolean[] flags = new boolean[]{false, false, false};
               boolean flag = false;

               for (int i = 1; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
                  if (i == 1) {
                     flags = new boolean[]{false, false, false};
                     n2 = this.countSoupIngredients(mc.f_28396371.f_67740326)[0];
                  }

                  C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
                  if (stack != null) {
                     C_98888256 item = stack.m_23235460();
                     if (i < 5) {
                        for (int j = 0; j < items.length; j++) {
                           if (items[j].equals(item)) {
                              flags[j] = true;
                           }
                        }
                     }

                     if (n2 > 0 && ints[4] <= this.reCraftIfSoupsLowerThan.getValue()) {
                        if (mc.f_28396371.f_29439708.m_54140007() != null) {
                           C_98888256 item2 = mc.f_28396371.f_29439708.m_54140007().m_23235460();

                           for (int k = 0; k < 3; k++) {
                              if (item2.equals(items[k]) && !flags[k]) {
                                 if (this.isCraftClickDelayed(k + 1)) {
                                    return false;
                                 }

                                 int n5 = k + 1;
                                 this.clickContainerSlot(mc.f_28396371.f_67740326, n5, 0);
                                 flag = true;
                                 i = 0;
                              }
                           }
                        } else {
                           if (i > 8 && (item.equals(items[0]) && !flags[0] || item.equals(items[1]) && !flags[1] || item.equals(items[2]) && !flags[2])) {
                              if (this.isCraftClickDelayed(i)) {
                                 return false;
                              }

                              this.clickContainerSlot(mc.f_28396371.f_67740326, i, n3);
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
                              C_88708284 stack2 = null;
                              int n7 = 0;

                              for (int idx = 0; idx < 5; idx++) {
                                 C_88708284 stack3 = mc.f_28396371.f_67740326.m_89372629(idx).m_96527510();
                                 if (stack3 != null && stack3.m_23235460().equals(items[m])) {
                                    stack2 = stack3;
                                    n7 = idx;
                                    break;
                                 }
                              }

                              for (int index = 9; index < mc.f_28396371.f_67740326.f_84566804.size(); index++) {
                                 C_88708284 stack4 = mc.f_28396371.f_67740326.m_89372629(index).m_96527510();
                                 if (stack2 != null
                                    && (stack4 == null || stack4.m_23235460().equals(stack2.m_23235460()) && stack4.f_60602012 < stack2.m_02549920())) {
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
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   private int[] countSoupIngredients(C_46053237 container) {
      int[] ints = new int[5];

      for (int i = -1; i < container.f_84566804.size(); i++) {
         C_88708284 stack = i == -1 ? mc.f_28396371.f_29439708.m_54140007() : container.m_89372629(i).m_96527510();
         if (stack == null) {
            if (i > 8) {
               ints[0]++;
            }
         } else {
            C_98888256 item = stack.m_23235460();
            if (item.equals(C_97448347.f_08672642)) {
               ints[1] += stack.f_60602012;
            } else if (item.equals(C_98888256.m_06629599(40))) {
               ints[2] += stack.f_60602012;
            } else if (item.equals(C_98888256.m_06629599(39))) {
               ints[3] += stack.f_60602012;
            } else if (item.equals(C_97448347.f_92001576) && i != 0) {
               ints[4]++;
            }
         }
      }

      return ints;
   }

   private boolean isCraftClickDelayed(int n) {
      if (this.craftInstant.getValue()) {
         return false;
      } else {
         int n2 = this.clickRateAccumulator.accumulate(this.craftCPS.getLastIntValue());
         C_46053237 inventoryContainer = mc.f_28396371.f_67740326;
         n2 = this.filterClicksByMouseSpeed(this.craftMouseMoveBudget, inventoryContainer, n, n2);
         if (n2 > 0) {
            this.craftCPS.nextValue();
         }

         return n2 <= 0;
      }
   }

   private boolean isRefillClickDelayed(int n) {
      if (this.refillInstant.getValue()) {
         return false;
      } else {
         int n2 = this.clickRateAccumulator.accumulate(this.refillCPS.getLastIntValue());
         C_46053237 inventoryContainer = mc.f_28396371.f_67740326;
         n2 = this.filterClicksByMouseSpeed(this.refillMouseMoveBudget, inventoryContainer, n, n2);
         if (n2 > 0) {
            this.refillCPS.nextValue();
         }

         return n2 <= 0;
      }
   }

   private int filterClicksByMouseSpeed(double d, C_46053237 container, int n, int n2) {
      C_12356698 slot = container.m_89372629(n);
      C_43718703 sr = new C_43718703(mc);
      int n3 = (sr.m_39119333() - 176) / 2;
      int n4 = (sr.m_16103615() - this.getContainerGuiHeight(container)) / 2;
      double d2 = Math.abs(slot.f_95205544 + 2 + n3 - InventoryUtil.getLastCursorPos().x);
      double d3 = Math.abs(slot.f_40293340 + 2 + n4 - InventoryUtil.getLastCursorPos().y);
      return d > Math.sqrt(d2 * d2 + d3 * d3) ? n2 : 0;
   }

   private int getContainerGuiHeight(C_46053237 container) {
      return 114 + (container.f_84566804.size() - 36) / 9 * 18;
   }

   private void clickContainerSlot(C_46053237 container, int n, int n2) {
      mc.f_17639899.m_01117962(container.f_66294390, n, n2, 0, mc.f_28396371);
      this.updateVirtualCursorToSlot(container, n);
      this.performedAction = true;
   }

   private void clickRefillSlot(int n) {
      this.performedAction = true;
      if (!this.rollFailClick() || this.refillInstant.getValue()) {
         if (!this.refillInstant.getValue() && this.rollMissClick() && this.lastClickedSlot > 0) {
            C_12356698 slot = mc.f_28396371.f_67740326.m_89372629(this.lastClickedSlot);
            int xDisplayPosition = slot.f_95205544;
            int yDisplayPosition = slot.f_40293340;
            double maxvalue = Double.MAX_VALUE;
            int n2 = -1;

            for (int i = 9; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
               if (mc.f_28396371.f_67740326.m_89372629(i).m_96527510() == null && i != this.lastClickedSlot && i != n2) {
                  C_12356698 slot2 = mc.f_28396371.f_67740326.m_89372629(i);
                  int n3 = xDisplayPosition - slot2.f_95205544;
                  int n4 = yDisplayPosition - slot2.f_40293340;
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
      this.updateVirtualCursorToSlot(mc.f_28396371.f_67740326, n);

      try {
         C_12356698 slot = mc.f_28396371.f_67740326.m_89372629(n);
         C_85589673 currentScreen = (C_85589673)mc.f_70816363;
         currentScreen.forceShiftClick = true;
         currentScreen.m_23755539(slot.f_95205544 + 2 + currentScreen.f_86721753, slot.f_40293340 + 2 + currentScreen.f_86953664, 0);
      } catch (Exception e) {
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

   private void updateVirtualCursorToSlot(C_46053237 container, int n) {
      this.resetMouseMoveBudgets();
      C_43718703 sr = new C_43718703(mc);
      int n2 = (sr.m_39119333() - 176) / 2;
      int n3 = (sr.m_16103615() - this.getContainerGuiHeight(container)) / 2;
      C_12356698 slot = container.m_89372629(n);
      InventoryUtil.setLastCursorPos(slot.f_95205544 + 2 + n2, slot.f_40293340 + 2 + n3);
      InventoryUtil.setLastClickedSlot(n);
      this.lastInventoryActionTimer.reset();
   }

   public boolean shouldBlockInventoryActions() {
      return mc.f_28396371 != null
         && mc.f_26407825 != null
         && this.blockInvActions.getValue()
         && !this.lastInventoryActionTimer.reached(500L)
         && mc.f_70816363 instanceof C_85589673;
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
