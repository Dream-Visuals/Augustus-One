package net.augustus.settings.options;

import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SelectableOption;
import net.augustus.settings.StringValue;
import net.minecraft.unmapped.C_98608386.C_61305662;

public enum DisablerDiggingActionOption implements SelectableOption {
   START_DESTROY_BLOCK("StartDestroyBlock", C_61305662.f_00180718),
   ABORT_DESTROY_BLOCK("AbortDestroyBlock", C_61305662.f_77610326),
   STOP_DESTROY_BLOCK("StopDestroyBlock", C_61305662.f_86491769),
   DROP_ALL_ITEMS("DropAllItems", C_61305662.f_88494245),
   DROP_ITEM("DropItem", C_61305662.f_67971457),
   RELEASE_USE_ITEM("ReleaseUseItem", C_61305662.f_00213045);

   private String name;
   private C_61305662 action;
   private boolean selected;
   private DoubleValue intervalSetting;
   private BooleanValue invertIntervalSetting;
   private BooleanValue alwaysSetting;
   private StringValue cancelConditionSetting;
   private RangeSetting tickRangeSetting;
   private int packetCount = 0;

   private DisablerDiggingActionOption(String str, C_61305662 action2) {
      this.name = str;
      this.action = action2;
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public boolean isSelected() {
      return this.selected;
   }

   @Override
   public void setSelected(boolean flag) {
      this.selected = flag;
   }

   public static String getOptionName(DisablerDiggingActionOption option) {
      return option.name;
   }

   public static DoubleValue setIntervalSetting(DisablerDiggingActionOption option, DoubleValue stringValue) {
      return option.intervalSetting = stringValue;
   }

   public static BooleanValue setInvertIntervalSetting(DisablerDiggingActionOption option, BooleanValue booleanValue) {
      return option.invertIntervalSetting = booleanValue;
   }

   public static BooleanValue setAlwaysSetting(DisablerDiggingActionOption option, BooleanValue booleanValue) {
      return option.alwaysSetting = booleanValue;
   }

   public static RangeSetting setTickRangeSetting(DisablerDiggingActionOption option, RangeSetting rangeSetting) {
      return option.tickRangeSetting = rangeSetting;
   }

   public static StringValue setCancelConditionSetting(DisablerDiggingActionOption option, StringValue booleansSetting) {
      return option.cancelConditionSetting = booleansSetting;
   }

   public static C_61305662 getAction(DisablerDiggingActionOption option) {
      return option.action;
   }

   public static boolean isOptionSelected(DisablerDiggingActionOption option) {
      return option.selected;
   }

   public static int incrementPacketCount(DisablerDiggingActionOption option) {
      return option.packetCount++;
   }

   public static StringValue getCancelConditionSetting(DisablerDiggingActionOption option) {
      return option.cancelConditionSetting;
   }

   public static DoubleValue getIntervalSetting(DisablerDiggingActionOption option) {
      return option.intervalSetting;
   }

   public static BooleanValue getInvertIntervalSetting(DisablerDiggingActionOption option) {
      return option.invertIntervalSetting;
   }

   public static int getPacketCount(DisablerDiggingActionOption option) {
      return option.packetCount;
   }

   public static BooleanValue getAlwaysSetting(DisablerDiggingActionOption option) {
      return option.alwaysSetting;
   }

   public static RangeSetting getTickRangeSetting(DisablerDiggingActionOption option) {
      return option.tickRangeSetting;
   }
}
