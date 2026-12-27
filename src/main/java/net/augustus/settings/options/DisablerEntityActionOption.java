package net.augustus.settings.options;

import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SelectableOption;
import net.augustus.settings.StringValue;
import net.minecraft.unmapped.C_39385348.C_47412649;

public enum DisablerEntityActionOption implements SelectableOption {
   START_SPRINT("StartSprint", C_47412649.f_67198469),
   STOP_SPRINT("StopSprint", C_47412649.f_88255035),
   START_SNEAKING("StartSneaking", C_47412649.f_38620522),
   STOP_SNEAKING("StopSneaking", C_47412649.f_34422704),
   STOP_SLEEPING("StopSleeping", C_47412649.f_39953616),
   RIDING_JUMP("RidingJump", C_47412649.f_65031960),
   OPEN_INVENTORY("OpenInventory", C_47412649.f_22390495);

   private String name;
   private C_47412649 action;
   private boolean selected;
   private DoubleValue intervalSetting;
   private BooleanValue invertIntervalSetting;
   private BooleanValue alwaysSetting;
   private StringValue cancelConditionSetting;
   private RangeSetting tickRangeSetting;
   private int packetCount = 0;

   private DisablerEntityActionOption(String str, C_47412649 action2) {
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

   public static String getOptionName(DisablerEntityActionOption option) {
      return option.name;
   }

   public static DoubleValue setIntervalSetting(DisablerEntityActionOption option, DoubleValue stringValue) {
      return option.intervalSetting = stringValue;
   }

   public static BooleanValue setInvertIntervalSetting(DisablerEntityActionOption option, BooleanValue booleanValue) {
      return option.invertIntervalSetting = booleanValue;
   }

   public static BooleanValue setAlwaysSetting(DisablerEntityActionOption option, BooleanValue booleanValue) {
      return option.alwaysSetting = booleanValue;
   }

   public static RangeSetting setTickRangeSetting(DisablerEntityActionOption option, RangeSetting rangeSetting) {
      return option.tickRangeSetting = rangeSetting;
   }

   public static StringValue setCancelConditionSetting(DisablerEntityActionOption option, StringValue booleansSetting) {
      return option.cancelConditionSetting = booleansSetting;
   }

   public static C_47412649 getAction(DisablerEntityActionOption option) {
      return option.action;
   }

   public static boolean isOptionSelected(DisablerEntityActionOption option) {
      return option.selected;
   }

   public static int incrementPacketCount(DisablerEntityActionOption option) {
      return option.packetCount++;
   }

   public static StringValue getCancelConditionSetting(DisablerEntityActionOption option) {
      return option.cancelConditionSetting;
   }

   public static DoubleValue getIntervalSetting(DisablerEntityActionOption option) {
      return option.intervalSetting;
   }

   public static BooleanValue getInvertIntervalSetting(DisablerEntityActionOption option) {
      return option.invertIntervalSetting;
   }

   public static int getPacketCount(DisablerEntityActionOption option) {
      return option.packetCount;
   }

   public static BooleanValue getAlwaysSetting(DisablerEntityActionOption option) {
      return option.alwaysSetting;
   }

   public static RangeSetting getTickRangeSetting(DisablerEntityActionOption option) {
      return option.tickRangeSetting;
   }
}
