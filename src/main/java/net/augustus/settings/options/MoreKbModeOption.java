package net.augustus.settings.options;

import net.augustus.modules.Module;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SelectableOption;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.UnaryFunction;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_39385348;
import net.minecraft.unmapped.C_39385348.C_47412649;

public enum MoreKbModeOption implements SelectableOption {
   S_TAP("STap", obj -> {
      MC.mc.f_28396371.sprintResetSTap = true;
      return false;
   }),
   LEGIT_SNEAK("LegitSneak", obj -> {
      if ((Boolean)obj) {
         MC.mc.f_28396371.sprintResetWTap = true;
      }

      return false;
   }),
   LEGIT("Legit", true, obj -> {
      MC.mc.f_28396371.sprintResetWTap = true;
      return false;
   }),
   LEGIT_FAST("LegitFast", obj -> {
      MC.mc.f_28396371.sprintResetSilent = true;
      return false;
   }),
   FAST("Fast", obj -> {
      MC.mc.f_28396371.setForceStopSprint(true);
      return false;
   }),
   LESS_PACKET("LessPacket", obj -> {
      if (MC.mc.f_28396371.m_27780286()) {
         MC.mc.f_28396371.m_48388745(false);
      }

      MC.mc.f_28396371.f_92520382.m_43500316(new C_39385348(MC.mc.f_28396371, C_47412649.f_67198469));
      MC.mc.f_28396371.setServerSprintState(true);
      return true;
   }),
   PACKET("Packet", obj -> {
      MC.mc.f_28396371.f_92520382.m_43500316(new C_39385348(MC.mc.f_28396371, C_47412649.f_88255035));
      MC.mc.f_28396371.f_92520382.m_43500316(new C_39385348(MC.mc.f_28396371, C_47412649.f_67198469));
      MC.mc.f_28396371.setServerSprintState(true);
      return true;
   }),
   DOUBLE_PACKET("DoublePacket", obj -> {
      MC.mc.f_28396371.f_92520382.m_43500316(new C_39385348(MC.mc.f_28396371, C_47412649.f_88255035));
      MC.mc.f_28396371.f_92520382.m_43500316(new C_39385348(MC.mc.f_28396371, C_47412649.f_67198469));
      MC.mc.f_28396371.f_92520382.m_43500316(new C_39385348(MC.mc.f_28396371, C_47412649.f_88255035));
      MC.mc.f_28396371.f_92520382.m_43500316(new C_39385348(MC.mc.f_28396371, C_47412649.f_67198469));
      MC.mc.f_28396371.setServerSprintState(true);
      return true;
   }),
   ONE("One", obj -> {
      MC.mc.f_28396371.setServerSprintState(false);
      return false;
   });

   private final String name;
   private boolean selected = false;
   private SettingGroup settingsGroup;
   private DoubleValue chanceSetting;
   private UnaryFunction sprintResetAction;

   private MoreKbModeOption(String str, UnaryFunction unaryFunction) {
      this.name = str;
      this.sprintResetAction = unaryFunction;
   }

   private MoreKbModeOption(String str, boolean flag, UnaryFunction unaryFunction) {
      this.name = str;
      this.selected = flag;
      this.sprintResetAction = unaryFunction;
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

   private void initSettings(Module module, SettingGroup doubleValue) {
      this.settingsGroup = new SettingGroup(module, this.name + "Settings", true, doubleValue).visibleWhen(this::isSelected);
      this.chanceSetting = new DoubleValue(module, this.name + "Chance", 100.0, 0.0, 100.0, 0, this.settingsGroup).named("Chance");
   }

   public static void initOptionSettings(MoreKbModeOption moreKbModeOption, Module module, SettingGroup doubleValue) {
      moreKbModeOption.initSettings(module, doubleValue);
   }

   public static SettingGroup getSettingsGroup(MoreKbModeOption moreKbModeOption) {
      return moreKbModeOption.settingsGroup;
   }

   public static UnaryFunction getSprintResetAction(MoreKbModeOption moreKbModeOption) {
      return moreKbModeOption.sprintResetAction;
   }

   public static DoubleValue getChanceSetting(MoreKbModeOption moreKbModeOption) {
      return moreKbModeOption.chanceSetting;
   }
}
