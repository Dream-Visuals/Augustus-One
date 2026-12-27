package net.augustus.modules.combat;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import net.augustus.events.EventClick;
import net.augustus.events.EventInventoryClose;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.DropItemListener;
import net.augustus.events.listeners.InventoryCloseListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.ActionRateAccumulator;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.math.RandomNumberGenerator;
import net.augustus.utils.player.ContainerSlotQuery;
import net.augustus.utils.player.ContainerUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_07273679;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_43232316;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_70193960;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_43232316.C_83211847;

public class AutoSoup extends Module implements ClickListener, InventoryCloseListener, SilentSlotListener, PacketListener, DropItemListener {
   private final RangeSetting health = new RangeSetting(this, "Health", 11.0, 14.0, 1.0, 20.0, 0);
   private final RandomizedRangeSettings tickDelayAfterClosingGui = new RandomizedRangeSettings(this, "TickDelayAfterClosingGui", 2.0, 3.0, 1.0, 20.0, 0)
      .withoutNotInARow();
   private final RangeSetting tickDelayBeforeSwitch = new RangeSetting(this, "TickDelayBeforeSwitch", 1.0, 2.0, 0.0, 7.0, 0);
   private final RangeSetting tickDelayBeforeClick = new RangeSetting(this, "TickDelayBeforeClick", 1.0, 2.0, 0.0, 7.0, 0);
   private final BooleanValue drop = new BooleanValue(this, "Drop", true);
   private final BooleanValue inventoryDrop;
   private final DoubleValue dropBowlsIfYouHaveMoreThan;
   private final RangeSetting tickDelayDrop;
   private final RangeSetting tickDelayAfter;
   private final BooleanValue silent;
   private final BooleanValue random;
   private final BooleanValue stopClickingAtSouping;
   private final SettingGroup deprecated;
   private final BooleanValue openInv;
   private final BooleanValue autoOpen;
   private final RandomizedRangeSettings autoOpenDelay;
   private final RandomizedRangeSettings startDelay;
   private final BooleanValue fill;
   private final RandomizedRangeSettings fillDelay;
   private final BooleanValue craft;
   private final DoubleValue reCraftIfSoupsLowerThan;
   private final BooleanValue craftInstant;
   private final RandomizedRangeSettings craftCPS;
   private final BooleanValue autoClose;
   private final RandomizedRangeSettings autoCloseDelay;
   private final ArrayList soupHotbarSlots;
   private boolean soupConsumed;
   private boolean bowlDropped;
   private boolean readyToSoup;
   private boolean healthChanged;
   private int targetSoupSlot;
   private int lastSoupSlot;
   private boolean soupingActive;
   private int soupCycleTicks;
   private int lastHealthChangeTick;
   private int delayBeforeSwitch;
   private int delayBeforeClick;
   private int delayBeforeDrop;
   private int delayAfterClick;
   private int healthThreshold;
   private float lastPlayerHealth;
   private boolean inventoryDirty;
   private boolean clickBlocked;
   private final ActionRateAccumulator actionRateAccumulator;
   private final TimeHelper fillActionTimer;
   private final TimeHelper inventoryStartTimer;
   public boolean performedInventoryAction;
   private final TimeHelper autoOpenTimer;
   private boolean pendingAutoCloseDelay;

