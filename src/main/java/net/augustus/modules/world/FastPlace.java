package net.augustus.modules.world;

import java.awt.Color;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.options.FastPlaceItemOption;
import net.augustus.utils.ActionRateAccumulator;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class FastPlace extends Module implements ClickListener, SilentSlotListener {
   private final MultiOptionSetting items = (MultiOptionSetting)new MultiOptionSetting(this, "Items", FastPlaceItemOption.values()).markVisualOnly();
   private final BooleanValue onlyOnClick = (BooleanValue)new BooleanValue(this, "OnlyOnClick", true).markVisualOnly();
   private BooleanValue alwaysPlaceWhenPossible;
   private BooleanValue oneClick;
   private BooleanValue clickPause;
   private BooleanValue autoSwap;
   private BooleanValue onlyInAir;
   private BooleanValue onlyIfMotionIsPositive;
   private boolean placedBlockThisTick = false;
   private boolean initialClickPending = false;
   private boolean wasOnFullBlock;
   private int remainingPostEdgeTicks = 0;
   private int preEdgePredictTicks = DefaultRandomGenerator.instance.nextInt(0, 2);
   private int postEdgePauseTicks = DefaultRandomGenerator.instance.nextInt(0, 2);

   public FastPlace() {
      super("FastPlace", "SchnellPlatzierung", new Color(54, 144, 217), Categorys.WORLD);

      for (FastPlaceItemOption fastPlaceItemOption : FastPlaceItemOption.values()) {
         SettingGroup settingGroup = (SettingGroup)new SettingGroup(this, fastPlaceItemOption.getName())
            .visibleWhen(() -> fastPlaceItemOption.selected)
            .markVisualOnly();
         RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(
               this, fastPlaceItemOption.name + "CPS", 10.0, 20.0, 0.0, 60.0, 0, settingGroup
            )
            .withoutNotInARow();
         fastPlaceItemOption.cpsRange = (RandomizedRangeSettings)((RandomizedRangeSettings)randomizedRangeSettings.withDisplayNamePrefix("CPS"))
            .markAllVisualOnly();
         fastPlaceItemOption.cpsRange.nextValue();
         randomizedRangeSettings = new RandomizedRangeSettings(this, fastPlaceItemOption.name + "DCPS", 2.0, 4.0, 0.0, 20.0, 0, settingGroup)
            .withoutNotInARow();
         fastPlaceItemOption.doubleClickCpsRange = (RandomizedRangeSettings)((RandomizedRangeSettings)randomizedRangeSettings.withDisplayNamePrefix("DCPS"))
            .markAllVisualOnly();
         fastPlaceItemOption.doubleClickCpsRange.nextValue();
         if (fastPlaceItemOption == FastPlaceItemOption.BLOCKS) {
            this.alwaysPlaceWhenPossible = (BooleanValue)new BooleanValue(this, "AlwaysPlaceWhenPossible", false, settingGroup).markVisualOnly();
            this.oneClick = (BooleanValue)new BooleanValue(this, "OneClick", false, settingGroup).markVisualOnly();
            this.clickPause = (BooleanValue)new BooleanValue(this, "ClickPause", false, settingGroup).markVisualOnly();
            this.autoSwap = (BooleanValue)new BooleanValue(this, "AutoSwap", false, settingGroup).markVisualOnly();
            this.onlyInAir = (BooleanValue)new BooleanValue(this, "OnlyInAir", false, settingGroup).markVisualOnly();
            BooleanValue booleanValue = new BooleanValue(this, "OnlyIfMotionIsPositive", false, settingGroup);
            BooleanValue onlyInAir2 = this.onlyInAir;
            this.onlyIfMotionIsPositive = (BooleanValue)((BooleanValue)booleanValue.withVisibility(() -> onlyInAir2.getValue())).markVisualOnly();
         }
      }
   }

   @Override
   public void onEnable() {
      this.initialClickPending = true;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7, 2);
      this.toggleEventSubscription(34);
   }

   @Override
   public void onPostSilentSlot() {
      if (this.autoSwap.getValue() && FastPlaceItemOption.BLOCKS.isSelected() && this.placedBlockThisTick) {
         for (int i = 0; i < 9; i++) {
            if (BlockUtil.isValidScaffoldBlock(mc.f_28396371.f_67740326.m_89372629(i + 36).m_96527510())) {
               SilentSlotManager.requestSlot(this, -2, i, true);
               SilentSlotManager.realHotbarSlot = i;
               break;
            }
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      this.placedBlockThisTick = false;
      if (mc.isNotInGui() && (mc.f_58088711.f_49149367.m_70603120() || !this.onlyOnClick.getValue()) && mc.f_28396371.m_01577449() != null) {
         for (FastPlaceItemOption fastPlaceItemOption : FastPlaceItemOption.values()) {
            C_88708284 currentEquippedItem = mc.f_28396371.m_01577449();
            C_98888256 item = currentEquippedItem.m_23235460();
            if (fastPlaceItemOption.matchesItem(currentEquippedItem)) {
               if (!fastPlaceItemOption.isSelected()) {
                  break;
               }

               if (!(item instanceof C_71827890)) {
                  ActionRateAccumulator cpsAccumulator = fastPlaceItemOption.cpsAccumulator;
                  int n = cpsAccumulator.accumulate(fastPlaceItemOption.cpsRange.getLastIntValue());
                  boolean flag = n > 0;

                  boolean flag2;
                  for (flag2 = false; n > 0; flag2 = true) {
                     event.addRightClicks(1);
                     n--;
                  }

                  if (flag) {
                     cpsAccumulator = fastPlaceItemOption.doubleClickCpsAccumulator;
                     int lastIntValue2 = fastPlaceItemOption.doubleClickCpsRange.getLastIntValue();

                     for (int i = cpsAccumulator.accumulate(lastIntValue2); i > 0; i--) {
                        event.addRightClicks(1);
                        flag2 = true;
                     }

                     this.rerollOptionCps(fastPlaceItemOption);
                  }

                  if (this.initialClickPending && !flag2) {
                     event.addRightClicks(1);
                  }

                  event.setIgnoreVanillaClicks(true);
                  event.setRightMouseDown(false);
                  this.initialClickPending = false;
                  break;
               }

               if ((!this.onlyInAir.getValue() || !mc.f_28396371.f_47825615)
                  && (!this.onlyInAir.getValue() || !this.onlyIfMotionIsPositive.getValue() || !(mc.f_28396371.f_35148123 <= 0.0))) {
                  boolean isFullBlock = mc.f_26407825
                     .getBlockState(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 0.5, mc.f_28396371.f_97691941)
                     .m_41958956()
                     .m_80741346();
                  if (isFullBlock && !this.wasOnFullBlock) {
                     this.preEdgePredictTicks = DefaultRandomGenerator.instance.nextInt(0, 1);
                     this.postEdgePauseTicks = DefaultRandomGenerator.instance.nextInt(0, 1);
                  }

                  if (!isFullBlock && this.wasOnFullBlock) {
                     this.remainingPostEdgeTicks = this.postEdgePauseTicks;
                  }

                  boolean flag5 = (this.preEdgePredictTicks >= 0 || !this.wasOnFullBlock) && !isFullBlock;
                  this.wasOnFullBlock = isFullBlock;
                  double[] doubles = PlayerUtil.predictPlayerPosition(this.preEdgePredictTicks - 1, mc.f_28396371);
                  if (isFullBlock && !mc.f_26407825.getBlockState(doubles[0], mc.f_28396371.f_31030949 - 1.0, doubles[2]).m_41958956().m_80741346()) {
                     flag5 = true;
                  }

                  if (isFullBlock && this.remainingPostEdgeTicks > 0) {
                     flag5 = true;
                     this.remainingPostEdgeTicks--;
                  }

                  if (mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_13890456) {
                     boolean flag6 = false;
                     if (flag5 || !this.clickPause.getValue()) {
                        C_88708284 currentEquippedItem2 = mc.f_28396371.m_01577449();
                        C_32594356 blockPos = mc.f_81460813.m_76126067();
                        C_94584382 hitVec = mc.f_81460813.f_94083482;
                        boolean canPlaceBlockAt = PlayerUtil.canPlaceBlockAt(currentEquippedItem2, blockPos, mc.f_81460813.f_72698539, hitVec);
                        ActionRateAccumulator cpsAccumulator2 = fastPlaceItemOption.cpsAccumulator;
                        int n2 = cpsAccumulator2.accumulate(fastPlaceItemOption.cpsRange.getLastIntValue());
                        boolean flag8 = n2 > 0 && !this.oneClick.getValue()
                           || canPlaceBlockAt && (this.oneClick.getValue() || this.alwaysPlaceWhenPossible.getValue());

                        while (n2 > 0 && !this.oneClick.getValue() || canPlaceBlockAt && (this.oneClick.getValue() || this.alwaysPlaceWhenPossible.getValue())) {
                           event.addRightClicks(1);
                           event.setAllowMultiRightClick(this.oneClick.getValue() || this.alwaysPlaceWhenPossible.getValue());
                           canPlaceBlockAt = false;
                           flag6 = true;
                           if (--n2 < -30) {
                              break;
                           }
                        }

                        if (flag8) {
                           cpsAccumulator2 = fastPlaceItemOption.doubleClickCpsAccumulator;
                           int lastIntValue4 = fastPlaceItemOption.doubleClickCpsRange.getLastIntValue();

                           for (int j = cpsAccumulator2.accumulate(lastIntValue4); j > 0; flag6 = true) {
                              event.addRightClicks(1);
                              j--;
                           }

                           this.rerollOptionCps(fastPlaceItemOption);
                        }
                     }

                     if (this.initialClickPending && !flag6) {
                        event.addRightClicks(1);
                     }

                     event.setIgnoreVanillaClicks(true);
                     event.setRightMouseDown(false);
                     this.placedBlockThisTick = true;
                     this.initialClickPending = false;
                  }
                  break;
               }
            }
         }
      } else {
         this.initialClickPending = true;
      }
   }

   private void rerollOptionCps(FastPlaceItemOption fastPlaceItemOption) {
      fastPlaceItemOption.cpsRange.nextValue();
      fastPlaceItemOption.doubleClickCpsRange.nextValue();
   }
}
