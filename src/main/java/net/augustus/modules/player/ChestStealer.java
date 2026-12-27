package net.augustus.modules.player;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.ItemFilterSetting;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringListSetting;
import net.augustus.settings.StringValue;
import net.augustus.settings.options.InvManagerActionOption;
import net.augustus.utils.ActionRateAccumulator;
import net.augustus.utils.TickCounter;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.TuplePair;
import net.augustus.utils.player.ContainerSlotQuery;
import net.augustus.utils.player.ContainerUtil;
import net.augustus.utils.player.InventoryUtil;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_50456764;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_75759956;
import net.minecraft.unmapped.C_76154632;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_85721786;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_90405103;
import net.minecraft.unmapped.C_92086655;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_98888256;

public class ChestStealer extends Module implements TickListener, RenderListener {
   private final StringValue mode = new StringValue(this, "Mode", "Default", new String[]{"Default", "Experimental"});
   private final RandomizedRangeSettings startDelay = new RandomizedRangeSettings(this, "StartDelay", 125.0, 175.0, 0.0, 1000.0, 0).withoutNotInARow();
   private final BooleanValue instant = new BooleanValue(this, "Instant", false);
   private final DoubleValue maxMouseMoveSpeed = new DoubleValue(this, "MaxMouseMoveSpeed", 19.0, 0.0, 200.0, 0)
      .visibleWhen(() -> this.isMaxMouseMoveSpeedVisible());
   private final RandomizedRangeSettings mouseMoveRandom;
   private final RandomizedRangeSettings cps;
   private final RandomizedRangeSettings cpsRecalculate;
   private final RandomizedRangeSettings doubleClickRate;
   private final RandomizedRangeSettings failRate;
   private final RandomizedRangeSettings missClickRate;
   private final RandomizedRangeSettings cpsNew;
   private final RandomizedRangeSettings cpsRecalculateNew;
   private final RandomizedRangeSettings doubleClickRateNew;
   private final RandomizedRangeSettings sideStopTicks;
   private final RandomizedRangeSettings emptySlotFailRate;
   private final BooleanValue removeEmptyRows;
   private final BooleanValue clickWindow;
   private final BooleanValue stealZeroStackSizeItems;
   private final BooleanValue intelligent;
   private final BooleanValue ignoreBadPotions;
   private final SettingGroup itemBlackList;
   private final BooleanValue autoSort;
   private final BooleanValue autoClose;
   private final BooleanValue autoCloseIfInvFull;
   private final RandomizedRangeSettings closeDelay;
   private final RandomizedRangeSettings chestOpenTime;
   public final BooleanValue visualize;
   public final StringValue whereToSteal;
   private final BooleanValue ignoreEnderChests;
   private final StringValue sequence;
   private final StringValue clickMode;
   private final BooleanValue toggleStorageESP;
   private final BooleanValue toggleChestAura;
   public final StringListSetting chestStorage;
   public final BooleanValue silent;
   private final BooleanValue stealIndicator;
   private final ColorSetting color2;
   private final BooleanValue backGround;
   private final ColorSetting backgroundColor;
   private final BlurShadowSettings blurShadowSettings;
   private boolean wasChestOpen;
   private int nextTargetSlot;
   private int ticksSinceLastClick;
   private final TimeHelper startDelayTimer;
   private final TimeHelper closeDelayTimer;
   private final TimeHelper chestOpenTimer;
   private final ActionRateAccumulator doubleClickAccumulator;
   private final ActionRateAccumulator failClickAccumulator;
   private final ActionRateAccumulator missClickAccumulator;
   private final ActionRateAccumulator cpsAccumulator;
   private final TickCounter cpsRecalculateCounter;
   private final TickCounter cpsNewRecalculateCounter;
   private final TickCounter secondaryTickCounter;
   private final TickCounter sideStopCounter;
   private final ActionRateAccumulator cpsNewAccumulator;
   private final ActionRateAccumulator doubleClickNewAccumulator;
   private final ActionRateAccumulator emptySlotFailAccumulator;
   private final ArrayList failedEmptySlots;
   private final ArrayList visitedSlots;
   private ArrayList bestArmorStacks;
   private List cachedRandomSlotOrder;
   private final ItemFilterSetting items;
   private int lastRowIndex;
   private int initialItemCount;
   private int stolenItemCount;
   private boolean wasChestOpenLastTick;
   private boolean startedStealing;

   @Override
   public void onEnable() {
      this.toggleLinkedModules(true);
      this.resetRandomizers();
   }