   public AutoSoup() {
      super("AutoSoup", "AutoSuppe", new Color(19, 178, 110), Categorys.COMBAT);
      BooleanValue booleanValue = new BooleanValue(this, "InventoryDrop", false);
      BooleanValue drop2 = this.drop;
      BooleanValue booleanValue2 = drop2;
      this.inventoryDrop = (BooleanValue)booleanValue.withVisibility(() -> booleanValue2.getValue());
      DoubleValue dropBowlsIfYouHaveMoreThan2 = new DoubleValue(this, "DropBowlsIfYouHaveMoreThan", 0.0, 0.0, 64.0, 0);
      drop2 = this.drop;
      BooleanValue booleanValue3 = drop2;
      this.dropBowlsIfYouHaveMoreThan = dropBowlsIfYouHaveMoreThan2.visibleWhen(() -> booleanValue3.getValue());
      RangeSetting rangeSetting = new RangeSetting(this, "TickDelayDrop", 1.0, 2.0, 0.0, 7.0, 0);
      drop2 = this.drop;
      BooleanValue booleanValue4 = drop2;
      this.tickDelayDrop = rangeSetting.visibleWhen(() -> booleanValue4.getValue());
      this.tickDelayAfter = new RangeSetting(this, "TickDelayAfter", 1.0, 2.0, 0.0, 7.0, 0);
      this.silent = new BooleanValue(this, "Silent", true);
      this.random = new BooleanValue(this, "Random", true);
      this.stopClickingAtSouping = new BooleanValue(this, "StopClickingAtSouping", false);
      this.deprecated = new SettingGroup(this, "Deprecated");
      this.openInv = new BooleanValue(this, "OpenInv", true, this.deprecated);
      this.autoOpen = new BooleanValue(this, "AutoOpen", false, this.deprecated);
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(this, "AutoOpenDelay", 150.0, 250.0, 0.0, 1000.0, 0, this.deprecated)
         .withoutNotInARow();
      final BooleanValue autoOpen2 = this.autoOpen;
      this.autoOpenDelay = (RandomizedRangeSettings)randomizedRangeSettings.withVisibility(() -> autoOpen2.getValue());
      this.startDelay = new RandomizedRangeSettings(this, "StartDelay", 150.0, 200.0, 0.0, 1000.0, 0, this.deprecated).withoutNotInARow();
      this.fill = new BooleanValue(this, "Fill", true, this.deprecated);
      RandomizedRangeSettings randomizedRangeSettings2 = new RandomizedRangeSettings(this, "FillDelay", 50.0, 100.0, 0.0, 500.0, 0, this.deprecated)
         .withoutNotInARow();
      final BooleanValue fill2 = this.fill;
      this.fillDelay = (RandomizedRangeSettings)randomizedRangeSettings2.withVisibility(() -> fill2.getValue());
      this.craft = new BooleanValue(this, "Craft", true, this.deprecated);
      DoubleValue reCraftIfSoupsLowerThan2 = new DoubleValue(this, "ReCraftIfSoupsLowerThan", 4.0, 0.0, 20.0, 0, this.deprecated);
      drop2 = this.craft;
      BooleanValue booleanValue7 = drop2;
      this.reCraftIfSoupsLowerThan = reCraftIfSoupsLowerThan2.visibleWhen(() -> booleanValue7.getValue());
      BooleanValue booleanValue8 = new BooleanValue(this, "CraftInstant", false, this.deprecated);
      final BooleanValue craft2 = this.craft;
      this.craftInstant = (BooleanValue)booleanValue8.withVisibility(() -> craft2.getValue());
      this.craftCPS = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "CraftCPS", 13.0, 16.0, 0.0, 20.0, 0, this.deprecated)
         .withoutNotInARow()
         .withVisibility(() -> this.isCraftCpsVisible());
      BooleanValue booleanValue10 = new BooleanValue(this, "AutoClose", true, this.deprecated);
      final BooleanValue fill3 = this.fill;
      this.autoClose = (BooleanValue)booleanValue10.withVisibility(() -> fill3.getValue());
      this.autoCloseDelay = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "AutoCloseDelay", 150.0, 250.0, 0.0, 1000.0, 0, this.deprecated)
         .withoutNotInARow()
         .withVisibility(() -> this.isAutoCloseDelayVisible());
      this.soupHotbarSlots = new ArrayList();
      this.soupConsumed = false;
      this.bowlDropped = false;
      this.readyToSoup = true;
      this.healthChanged = true;
      this.soupingActive = false;
      this.soupCycleTicks = 0;
      this.lastHealthChangeTick = 0;
      this.delayBeforeSwitch = 1;
      this.delayBeforeClick = 1;
      this.delayBeforeDrop = 1;
      this.delayAfterClick = 1;
      this.healthThreshold = 13;
      this.lastPlayerHealth = 0.0F;
      this.inventoryDirty = false;
      this.clickBlocked = false;
      this.actionRateAccumulator = new ActionRateAccumulator(20, 0.0);
      this.fillActionTimer = new TimeHelper();
      this.inventoryStartTimer = new TimeHelper();
      this.performedInventoryAction = false;
      this.autoOpenTimer = new TimeHelper();
      this.pendingAutoCloseDelay = true;
   }

   @Override
   public void onEnable() {
      this.fillDelay.nextValue();
      this.targetSoupSlot = -1;
      this.resetSoupCycle();
      this.readyToSoup = true;
      this.inventoryDirty = false;
      this.performedInventoryAction = false;
      this.tickDelayAfterClosingGui.nextValue();
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7, 20);
      this.toggleEventSubscription(52, 3);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(9);
   }

   @Override
   public void onPostSilentSlot() {
      if (!mc.f_17639899.m_87073809()) {
         if (this.inventoryDirty && mc.f_28396371 != null && mc.isNotInGui() && mc.f_28396371.f_41909716 > 50 && mc.f_28396371.getCurrentHealth() > 0.0F) {
         }

         if (this.autoOpen.getValue() && mc.isNotInGui()) {
            boolean flag = false;

            for (int i = 36; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
               C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
               if (stack != null && stack.m_23235460().equals(C_97448347.f_92001576)) {
                  flag = true;
                  break;
               }
            }

            int n = 0;
            int n2 = 0;
            int n3 = 0;
            int n4 = 0;

            for (int j = 0; j < mc.f_28396371.f_67740326.f_84566804.size(); j++) {
               C_88708284 stack2 = mc.f_28396371.f_67740326.m_89372629(j).m_96527510();
               if (stack2 != null) {
                  C_98888256 item = stack2.m_23235460();
                  if (item.equals(C_97448347.f_08672642)) {
                     n += stack2.f_60602012;
                  } else if (item.equals(C_98888256.m_06629599(40))) {
                     n2 += stack2.f_60602012;
                  } else if (item.equals(C_98888256.m_06629599(39))) {
                     n3 += stack2.f_60602012;
                  } else if (item.equals(C_97448347.f_92001576)) {
                     n4++;
                  }
               }
            }

            if (!flag && (n4 > 0 || n3 > 0 && n2 > 0 && n > 0)) {
               if (this.autoOpenTimer.reached((long)this.autoOpenDelay.getLastIntValue())) {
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

         this.targetSoupSlot = this.selectSoupHotbarSlot();
         if (this.targetSoupSlot > -1 && this.targetSoupSlot < 9) {
            SilentSlotManager.requestSlot(this, 5, this.targetSoupSlot, this.silent.getValue());
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_04694721) {
         this.inventoryDirty = true;
         this.resetSoupCycle();
      }

      if (packet instanceof C_70193960) {
         this.inventoryDirty = true;
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (!mc.f_17639899.m_87073809()) {
         this.clickBlocked = event.isIgnoreVanillaClicks()
            || event.isBlockAllClicks()
            || !SilentSlotManager.isOwnedBy(this) && SilentSlotManager.getActiveModule();
         if (SilentSlotManager.isOwnedBy(this) && this.stopClickingAtSouping.getValue()) {
            event.setBlockAllClicks(true);
         }

         if (mc.isNotInGui() && !this.clickBlocked) {
            boolean flag2 = false;
            if (this.targetSoupSlot > -1) {
               if (this.soupCycleTicks > this.delayBeforeClick && !mc.f_28396371.m_14571956() && !this.soupConsumed) {
                  if (this.stopClickingAtSouping.getValue()) {
                     event.clearLeftClicks();
                     event.setLeftMouseDown(false);
                     event.setBlockAllClicks(false);
                     event.setIgnoreVanillaClicks(true);
                  }

                  event.addRightClicks(1);
                  event.setRightClickAction(() -> this.consumeSoupAndDropBowl());
                  flag2 = true;
                  this.soupConsumed = true;
               }

               if (!flag2) {
                  int n = this.shouldDropBowl() ? this.delayBeforeDrop : 0;
                  if (n == 0 && this.soupCycleTicks > this.delayBeforeClick + n && this.shouldDropBowl() && this.soupConsumed && !this.bowlDropped) {
                     if (this.inventoryDrop.getValue()) {
                        mc.f_17639899.m_01117962(mc.f_28396371.f_67740326.f_66294390, this.targetSoupSlot + 36, 1, 4, mc.f_28396371);
                     } else {
                        mc.f_28396371.m_15592321(true);
                     }

                     this.bowlDropped = true;
                  }

                  if (this.soupCycleTicks > this.delayBeforeClick + n + this.delayAfterClick && this.soupConsumed) {
                     if (!this.bowlDropped) {
                        if (!this.shouldDropBowl()) {
                           this.resetSoupCycle();
                        }
                     } else {
                        this.resetSoupCycle();
                     }
                  }

                  this.soupCycleTicks++;
               }
            }

            if (!flag2) {
               this.soupCycleTicks++;
            }
         }
      }
   }

   @Override
   public void onDropItem() {
      if (!mc.f_17639899.m_87073809() && mc.isNotInGui() && this.targetSoupSlot > -1 && !this.clickBlocked) {
         int n = this.shouldDropBowl() ? this.delayBeforeDrop : 0;
         if (n > 0 && this.soupCycleTicks > this.delayBeforeClick + n && this.shouldDropBowl() && this.soupConsumed && !this.bowlDropped) {
            if (this.inventoryDrop.getValue()) {
               mc.f_17639899.m_01117962(mc.f_28396371.f_67740326.f_66294390, this.targetSoupSlot + 36, 1, 4, mc.f_28396371);
            } else {
               mc.f_28396371.m_15592321(true);
            }

            this.bowlDropped = true;
         }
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

   private void clickInventorySlot(C_46053237 container, int n, int n2) {
      mc.f_17639899.m_01117962(container.f_66294390, n, n2, 0, mc.f_28396371);
      this.fillActionTimer.reset();
      this.performedInventoryAction = true;
   }

   private boolean craftSoupsInInventory() {
      if (mc.f_70816363 instanceof C_85589673 && this.craft.getValue()) {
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
                                 if (this.isCraftRateLimited()) {
                                    return false;
                                 }

                                 int n4 = k + 1;
                                 this.clickInventorySlot(mc.f_28396371.f_67740326, n4, 0);
                                 flag = true;
                                 i = 0;
                              }
                           }
                        } else {
                           if (i > 8 && (item.equals(items[0]) && !flags[0] || item.equals(items[1]) && !flags[1] || item.equals(items[2]) && !flags[2])) {
                              if (this.isCraftRateLimited()) {
                                 return false;
                              }

                              this.clickInventorySlot(mc.f_28396371.f_67740326, i, n3);
                              flag = true;
                              i = 0;
                           }

                           if (flags[0] && flags[1] && flags[2]) {
                              if (this.isCraftRateLimited()) {
                                 return false;
                              }

                              this.shiftClickSlot(0);
                              flag = true;
                              i = 0;
                           }
                        }
                     } else if (i > 5) {
                        for (int m = 0; m < items.length; m++) {
                           if (flags[m]) {
                              if (this.isCraftRateLimited()) {
                                 return false;
                              }

                              C_88708284 stack2 = null;
                              int n6 = 0;

                              for (int idx = 0; idx < 5; idx++) {
                                 C_88708284 stack3 = mc.f_28396371.f_67740326.m_89372629(idx).m_96527510();
                                 if (stack3 != null && stack3.m_23235460().equals(items[m])) {
                                    stack2 = stack3;
                                    n6 = idx;
                                    break;
                                 }
                              }

                              for (int index = 9; index < mc.f_28396371.f_67740326.f_84566804.size(); index++) {
                                 C_88708284 stack4 = mc.f_28396371.f_67740326.m_89372629(index).m_96527510();
                                 if (stack2 != null
                                    && (stack4 == null || stack4.m_23235460().equals(stack2.m_23235460()) && stack4.f_60602012 < stack2.m_02549920())) {
                                    this.shiftClickSlot(n6);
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

   private boolean isCraftRateLimited() {
      if (this.craftInstant.getValue()) {
         return false;
      } else {
         boolean shouldTrigger = this.actionRateAccumulator.shouldTrigger(this.craftCPS.getLastIntValue());
         if (shouldTrigger) {
            this.craftCPS.nextValue();
         }

         return !shouldTrigger;
      }
   }

   private boolean refillHotbarSoups() {
      if (!this.fill.getValue()) {
         return true;
      } else if (!this.fillActionTimer.reached((long)this.fillDelay.getLastIntValue())) {
         return false;
      } else {
         boolean flag = false;

         for (int i = 9; i < 36; i++) {
            C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
            if (stack == null) {
               flag = true;
               break;
            }

            if (stack.m_23235460().equals(C_97448347.f_08672642) && stack.f_60602012 < stack.m_02549920()) {
               flag = true;
               break;
            }
         }

         if (flag) {
            for (int j = 36; j < mc.f_28396371.f_67740326.f_84566804.size(); j++) {
               C_88708284 stack2 = mc.f_28396371.f_67740326.m_89372629(j).m_96527510();
               if (stack2 != null && stack2.m_23235460().equals(C_97448347.f_08672642)) {
                  this.shiftClickSlot(j);
                  if (this.fillDelay.getMinValue() != 0.0) {
                     return false;
                  }

                  if (this.fillDelay.getMaxValue() != 0.0) {
                     return false;
                  }
                  break;
               }
            }
         }

         int n = 0;

         for (int k = 36; k < mc.f_28396371.f_67740326.f_84566804.size(); k++) {
            if (mc.f_28396371.f_67740326.m_89372629(k).m_96527510() == null) {
               n++;
            }
         }

         for (int m = 0; m < 36 && n > 0; m++) {
            C_88708284 stack4 = mc.f_28396371.f_67740326.m_89372629(m).m_96527510();
            if (stack4 != null && stack4.m_23235460().equals(C_97448347.f_92001576)) {
               this.shiftClickSlot(m);
               n--;
               if (this.fillDelay.getMinValue() != 0.0) {
                  return false;
               }

               if (this.fillDelay.getMaxValue() != 0.0) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   @Override
   public boolean onPreInventoryClose() {
      if (mc.f_17639899.m_87073809()) {
         return false;
      } else {
         if (mc.isNotInGui()) {
            this.inventoryStartTimer.reset();
            this.performedInventoryAction = false;
            this.pendingAutoCloseDelay = true;
         }

         if (mc.f_70816363 != null && mc.previousScreen == null) {
            this.tickDelayAfterClosingGui.nextValue();
         }

         if (!ContainerUtil.isInventoryOpen() && this.openInv.getValue()) {
            return false;
         } else {
            if ((mc.f_70816363 instanceof C_85589673 || !this.openInv.getValue() && mc.isNotInGui() && this.fill.getValue())
               && (this.fill.getValue() || this.craft.getValue())) {
               if (!this.inventoryStartTimer.reached((long)this.startDelay.getLastIntValue())) {
                  return true;
               }

               this.startDelay.nextValue();
               if (!this.craftSoupsInInventory()) {
                  return true;
               }

               if (!this.refillHotbarSoups()) {
                  return true;
               }

               if (this.fill.getValue() && this.autoClose.getValue() && mc.f_70816363 != null && this.performedInventoryAction && this.pendingAutoCloseDelay) {
                  this.pendingAutoCloseDelay = false;
                  this.autoCloseDelay.nextValue();
               }
            }

            return false;
         }
      }
   }

   @Override
   public void onPostInventoryClose(EventInventoryClose event) {
      if (!mc.isNotInGui()
         && this.autoClose.getValue()
         && this.performedInventoryAction
         && this.fill.getValue()
         && event.canCloseAfterDelay(this.autoCloseDelay.getLastIntValue())) {
         mc.f_28396371.m_13107648();
      }
   }

   private boolean canStartSoupSwitch() {
      return mc.f_28396371.f_41909716 - this.lastHealthChangeTick >= this.delayBeforeSwitch && this.healthChanged;
   }

   private int selectSoupHotbarSlot() {
      if (mc.f_28396371.getCurrentHealth() != this.lastPlayerHealth) {
         this.healthChanged = true;
         this.lastHealthChangeTick = mc.f_28396371.f_41909716;
      }

      this.lastPlayerHealth = mc.f_28396371.getCurrentHealth();
      if (mc.f_70816363 != null || this.soupHotbarSlots.isEmpty() && this.inventoryDirty) {
         this.inventoryDirty = false;
         this.resetSoupCycle();
         this.targetSoupSlot = -1;
      }

      if (mc.isNotInGui()
         && mc.getTicksWithoutScreen() >= this.tickDelayAfterClosingGui.getLastIntValue()
         && mc.f_28396371.getCurrentHealth() < this.healthThreshold
         && this.readyToSoup
         && !this.soupConsumed
         && this.canStartSoupSwitch()) {
         this.healthChanged = false;
         this.soupHotbarSlots.clear();

         for (int i = 36; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
            C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
            if (stack != null && stack.m_23235460().equals(C_97448347.f_92001576)) {
               this.soupHotbarSlots.add(i - 36);
            }
         }

         if (this.random.getValue()) {
            Collections.shuffle(this.soupHotbarSlots);
         }

         this.soupCycleTicks = 0;
         if (!this.soupHotbarSlots.isEmpty()) {
            this.readyToSoup = false;
         }
      }

      return this.soupHotbarSlots.isEmpty() ? -1 : (Integer)this.soupHotbarSlots.get(0);
   }

   private void resetSoupCycle() {
      RandomNumberGenerator instance = DefaultRandomGenerator.instance;
      double minValue = this.health.getMinValue();
      double maxValue = this.health.getMaxValue();
      this.healthThreshold = instance.nextInt(minValue, maxValue);
      RandomNumberGenerator instance2 = DefaultRandomGenerator.instance;
      minValue = this.tickDelayBeforeClick.getMinValue();
      maxValue = this.tickDelayBeforeClick.getMaxValue();
      this.delayBeforeClick = instance2.nextInt(minValue, maxValue);
      RandomNumberGenerator instance3 = DefaultRandomGenerator.instance;
      minValue = this.tickDelayAfter.getMinValue();
      maxValue = this.tickDelayAfter.getMaxValue();
      this.delayAfterClick = instance3.nextInt(minValue, maxValue);
      RandomNumberGenerator instance4 = DefaultRandomGenerator.instance;
      minValue = this.tickDelayDrop.getMinValue();
      maxValue = this.tickDelayDrop.getMaxValue();
      this.delayBeforeDrop = instance4.nextInt(minValue, maxValue);
      RandomNumberGenerator instance5 = DefaultRandomGenerator.instance;
      minValue = this.tickDelayBeforeSwitch.getMinValue();
      maxValue = this.tickDelayBeforeSwitch.getMaxValue();
      this.delayBeforeSwitch = instance5.nextInt(minValue, maxValue);
      this.soupConsumed = false;
      this.bowlDropped = false;
      this.soupHotbarSlots.clear();
      this.readyToSoup = true;
      this.healthChanged = true;
      this.targetSoupSlot = -1;
   }

   private void closeSilentInventory() {
      if (mc.f_28396371.getSpoofedScreen() != null && !this.openInv.getValue() && mc.f_70816363 == null && mc.previousScreen == null) {
         mc.f_28396371.f_92520382.m_43500316(new C_07273679(mc.f_28396371.f_67740326.f_66294390));
         mc.f_28396371.setSpoofedScreen(null);
      }
   }

   private void openSilentInventory() {
      if (!this.openInv.getValue() && mc.f_28396371.getSpoofedScreen() == null && mc.f_70816363 == null && mc.previousScreen == null) {
         mc.f_28396371.f_92520382.m_43500316(new C_43232316(C_83211847.f_80764515));
         mc.f_28396371.setSpoofedScreen(new C_85589673(mc.f_28396371));
      }
   }

   private void shiftClickSlot(int n) {
      this.openSilentInventory();
      if (mc.f_70816363 instanceof C_85589673) {
         try {
            C_12356698 slot = mc.f_28396371.f_67740326.m_89372629(n);
            C_85589673 currentScreen = (C_85589673)mc.f_70816363;
            currentScreen.forceShiftClick = true;
            currentScreen.m_23755539(slot.f_95205544 + 2 + currentScreen.f_86721753, slot.f_40293340 + 2 + currentScreen.f_86953664, 0);
         } catch (Exception e) {
            e.printStackTrace();
         }
      } else {
         mc.f_17639899.m_01117962(mc.f_28396371.f_67740326.f_66294390, n, 0, 1, mc.f_28396371);
      }

      this.performedInventoryAction = true;
      this.fillActionTimer.reset();
      this.fillDelay.nextValue();
      this.closeSilentInventory();
   }

   private void swapSlotToHotbar(int n, int n2) {
      this.openSilentInventory();
      this.fillActionTimer.reset();
      this.fillDelay.nextValue();
      mc.f_17639899.m_01117962(mc.f_28396371.f_67740326.f_66294390, n, n2 - 36, 2, mc.f_28396371);
      this.closeSilentInventory();
      this.performedInventoryAction = true;
   }

   private boolean shouldDropBowl() {
      return this.drop.getValue()
         && ContainerSlotQuery.of(mc.f_28396371.f_67740326).filterItemExact(C_97448347.f_08672642).count()
            >= Math.max(0.0, this.dropBowlsIfYouHaveMoreThan.getValue());
   }

   private void consumeSoupAndDropBowl() {
      mc.m_61857590();
      int n = this.shouldDropBowl() ? this.delayBeforeDrop : 0;
      if (n == 0 && this.soupCycleTicks > this.delayBeforeClick + n && this.shouldDropBowl() && this.soupConsumed && !this.bowlDropped) {
         if (this.inventoryDrop.getValue()) {
            mc.f_17639899.m_01117962(mc.f_28396371.f_67740326.f_66294390, this.targetSoupSlot + 36, 1, 4, mc.f_28396371);
         } else {
            mc.f_28396371.m_15592321(true);
         }

         this.bowlDropped = true;
      }

      if (this.soupCycleTicks > this.delayBeforeClick + n + this.delayAfterClick && this.soupConsumed) {
         if (!this.bowlDropped) {
            if (!this.shouldDropBowl()) {
               this.resetSoupCycle();
            }
         } else {
            this.resetSoupCycle();
         }
      }

      this.soupCycleTicks++;
   }

   private boolean isAutoCloseDelayVisible() {
      return this.autoClose.getValue() && this.fill.getValue();
   }

   private boolean isCraftCpsVisible() {
      return this.craft.getValue() && !this.craftInstant.getValue();
   }
}
