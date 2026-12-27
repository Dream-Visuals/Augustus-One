package net.augustus.settings.options;

import net.augustus.modules.Module;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SelectableOption;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_26934808;

public enum AutoUsePotionTriggerOption implements SelectableOption {
   SPEED("Speed", C_26934808.f_83121517, true),
   SLOWNESS("Slowness", C_26934808.f_48331901),
   HASTE("Haste", C_26934808.f_17080843),
   MINING_FATIGUE("Mining Fatigue", C_26934808.f_69062312),
   STRENGTH("Strength", C_26934808.f_98619931),
   JUMP_BOOST("Jump Boost", C_26934808.f_92758341),
   NAUSEA("Nausea", C_26934808.f_90408006),
   REGENERATION("Regeneration", C_26934808.f_20427533),
   RESISTANCE("Resistance", C_26934808.f_65877322),
   FIRE_RESISTANCE("Fire Resistance", C_26934808.f_74852733),
   WATER_BREATHING("Water Breathing", C_26934808.f_55289006),
   INVISIBILITY("Invisibility", C_26934808.f_78859641),
   BLINDNESS("Blindness", C_26934808.f_80991810),
   NIGHT_VISION("Night Vision", C_26934808.f_03016022),
   HUNGER("Hunger", C_26934808.f_03016022),
   WEAKNESS("Weakness", C_26934808.f_61859084),
   POISON("Poison", C_26934808.f_28356883),
   WITHER("Wither", C_26934808.f_30018412),
   HEALTH_BOOST("Health Boost", C_26934808.f_12825413),
   ABSORPTION("Absorption", C_26934808.f_81493979),
   SATURATION("Saturation", C_26934808.f_25533531);

   private final String name;
   private final C_26934808 potion;
   private boolean selected;
   private DoubleValue minDurationSetting;

   private AutoUsePotionTriggerOption(String str, C_26934808 potion2) {
      this.name = str;
      this.potion = potion2;
   }

   private AutoUsePotionTriggerOption(String str, C_26934808 potion2, boolean flag) {
      this.name = str;
      this.selected = flag;
      this.potion = potion2;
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

   public static void initSettings(Module module) {
      for (AutoUsePotionTriggerOption option : values()) {
         SettingGroup settingGroup = new SettingGroup(module, option.getName(), true).visibleWhen(option::isSelected);
         option.minDurationSetting = new DoubleValue(module, option.getName() + "Minimum effect duration left in seconds", 5.0, 0.0, 100.0, 0, settingGroup)
            .named("Minimum effect duration left");
      }
   }

   public static C_26934808 getPotion(AutoUsePotionTriggerOption option) {
      return option.potion;
   }

   public static DoubleValue getMinDurationSetting(AutoUsePotionTriggerOption option) {
      return option.minDurationSetting;
   }
}