   @Override
   public void onDisable() {
      this.toggleLinkedModules(false);
      this.nextTargetSlot = -1;
      this.bestArmorStacks.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40, 10);
      this.toggleEventSubscription(32, -2);
   }

   public ChestStealer() {
      super("ChestStealer", "TruhenAusbeutung", new Color(196, 184, 249, 255), Categorys.PLAYER);
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(this, "MouseMoveRandom", 0.0, 0.0, -1.0, 2.0, 0);
      SettingVisibilityCondition condition2 = () -> !this.instant.getValue() && this.isDefaultMode();
      this.mouseMoveRandom = (RandomizedRangeSettings)randomizedRangeSettings.withVisibility(condition2);
      RandomizedRangeSettings randomizedRangeSettings2 = new RandomizedRangeSettings(this, "CPS", 17.0, 20.0, 0.0, 40.0, 0);
      SettingVisibilityCondition condition3 = () -> !this.instant.getValue() && this.isDefaultMode();
      this.cps = (RandomizedRangeSettings)randomizedRangeSettings2.withVisibility(condition3);
      this.cpsRecalculate = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "CPSRecalculate", 6.0, 8.0, 0.0, 40.0, 0)
         .withoutNotInARow()
         .withVisibility(() -> this.isCpsRecalculateVisible());
      this.doubleClickRate = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "DoubleClickRate", 5.0, 10.0, 0.0, 100.0, 0)
         .withoutNotInARow()
         .withVisibility(() -> this.isDoubleClickRateVisible());
      this.failRate = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "FailRate", 5.0, 10.0, 0.0, 100.0, 0)
         .withoutNotInARow()
         .withVisibility(() -> this.isFailRateVisible());
      this.missClickRate = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "MissClickRate", 0.0, 0.0, 0.0, 100.0, 0)
         .withoutNotInARow()
         .withVisibility(() -> this.isMissClickRateVisible());
      this.cpsNew = (RandomizedRangeSettings)((RandomizedRangeSettings)new RandomizedRangeSettings(this, "CPSNew", 15.0, 20.0, 0.0, 40.0, 0)
            .withoutNotInARow()
            .withDisplayNamePrefix("CPS"))
         .withVisibility(() -> this.isCpsNewVisible());
      this.cpsRecalculateNew = (RandomizedRangeSettings)((RandomizedRangeSettings)new RandomizedRangeSettings(this, "CPSRecalculateNew", 6.0, 8.0, 0.0, 60.0, 0)
            .withDisplayNamePrefix("CPSRecalculate"))
         .withoutNotInARow()
         .withVisibility(() -> this.isCpsRecalculateNewVisible());
      this.doubleClickRateNew = (RandomizedRangeSettings)((RandomizedRangeSettings)new RandomizedRangeSettings(
               this, "DoubleClickRateNew", 6.0, 12.0, 0.0, 100.0, 0
            )
            .withoutNotInARow()
            .withDisplayNamePrefix("DoubleClickRate"))
         .withVisibility(() -> this.isDoubleClickRateNewVisible());
      this.sideStopTicks = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "SideStopTicks", 3.0, 6.0, 0.0, 20.0, 0)
         .withoutNotInARow()
         .withVisibility(() -> this.isSideStopTicksVisible());
      RandomizedRangeSettings randomizedRangeSettings14 = new RandomizedRangeSettings(this, "EmptySlotFailRate", 5.0, 10.0, 0.0, 100.0, 0).withoutNotInARow();
      SettingVisibilityCondition condition12 = () -> !this.isDefaultMode();
      this.emptySlotFailRate = (RandomizedRangeSettings)randomizedRangeSettings14.withVisibility(condition12);
      this.removeEmptyRows = (BooleanValue)new BooleanValue(this, "RemoveEmptyRows", true).withVisibility(() -> this.isRemoveEmptyRowsVisible());
      this.clickWindow = new BooleanValue(this, "ClickWindow", true);
      this.stealZeroStackSizeItems = new BooleanValue(this, "StealZeroStackSizeItems", false);
      this.intelligent = new BooleanValue(this, "Intelligent", true);
      BooleanValue booleanValue2 = new BooleanValue(this, "IgnoreBadPotions", false);
      BooleanValue intelligent2 = this.intelligent;
      BooleanValue booleanValue3 = intelligent2;
      this.ignoreBadPotions = (BooleanValue)booleanValue2.withVisibility(() -> booleanValue3.getValue());
      SettingGroup itemBlackListGroup = new SettingGroup(this, "ItemBlackList");
      intelligent2 = this.intelligent;
      BooleanValue booleanValue4 = intelligent2;
      this.itemBlackList = itemBlackListGroup.visibleWhen(() -> booleanValue4.getValue());
      this.autoSort = (BooleanValue)new BooleanValue(this, "AutoSort", true).withVisibility(() -> this.isAutoSortVisible());
      this.autoClose = new BooleanValue(this, "AutoClose", true);
      BooleanValue booleanValue6 = new BooleanValue(this, "AutoCloseIfInvFull", false);
      intelligent2 = this.autoClose;
      BooleanValue booleanValue7 = intelligent2;
      this.autoCloseIfInvFull = (BooleanValue)booleanValue6.withVisibility(() -> booleanValue7.getValue());
      RandomizedRangeSettings randomizedRangeSettings15 = new RandomizedRangeSettings(this, "CloseDelay", 50.0, 50.0, 0.0, 1000.0, 0).withoutNotInARow();
      intelligent2 = this.autoClose;
      BooleanValue booleanValue8 = intelligent2;
      this.closeDelay = (RandomizedRangeSettings)randomizedRangeSettings15.withVisibility(() -> booleanValue8.getValue());
      RandomizedRangeSettings randomizedRangeSettings16 = new RandomizedRangeSettings(this, "ChestOpenTime", 160.0, 260.0, 0.0, 1000.0, 0).withoutNotInARow();
      final BooleanValue autoClose2 = this.autoClose;
      this.chestOpenTime = (RandomizedRangeSettings)randomizedRangeSettings16.withVisibility(() -> autoClose2.getValue());
      this.visualize = (BooleanValue)new BooleanValue(this, "Visualize", true).withVisibility(() -> this.isVisualizeVisible());
      this.whereToSteal = new StringValue(this, "WhereToSteal", "ChestsOnly", new String[]{"Always", "ChestsOnly", "CustomChest"});
      this.ignoreEnderChests = (BooleanValue)new BooleanValue(this, "IgnoreEnderChests", false).withVisibility(() -> this.isIgnoreEnderChestsVisible());
      this.sequence = (StringValue)new StringValue(this, "Sequence", "Nearest", new String[]{"Basic", "Nearest", "Random"})
         .withVisibility(() -> this.isDefaultMode());
      this.clickMode = (StringValue)new StringValue(this, "ClickMode", "Basic", new String[]{"Basic"}).withVisibility(() -> this.isDefaultMode());
      this.toggleStorageESP = new BooleanValue(this, "ToggleStorageESP", false);
      this.toggleChestAura = new BooleanValue(this, "ToggleChestAura", false);
      this.chestStorage = new StringListSetting(this, "ChestStorage", new ArrayList());
      this.silent = new BooleanValue(this, "Silent", false);
      BooleanValue booleanValue12 = new BooleanValue(this, "StealIndicator", true);
      final BooleanValue silent2 = this.silent;
      this.stealIndicator = (BooleanValue)booleanValue12.withVisibility(() -> silent2.getValue());
      this.color2 = (ColorSetting)new ColorSetting(this, "Color", Color.WHITE).withVisibility(() -> this.isIndicatorColorVisible());
      this.backGround = (BooleanValue)new BooleanValue(this, "BackGround", true).withVisibility(() -> this.isBackgroundVisible());
      ColorSetting colorSetting2 = new ColorSetting(this, "BackGroundColor", new Color(0, 0, 0, 100));
      SettingVisibilityCondition condition27 = () -> this.silent.getValue() && this.stealIndicator.getValue() && this.backGround.getValue();
      this.backgroundColor = (ColorSetting)colorSetting2.withVisibility(condition27);
      BlurShadowSettings blurShadowSettings3 = new BlurShadowSettings(this).withCustomShadowColor(Color.black);
      SettingVisibilityCondition condition28 = () -> this.silent.getValue() && this.stealIndicator.getValue();
      this.blurShadowSettings = (BlurShadowSettings)blurShadowSettings3.withVisibility(condition28);
      this.wasChestOpen = false;
      this.nextTargetSlot = -1;
      this.ticksSinceLastClick = 0;
      this.startDelayTimer = new TimeHelper();
      this.closeDelayTimer = new TimeHelper();
      this.chestOpenTimer = new TimeHelper();
      this.doubleClickAccumulator = new ActionRateAccumulator(100, 0.0);
      this.failClickAccumulator = new ActionRateAccumulator(100, 0.0);
      this.missClickAccumulator = new ActionRateAccumulator(100, 0.0);
      this.cpsAccumulator = new ActionRateAccumulator(20, 0.0);
      this.cpsRecalculateCounter = new TickCounter();
      this.cpsNewRecalculateCounter = new TickCounter();
      this.secondaryTickCounter = new TickCounter();
      this.sideStopCounter = new TickCounter();
      this.cpsNewAccumulator = new ActionRateAccumulator(20, 0.0);
      this.doubleClickNewAccumulator = new ActionRateAccumulator(20, 0.0);
      this.emptySlotFailAccumulator = new ActionRateAccumulator(100, 0.0);
      this.failedEmptySlots = new ArrayList();
      this.visitedSlots = new ArrayList();
      this.bestArmorStacks = new ArrayList();
      this.cachedRandomSlotOrder = new ArrayList();
      SettingGroup itemBlackList2 = this.itemBlackList;
      BooleanValue intelligent3 = this.intelligent;
      this.items = new ItemFilterSetting(
         this,
         "Items",
         itemBlackList2,
         () -> intelligent3.getValue(),
         obj -> !this.isGearItem((C_98888256)obj) && !(obj instanceof C_92086655) && InventoryUtil.isCleanableItem((C_98888256)obj)
      );
      this.lastRowIndex = 0;
      this.initialItemCount = 0;
      this.stolenItemCount = 0;
      this.wasChestOpenLastTick = false;
      this.startedStealing = false;
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      if (this.silent.getValue() && this.stealIndicator.getValue()) {
         if (mc.f_70816363 instanceof C_80147496) {
            String str = "Stealing (" + this.stolenItemCount + "/" + this.initialItemCount + ")";
            BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
            BlurShadowManager.submitRenderTask(
               false,
               shaderRenderPass -> {
                  int stringWidth = mc.f_21497584.m_09235706(str);
                  int n = sr.m_39119333() / 2 - stringWidth / 2;
                  int n2 = sr.m_16103615() / 2 - 4;
                  if (this.backGround.getValue()) {
                     int colorInt = this.backgroundColor.getColorInt(0);
                     RenderUtil.drawRect(
                        n - 2,
                        n2 - 2,
                        n + stringWidth + 1,
                        n2 + 9,
                        this.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, colorInt))
                     );
                  }

                  if (shaderRenderPass == ShaderRenderPass.NONE || !this.backGround.getValue() && shaderRenderPass == ShaderRenderPass.SHADOW) {
                     mc.f_21497584.m_72964882(str, n, n2, this.color2.getColorInt(0));
                  }
               }
            );
         }

         RenderUtil.resetGlColorState();
      }
   }

   @Override
   public void onEarlyTick() {
      this.processChestSteal();
      this.cpsRecalculateCounter.increment();
      this.cpsNewRecalculateCounter.increment();
      this.secondaryTickCounter.increment();
      this.sideStopCounter.increment();
      if (mc.f_70816363 instanceof C_80147496) {
         C_80147496 currentScreen = (C_80147496)mc.f_70816363;
         ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(currentScreen.f_76651046);
         containerSlotQuery = containerSlotQuery.toSlot(currentScreen.f_76651046.f_84566804.size() - 36);
         long count = containerSlotQuery.nonEmptyOrNonNull(this.stealZeroStackSizeItems.getValue()).count();
         if (!this.wasChestOpenLastTick) {
            this.initialItemCount = (int)count;
         }

         this.stolenItemCount = Math.max(this.initialItemCount - (int)count, 0);
      }

      this.wasChestOpenLastTick = mc.f_70816363 instanceof C_80147496;
   }

   private void processChestSteal() {
      this.handleChestOpenTransition();
      if (!(mc.f_70816363 instanceof C_80147496)) {
         this.chestOpenTimer.reset();
         this.startDelayTimer.reset();
         this.closeDelayTimer.reset();
         this.nextTargetSlot = -1;
         this.resetClickTickCounter();
         this.startedStealing = false;
         this.bestArmorStacks.clear();
      } else {
         C_80147496 currentScreen = (C_80147496)mc.f_70816363;
         if (this.shouldStealFromChest(currentScreen)
            && this.startDelayTimer.reached((long)this.startDelay.getLastIntValue())
            && !mc.f_70816363.isAllowNativeMouseClick()) {
            if (mc.f_28396371.f_29439708.m_54140007() != null) {
               return;
            }

            if (this.intelligent.getValue()) {
               ArrayList list = new ArrayList();

               for (C_12356698 slot : currentScreen.f_76651046.f_84566804) {
                  C_88708284 stack = slot.m_96527510();
                  if (stack != null && stack.m_23235460() instanceof C_97645581) {
                     list.add(stack);
                  }
               }

               for (int i = 0; i < 9; i++) {
                  C_88708284 stack2 = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
                  if (stack2 != null && stack2.m_23235460() instanceof C_97645581) {
                     list.add(stack2);
                  }
               }

               this.bestArmorStacks = InventoryUtil.findBestArmorSetFromList(
                  list,
                  ClientManagers.moduleManager.invManager.isToggled()
                     && InvManagerActionOption.PUT_ON_ARMOR.isSelected()
                     && ClientManagers.moduleManager.invManager.ignoreDurability.getValue()
               );
            }

            if (this.isDefaultMode()) {
               this.stealDefault(currentScreen);
            } else {
               this.stealExperimental(currentScreen);
            }

            return;
         }
      }
   }

   private void stealExperimental(C_80147496 guiChest) {
      C_46053237 inventorySlots = guiChest.f_76651046;
      List<Integer> list = InventoryUtil.sortSlotsSerpentine(this.collectExperimentalSlots(guiChest));
      Collections.reverse(list);
      ArrayList<Runnable> list2 = new ArrayList<>();
      ArrayList list3 = new ArrayList();

      for (int n : list) {
         list2.add(() -> this.executeClickSlotExperimental(n, guiChest));
         list3.add(n);
      }

      if (!this.checkAutoClose(list2)) {
         this.startedStealing = true;
         int n2 = this.cpsNewAccumulator.accumulate(this.cpsNew.getLastIntValue());
         if (this.instant.getValue()) {
            list2.forEach(Runnable::run);
            this.updateCpsRecalculation();
         } else {
            while (n2 > 0 && !list2.isEmpty()) {
               int n3 = (Integer)list3.get(0);
               int n4 = (int)(n3 / 9.0);
               if (n4 != this.lastRowIndex) {
                  if (!this.sideStopCounter.hasReached(this.sideStopTicks.getLastIntValue())) {
                     if (this.clickWindow.getValue()) {
                        RandomizedRangeSettings doubleClickRateNew2 = this.doubleClickRateNew;
                        if (this.rollAccumulator(this.doubleClickNewAccumulator, doubleClickRateNew2)) {
                           mc.f_17639899.m_01117962(guiChest.f_76651046.f_66294390, -999, 0, 4, mc.f_28396371);
                        }
                     }

                     if (this.clickWindow.getValue()) {
                        mc.f_17639899.m_01117962(guiChest.f_76651046.f_66294390, -999, 0, 4, mc.f_28396371);
                     }

                     n2--;
                     continue;
                  }

                  this.sideStopTicks.nextValue();
               }

               this.lastRowIndex = n4;
               this.sideStopCounter.reset();
               if (this.failedEmptySlots.contains(n3)) {
                  list2.remove(0);
                  list3.remove(0);
                  this.visitedSlots.add(n3);
                  break;
               }

               list2.get(0).run();
               RandomizedRangeSettings doubleClickRateNew3 = this.doubleClickRateNew;
               if (this.rollAccumulator(this.doubleClickNewAccumulator, doubleClickRateNew3)) {
                  list2.get(0).run();
               }

               if (inventorySlots.m_89372629(n3).m_96527510() == null) {
                  this.visitedSlots.add(n3);
               }

               n2--;
               list2.remove(0);
               list3.remove(0);
            }

            this.updateCpsRecalculation();
         }
      }
   }

   private void stealDefault(C_80147496 guiChest) {
      this.ticksSinceLastClick++;
      C_46053237 inventorySlots = guiChest.f_76651046;
      List<Integer> list;
      if (this.sequence.getSelectedValue().equals("Random") && !this.cachedRandomSlotOrder.isEmpty()) {
         list = this.cachedRandomSlotOrder;
      } else {
         list = InventoryUtil.sortSlotsByMode(
            inventorySlots, this.collectDefaultSlots(guiChest), this.sequence.getSelectedValue(), this.getContainerGuiHeight(inventorySlots)
         );
      }

      ArrayList<Runnable> list4 = new ArrayList<>();
      ArrayList list5 = new ArrayList();

      for (int n : list) {
         if (this.intelligent.getValue() && this.autoSort.getValue()) {
            String itemCategoryName = InventoryUtil.getItemCategoryName(inventorySlots.m_89372629(n).m_96527510());
            ArrayList hotbarSlotsForCategory = ClientManagers.moduleManager.invManager.getHotbarSlotsForCategory(itemCategoryName);
            if (!hotbarSlotsForCategory.isEmpty()) {
               int n2 = (Integer)hotbarSlotsForCategory.get(0);
               if (!itemCategoryName.equals("Sword")
                  && !itemCategoryName.equals("Bow")
                  && !itemCategoryName.equals("Rod")
                  && InventoryUtil.getItemCategoryName(mc.f_28396371.f_67740326.m_89372629(n2 + 36).m_96527510()).equals(itemCategoryName)) {
                  list4.add(() -> this.clickSlotDefault(n, guiChest));
                  list5.add(n);
               } else {
                  list4.add(() -> this.executeHotbarSwapSlot(n2, n, guiChest));
                  list5.add(n);
               }
               continue;
            }
         }

         list4.add(() -> this.clickSlotDefault(n, guiChest));
         list5.add(n);
      }

      if (!this.checkAutoClose(list4)) {
         this.startedStealing = true;
         this.executeStealActions(
            list4,
            list5,
            this.cpsAccumulator,
            this.doubleClickRate,
            this.failRate,
            this.missClickRate,
            inventorySlots,
            guiChest,
            this.instant.getValue(),
            this.cps.getLastIntValue(),
            this.ticksSinceLastClick
         );
         this.updateCpsRecalculation();
      }
   }

   private boolean checkAutoClose(ArrayList list) {
      boolean isEmpty = list.isEmpty();
      if (this.autoClose.getValue() && this.autoCloseIfInvFull.getValue()) {
         boolean flag = true;

         for (int i = 9; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
            if (mc.f_28396371.f_67740326.m_89372629(i).m_96527510() == null) {
               flag = false;
               break;
            }
         }

         if (!isEmpty) {
            isEmpty = flag;
         }
      }

      if (isEmpty && this.autoClose.getValue() && this.startedStealing) {
         TimeHelper closeDelayTimer2 = this.closeDelayTimer;
         if (closeDelayTimer2.reached((long)this.closeDelay.getLastIntValue())) {
            closeDelayTimer2 = this.chestOpenTimer;
            if (closeDelayTimer2.reached((long)this.chestOpenTime.getLastIntValue())) {
               mc.f_28396371.m_13107648();
            }
         }

         return true;
      } else {
         this.closeDelayTimer.reset();
         return false;
      }
   }

   private void executeStealActions(
      ArrayList list,
      ArrayList list2,
      ActionRateAccumulator actionRateAccumulator,
      RandomizedRangeSettings randomizedRangeSettings,
      RandomizedRangeSettings randomizedRangeSettings2,
      RandomizedRangeSettings randomizedRangeSettings3,
      C_46053237 container,
      C_80147496 guiChest,
      boolean flag,
      int n,
      int n2
   ) {
      if (flag) {
         list.forEach(obj -> ((Runnable)obj).run());
      } else {
         if (!list2.isEmpty()) {
            this.nextTargetSlot = (Integer)list2.get(list2.size() > 1 ? 1 : 0);
         }

         if (!this.rollAccumulator(this.failClickAccumulator, randomizedRangeSettings2)) {
            int n3 = actionRateAccumulator.accumulate(n);
            boolean flag2 = false;

            while (n3 > 0 && !list.isEmpty()) {
               if (this.tryMissClick(randomizedRangeSettings3, container, guiChest)) {
                  n3--;
               } else {
                  double d = n2;
                  int n4 = (Integer)list2.get(0);
                  n3 = this.filterClicksByMouseSpeed(d, container, n4, n3);
                  if (n3 <= 0) {
                     break;
                  }

                  Runnable runnable = (Runnable)list.get(0);
                  runnable.run();
                  flag2 = true;
                  if (this.rollAccumulator(this.doubleClickAccumulator, randomizedRangeSettings)) {
                     runnable.run();
                  }

                  list.remove(0);
                  list2.remove(0);
                  n3--;
               }
            }

            if (flag2 && this.sequence.getSelectedValue().equals("Random")) {
               this.cachedRandomSlotOrder = InventoryUtil.sortSlotsByMode(
                  container, this.collectDefaultSlots(guiChest), this.sequence.getSelectedValue(), this.getContainerGuiHeight(container)
               );
            }
         }
      }
   }

   private boolean tryMissClick(RandomizedRangeSettings randomizedRangeSettings, C_46053237 container, C_80147496 guiChest) {
      if (InventoryUtil.getLastClickedSlot() > 0) {
         C_12356698 slot = container.m_89372629(InventoryUtil.getLastClickedSlot());
         int xDisplayPosition = slot.f_95205544;
         int yDisplayPosition = slot.f_40293340;
         double maxvalue = Double.MAX_VALUE;
         int n = -1;

         for (int i = 5; i < container.f_84566804.size(); i++) {
            if (container.m_89372629(i).m_96527510() == null && i != InventoryUtil.getLastClickedSlot() && i != n) {
               C_12356698 slot2 = container.m_89372629(i);
               int n2 = xDisplayPosition - slot2.f_95205544;
               int n3 = yDisplayPosition - slot2.f_40293340;
               double d = Math.sqrt(n2 * n2 + n3 * n3);
               if (d < maxvalue) {
                  maxvalue = d;
                  n = i;
               }
            }
         }

         if (maxvalue < 36.0 && this.rollAccumulator(this.missClickAccumulator, randomizedRangeSettings)) {
            this.clickSlotDefault(n, guiChest);
            return true;
         }
      }

      return false;
   }

   private int filterClicksByMouseSpeed(double d, C_46053237 container, int n, int n2) {
      C_12356698 slot = container.m_89372629(n);
      C_43718703 sr = new C_43718703(mc);
      int n3 = (sr.m_39119333() - 176) / 2;
      int n4 = (sr.m_16103615() - this.getContainerGuiHeight(container)) / 2;
      double d2 = Math.abs(slot.f_95205544 + 2 + n3 - InventoryUtil.getLastCursorPos().x);
      double d3 = Math.abs(slot.f_40293340 + 2 + n4 - InventoryUtil.getLastCursorPos().y);
      double d4 = Math.sqrt(d2 * d2 + d3 * d3);
      int n5 = (int)(d4 / this.maxMouseMoveSpeed.getValue(true));
      if (n5 > 0) {
         n5 += this.mouseMoveRandom.getLastIntValue();
      }

      if (d > n5) {
         if (d4 > 19.0) {
            this.mouseMoveRandom.nextValue();
         }

         return n2;
      } else {
         return 0;
      }
   }

   private boolean rollAccumulator(ActionRateAccumulator actionRateAccumulator, RandomizedRangeSettings randomizedRangeSettings) {
      if (randomizedRangeSettings == null) {
         return false;
      } else {
         boolean shouldTrigger = actionRateAccumulator.shouldTrigger(randomizedRangeSettings.getLastIntValue());
         if (shouldTrigger) {
            randomizedRangeSettings.nextValue();
         }

         return shouldTrigger;
      }
   }

   private ArrayList collectExperimentalSlots(C_80147496 guiChest) {
      C_46053237 inventorySlots = guiChest.f_76651046;
      ArrayList<Integer> list = InventoryUtil.createSlotIndexRange(0, inventorySlots.f_84566804.size() - 36);
      list.removeAll(this.visitedSlots);
      if (this.removeEmptyRows.getValue()) {
         ArrayList list2 = new ArrayList();
         ArrayList list3 = new ArrayList();

         for (int n : list) {
            if (n % 9 == 0) {
               if (list3.size() == 9) {
                  list2.addAll(list3);
               }

               list3.clear();
            }

            if (guiChest.f_76651046.m_89372629(n).m_96527510() == null) {
               list3.add(n);
            }
         }

         list.removeAll(list2);
      }

      if (!this.intelligent.getValue()) {
         return list;
      } else {
         ArrayList list4 = new ArrayList();
         ArrayList list5;
         if (this.ignoreBadPotions.getValue()) {
            list5 = InventoryUtil.getGoodPotionSlots(inventorySlots, 0);
         } else {
            list5 = new ArrayList();
         }

         ArrayList list6 = list5;

         for (int n2 : list) {
            C_88708284 stack2 = inventorySlots.m_89372629(n2).m_96527510();
            if (stack2 == null
               || this.isBestItemInChest(stack2, inventorySlots)
                  && this.isUpgradeOverInventory(stack2)
                  && (!this.items.isItemAllowed(stack2.m_23235460()) || list6.contains(n2))) {
               list4.add(n2);
            }
         }

         return list4;
      }
   }

   private List collectDefaultSlots(C_80147496 guiChest) {
      C_46053237 inventorySlots = guiChest.f_76651046;
      List<Integer> list = ContainerSlotQuery.of(inventorySlots)
         .toSlot(inventorySlots.f_84566804.size() - 36)
         .nonEmptyOrNonNull(this.stealZeroStackSizeItems.getValue())
         .toSlotIndexList();
      if (!this.intelligent.getValue()) {
         return list;
      } else {
         ArrayList list2 = new ArrayList();
         ArrayList list3;
         if (this.ignoreBadPotions.getValue()) {
            list3 = InventoryUtil.getGoodPotionSlots(inventorySlots, 0);
         } else {
            list3 = new ArrayList();
         }

         ArrayList list4 = list3;

         for (int n2 : list) {
            C_88708284 stack = inventorySlots.m_89372629(n2).m_96527510();
            if (this.isBestItemInChest(stack, inventorySlots)
               && this.isUpgradeOverInventory(stack)
               && (!this.items.isItemAllowed(stack.m_23235460()) || list4.contains(n2))) {
               list2.add(n2);
            }
         }

         return list2;
      }
   }

   public boolean isBestItemInChest(C_88708284 stack, C_46053237 container) {
      if (!this.isGearItemStack(stack)) {
         return true;
      } else {
         for (int i = 0; i < container.f_84566804.size() - 36; i++) {
            C_88708284 stack2 = container.m_89372629(i).m_96527510();
            if (stack2 != null) {
               C_98888256 item = stack.m_23235460();
               C_98888256 item2 = stack2.m_23235460();
               if (item instanceof C_64104387 && item2 instanceof C_64104387 && InventoryUtil.getItemScore(stack) < InventoryUtil.getItemScore(stack2)) {
                  return false;
               }

               if (item instanceof C_76154632 && item2 instanceof C_76154632 && InventoryUtil.getItemScore(stack) < InventoryUtil.getItemScore(stack2)) {
                  return false;
               }

               if (item instanceof C_97645581 && item2 instanceof C_97645581 && !this.bestArmorStacks.contains(stack)) {
                  return false;
               }

               if (item instanceof C_90405103 && item2 instanceof C_90405103 && InventoryUtil.getItemScore(stack) < InventoryUtil.getItemScore(stack2)) {
                  return false;
               }

               if (item instanceof C_85721786
                  && item2 instanceof C_85721786
                  && InventoryUtil.getItemScore(stack, true) < InventoryUtil.getItemScore(stack2, true)) {
                  return false;
               }

               if (item instanceof C_50456764
                  && item2 instanceof C_50456764
                  && InventoryUtil.getItemScore(stack, true) < InventoryUtil.getItemScore(stack2, true)) {
                  return false;
               }

               if (item instanceof C_75759956
                  && item2 instanceof C_75759956
                  && InventoryUtil.getItemScore(stack, true) < InventoryUtil.getItemScore(stack2, true)) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   public boolean isUpgradeOverInventory(C_88708284 stack) {
      if (!this.isGearItemStack(stack)) {
         return true;
      } else {
         for (int i = 0; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
            C_88708284 stack2 = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
            if (stack2 != null) {
               C_98888256 item = stack2.m_23235460();
               C_98888256 item2 = stack.m_23235460();
               if (item2 instanceof C_64104387 && item instanceof C_64104387 && InventoryUtil.getItemScore(stack) <= InventoryUtil.getItemScore(stack2)) {
                  return false;
               }

               if (item2 instanceof C_76154632 && item instanceof C_76154632 && InventoryUtil.getItemScore(stack) <= InventoryUtil.getItemScore(stack2)) {
                  return false;
               }

               if (item2 instanceof C_97645581
                  && item instanceof C_97645581
                  && (
                     !this.bestArmorStacks.contains(stack)
                        || ((C_97645581)item2).f_17168120 == ((C_97645581)item).f_17168120
                           && InventoryUtil.getItemScore(stack2) == InventoryUtil.getItemScore(stack)
                  )) {
                  return false;
               }

               if (item2 instanceof C_90405103 && item instanceof C_90405103 && InventoryUtil.getItemScore(stack) <= InventoryUtil.getItemScore(stack2)) {
                  return false;
               }

               if (item2 instanceof C_85721786
                  && item instanceof C_85721786
                  && InventoryUtil.getItemScore(stack, true) < InventoryUtil.getItemScore(stack2, true)) {
                  return false;
               }

               if (item2 instanceof C_50456764
                  && item instanceof C_50456764
                  && InventoryUtil.getItemScore(stack, true) < InventoryUtil.getItemScore(stack2, true)) {
                  return false;
               }

               if (item2 instanceof C_75759956
                  && item instanceof C_75759956
                  && InventoryUtil.getItemScore(stack, true) < InventoryUtil.getItemScore(stack2, true)) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   private boolean isGearItemStack(C_88708284 stack) {
      return this.isGearItem(stack.m_23235460());
   }

   private boolean isGearItem(C_98888256 item) {
      return item instanceof C_64104387
         || item instanceof C_76154632
         || item instanceof C_97645581
         || item instanceof C_85721786
         || item instanceof C_50456764
         || item instanceof C_75759956
         || item instanceof C_90405103;
   }

   private void clickSlotExperimental(int n, C_80147496 guiChest) {
      C_12356698 slot = guiChest.f_76651046.m_89372629(n);
      this.updateVirtualCursor(guiChest.f_76651046, n);

      try {
         guiChest.forceShiftClick = true;
         guiChest.m_23755539(slot.f_95205544 + 2 + guiChest.f_86721753, slot.f_40293340 + 2 + guiChest.f_86953664, 0);
         this.resetClickTickCounter();
      } catch (Exception e) {
      }
   }

   private void clickSlotDefault(int n, C_80147496 guiChest) {
      C_12356698 slot = guiChest.f_76651046.m_89372629(n);
      this.updateVirtualCursor(guiChest.f_76651046, n);

      try {
         String str = this.clickMode.getSelectedValue();
         switch (str) {
            case "Basic":
               guiChest.forceShiftClick = true;
               guiChest.m_23755539(slot.f_95205544 + 2 + guiChest.f_86721753, slot.f_40293340 + 2 + guiChest.f_86953664, 0);
            case "Other":
            case "Exploit":
            default:
               this.resetClickTickCounter();
         }
      } catch (Exception e) {
      }
   }

   private void hotbarSwapSlot(int n, int n2, C_80147496 guiChest) {
      C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(n + 36).m_96527510();
      if (stack != null) {
         stack.setSlotIndex(n2);
      }

      this.updateVirtualCursor(guiChest.f_76651046, n2);
      String str = this.clickMode.getSelectedValue();
      switch (str) {
         case "Basic":
         case "Other":
            mc.f_17639899.m_01117962(guiChest.f_76651046.f_66294390, n2, n, 2, mc.f_28396371);
         case "Exploit":
         default:
            this.resetClickTickCounter();
      }
   }

   private void updateVirtualCursor(C_46053237 container, int n) {
      C_43718703 sr = new C_43718703(mc);
      int n2 = (sr.m_39119333() - 176) / 2;
      int n3 = (sr.m_16103615() - this.getContainerGuiHeight(container)) / 2;
      C_12356698 slot = container.m_89372629(n);
      InventoryUtil.setLastCursorPos(slot.f_95205544 + 2 + n2, slot.f_40293340 + 2 + n3);
      InventoryUtil.setLastClickedSlot(n);
   }

   private ArrayList findDestinationSlots(int n, C_46053237 container) {
      C_88708284 stack = container.m_89372629(n).m_96527510();
      if (stack == null) {
         return new ArrayList();
      } else {
         int stackSize = stack.f_60602012;
         ArrayList list = new ArrayList();
         if (stack.m_02549920() > 1) {
            for (TuplePair tuplePair : this.findPartialStackSlots(stack, container)) {
               stackSize -= ((Number)tuplePair.getSecond()).intValue();
               list.add(tuplePair.getFirst());
               if (stackSize <= 0) {
                  return list;
               }
            }
         }

         for (int i = container.f_84566804.size() - 1; i >= container.f_84566804.size() - 36; i--) {
            if (container.m_89372629(i).m_96527510() == null) {
               list.add(i);
               break;
            }
         }

         return list;
      }
   }

   private ArrayList<TuplePair> findPartialStackSlots(C_88708284 stack, C_46053237 container) {
      if (stack.m_02549920() <= 1) {
         return new ArrayList();
      } else {
         ArrayList list = new ArrayList();

         for (int i = container.f_84566804.size() - 36; i < container.f_84566804.size(); i++) {
            C_88708284 stack2 = container.m_89372629(i).m_96527510();
            if (stack2 != null && stack2.f_60602012 < stack2.m_02549920() && stack2.m_23235460().equals(stack.m_23235460())) {
               list.add(new TuplePair(i, stack2.m_02549920() - stack2.f_60602012));
            }
         }

         return list;
      }
   }

   private void updateCpsRecalculation() {
      TickCounter cpsRecalculateCounter2 = this.cpsRecalculateCounter;
      if (cpsRecalculateCounter2.hasReached(this.cpsRecalculate.getLastIntValue())) {
         this.cps.nextValue();
         this.cpsRecalculate.nextValue();
         this.cpsRecalculateCounter.reset();
      }

      cpsRecalculateCounter2 = this.cpsNewRecalculateCounter;
      if (cpsRecalculateCounter2.hasReached(this.cpsRecalculateNew.getLastIntValue())) {
         this.cpsNew.nextValue();
         this.cpsRecalculateNew.nextValue();
         this.cpsNewRecalculateCounter.reset();
      }
   }

   private void resetRandomizers() {
      this.cps.nextValue();
      this.cpsRecalculate.nextValue();
      this.missClickRate.nextValue();
      this.doubleClickRate.nextValue();
      this.failRate.nextValue();
      this.startDelay.nextValue();
      this.closeDelay.nextValue();
      this.chestOpenTime.nextValue();
      this.cpsNew.nextValue();
      this.cpsRecalculateNew.nextValue();
      this.emptySlotFailRate.nextValue();
      this.sideStopTicks.nextValue();
      this.doubleClickRateNew.nextValue();
      this.nextTargetSlot = -1;
      this.lastRowIndex = 0;
      this.startedStealing = false;
      this.wasChestOpenLastTick = false;
      this.visitedSlots.clear();
      this.failedEmptySlots.clear();
      this.resetClickTickCounter();
   }

   public void resetClickTickCounter() {
      this.ticksSinceLastClick = 0;
   }

   private void toggleLinkedModules(boolean flag) {
      if (this.toggleStorageESP.getValue()) {
         ClientManagers.moduleManager.storageESP.setToggled(flag);
      }

      if (this.toggleChestAura.getValue()) {
         ClientManagers.moduleManager.chestAura.setToggled(flag);
      }
   }

   public int getNextTargetSlot() {
      return this.nextTargetSlot;
   }

   private int getContainerGuiHeight(C_46053237 container) {
      return 114 + (container.f_84566804.size() - 36) / 9 * 18;
   }

   private void handleChestOpenTransition() {
      boolean flag = mc.f_70816363 instanceof C_80147496;
      if (flag && !this.wasChestOpen) {
         this.startDelay.nextValue();
         this.closeDelay.nextValue();
         this.chestOpenTime.nextValue();
         this.visitedSlots.clear();
         if (!this.isDefaultMode()) {
            List<Integer> list = ContainerSlotQuery.of(((C_80147496)mc.f_70816363).f_76651046).emptyOnly().toSlotIndexList();
            this.failedEmptySlots.clear();

            for (int n : list) {
               RandomizedRangeSettings emptySlotFailRate2 = this.emptySlotFailRate;
               if (this.rollAccumulator(this.emptySlotFailAccumulator, emptySlotFailRate2)) {
                  this.failedEmptySlots.add(n);
               }
            }
         }
      }

      this.wasChestOpen = flag;
   }

   private boolean isDefaultMode() {
      return this.mode.getSelectedValue().equals("Default");
   }

   public boolean shouldStealFromChest(C_80147496 guiChest) {
      return ContainerUtil.isValidChest(guiChest, this.whereToSteal.getSelectedValue(), this.ignoreEnderChests.getValue(), this.chestStorage);
   }

   private void executeHotbarSwapSlot(int n, int n2, C_80147496 guiChest) {
      this.hotbarSwapSlot(n, n2, guiChest);
   }

   private void executeClickSlotExperimental(int n, C_80147496 guiChest) {
      this.clickSlotExperimental(n, guiChest);
   }

   private boolean isBackgroundVisible() {
      return this.silent.getValue() && this.stealIndicator.getValue();
   }

   private boolean isIndicatorColorVisible() {
      return this.silent.getValue() && this.stealIndicator.getValue();
   }

   private boolean isIgnoreEnderChestsVisible() {
      return !this.whereToSteal.getSelectedValue().equals("Always");
   }

   private boolean isVisualizeVisible() {
      return !this.silent.getValue();
   }

   private boolean isAutoSortVisible() {
      return this.intelligent.getValue()
         && Augustus.getInstance().getModuleManager() != null
         && Augustus.getInstance().getModuleManager().invManager != null
         && Augustus.getInstance().getModuleManager().invManager.isToggled()
         && InvManagerActionOption.SORT.isSelected();
   }

   private boolean isRemoveEmptyRowsVisible() {
      return !this.isDefaultMode();
   }

   private boolean isSideStopTicksVisible() {
      return !this.isDefaultMode();
   }

   private boolean isDoubleClickRateNewVisible() {
      return !this.isDefaultMode();
   }

   private boolean isCpsRecalculateNewVisible() {
      return !this.isDefaultMode();
   }

   private boolean isCpsNewVisible() {
      return !this.isDefaultMode();
   }

   private boolean isMissClickRateVisible() {
      return !this.instant.getValue() && this.isDefaultMode();
   }

   private boolean isFailRateVisible() {
      return !this.instant.getValue() && this.isDefaultMode();
   }

   private boolean isDoubleClickRateVisible() {
      return !this.instant.getValue() && this.isDefaultMode();
   }

   private boolean isCpsRecalculateVisible() {
      return !this.instant.getValue() && this.isDefaultMode();
   }

   private boolean isMaxMouseMoveSpeedVisible() {
      return !this.instant.getValue() && this.isDefaultMode();
   }
}
