package net.augustus.settings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import net.augustus.modules.Module;
import net.augustus.settings.options.WeaponFilterOption;
import net.minecraft.client.Minecraft;
import net.minecraft.item.AxeItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;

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

   public boolean isItemAllowed(ItemStack stack) {
      if (stack == null) {
         return this.fistsOption.isSelected();
      } else {
         Item item = stack.getItem();
         if (item instanceof SwordItem) {
            return this.swordsOption.isSelected();
         } else if (item instanceof AxeItem) {
            return this.axesOption.isSelected();
         } else if (item.equals(Items.STICK)) {
            return this.sticksOption.isSelected();
         } else {
            return item instanceof FishingRodItem ? this.rodsOption.isSelected() : this.restOption.isSelected();
         }
      }
   }

   public boolean isHeldItemAllowed() {
      return this.isItemAllowed(Minecraft.getInstance().player.getItemInHand());
   }

   public WeaponFilterSettings(Module module, String str, SettingGroup doubleValue) {
      this.initOptions(module, str, doubleValue);
   }

   private void initOptions(Module module, String str, SettingGroup doubleValue) {
      ArrayList list = new ArrayList();
      list.add(this.swordsOption = new WeaponFilterOption("Swords"));
      list.add(this.axesOption = new WeaponFilterOption("Axes"));
      list.add(this.sticksOption = new WeaponFilterOption("Sticks"));
      list.add(this.rodsOption = new WeaponFilterOption("Rods"));
      list.add(this.fistsOption = new WeaponFilterOption("Fists"));
      list.add(this.restOption = new WeaponFilterOption("Rest"));
      WeaponFilterOption[] weaponFilterOptions = (WeaponFilterOption[])list.toArray(new WeaponFilterOption[0]);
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
