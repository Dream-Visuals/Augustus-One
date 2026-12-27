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
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult.Type;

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
            if (BlockUtil.isValidScaffoldBlock(mc.player.playerMenu.getSlot(i + 36).getItem())) {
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
      if (mc.isNotInGui() && (mc.options.useKey.isPressed() || !this.onlyOnClick.getValue()) && mc.player.getItemInHand() != null) {
         for (FastPlaceItemOption fastPlaceItemOption : FastPlaceItemOption.values()) {
            ItemStack currentEquippedItem = mc.player.getItemInHand();
            Item item = currentEquippedItem.getItem();
            if (fastPlaceItemOption.matchesItem(currentEquippedItem)) {
               if (!fastPlaceItemOption.isSelected()) {
                  break;
               }

               if (!(item instanceof BlockItem)) {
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

               if ((!this.onlyInAir.getValue() || !mc.player.onGround)
                  && (!this.onlyInAir.getValue() || !this.onlyIfMotionIsPositive.getValue() || !(mc.player.velocityY <= 0.0))) {
                  boolean isFullBlock = mc.world.getBlockState(mc.player.x, mc.player.y - 0.5, mc.player.z).getBlock().isOpaque();
                  if (isFullBlock && !this.wasOnFullBlock) {
                     this.preEdgePredictTicks = DefaultRandomGenerator.instance.nextInt(0, 1);
                     this.postEdgePauseTicks = DefaultRandomGenerator.instance.nextInt(0, 1);
                  }

                  if (!isFullBlock && this.wasOnFullBlock) {
                     this.remainingPostEdgeTicks = this.postEdgePauseTicks;
                  }

                  boolean flag5 = (this.preEdgePredictTicks >= 0 || !this.wasOnFullBlock) && !isFullBlock;
                  this.wasOnFullBlock = isFullBlock;
                  double[] doubles = PlayerUtil.predictPlayerPosition(this.preEdgePredictTicks - 1, mc.player);
                  if (isFullBlock && !mc.world.getBlockState(doubles[0], mc.player.y - 1.0, doubles[2]).getBlock().isOpaque()) {
                     flag5 = true;
                  }

                  if (isFullBlock && this.remainingPostEdgeTicks > 0) {
                     flag5 = true;
                     this.remainingPostEdgeTicks--;
                  }

                  if (mc.crosshairTarget != null && mc.crosshairTarget.type == Type.BLOCK) {
                     boolean flag6 = false;
                     if (flag5 || !this.clickPause.getValue()) {
                        ItemStack currentEquippedItem2 = mc.player.getItemInHand();
                        BlockPos blockPos = mc.crosshairTarget.getPos();
                        Vec3d hitVec = mc.crosshairTarget.facePos;
                        boolean canPlaceBlockAt = PlayerUtil.canPlaceBlockAt(currentEquippedItem2, blockPos, mc.crosshairTarget.face, hitVec);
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
