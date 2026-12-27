package net.augustus.settings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import net.augustus.modules.Module;
import net.augustus.settings.options.WeaponFilterOption;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_85721786;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_90405103;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;

public class WeaponFilterSettings extends SettingComposite {
   private WeaponFilterOption rodsOption;
   private WeaponFilterOption swordsOption;
   private WeaponFilterOption fistsOption;
   private WeaponFilterOption sticksOption;
   private WeaponFilterOption axesOption;
   private WeaponFilterOption restOption;

   public void setOptionEnabled(String str, boolean flag) {
      switch (str) {
         case "Swords":
            this.swordsOption.setSelected(flag);
            break;
         case "Axes":
            this.axesOption.setSelected(flag);
            break;
         case "Sticks":
            this.sticksOption.setSelected(flag);
            break;
         case "Rods":
            this.rodsOption.setSelected(flag);
            break;
         case "Fists":
            this.fistsOption.setSelected(flag);
            break;
         case "Rest":
            this.restOption.setSelected(flag);
      }
   }

   public WeaponFilterSettings(Module module, SettingGroup doubleValue) {
      this.initOptions(module, "Weapons", doubleValue);
   }

   public WeaponFilterSettings(Module module) {
      this.initOptions(module, "Weapons", (SettingGroup)null);
   }

   public WeaponFilterSettings(Module module, String str) {
      this.initOptions(module, str, (SettingGroup)null);
   }

   public boolean isItemAllowed(C_88708284 stack) {
      if (stack == null) {
         return this.fistsOption.isSelected();
      } else {
         C_98888256 item = stack.m_23235460();
         if (item instanceof C_64104387) {
            return this.swordsOption.isSelected();
         } else if (item instanceof C_85721786) {
            return this.axesOption.isSelected();
         } else if (item.equals(C_97448347.f_62555155)) {
            return this.sticksOption.isSelected();
         } else {
            return item instanceof C_90405103 ? this.rodsOption.isSelected() : this.restOption.isSelected();
         }
      }
   }

   public boolean isHeldItemAllowed() {
      return this.isItemAllowed(Minecraft.m_20213497().f_28396371.m_01577449());
   }

   public WeaponFilterSettings(Module module, String str, SettingGroup doubleValue) {
      this.initOptions(module, str, doubleValue);
   }

   private void initOptions(Module module, String str, SettingGroup doubleValue) {
      ArrayList<WeaponFilterOption> list = new ArrayList();
      list.add(this.swordsOption = new WeaponFilterOption("Swords"));
      list.add(this.axesOption = new WeaponFilterOption("Axes"));
      list.add(this.sticksOption = new WeaponFilterOption("Sticks"));
      list.add(this.rodsOption = new WeaponFilterOption("Rods"));
      list.add(this.fistsOption = new WeaponFilterOption("Fists"));
      list.add(this.restOption = new WeaponFilterOption("Rest"));
      WeaponFilterOption[] weaponFilterOptions = list.toArray(new WeaponFilterOption[0]);
      Arrays.sort(weaponFilterOptions, Comparator.comparing(WeaponFilterOption::getName));
      if (doubleValue == null) {
         MultiOptionSetting multiOptionSetting2 = new MultiOptionSetting(module, str, weaponFilterOptions).named(str);
         this.registerNamedSetting("", multiOptionSetting2);
      } else {
         MultiOptionSetting multiOptionSetting4 = new MultiOptionSetting(module, str, weaponFilterOptions, doubleValue).named(str);
         this.registerNamedSetting("", multiOptionSetting4);
      }
   }
}
