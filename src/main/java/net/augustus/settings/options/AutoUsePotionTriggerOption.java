package net.augustus.settings.options;

import net.augustus.modules.Module;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SelectableOption;
import net.augustus.settings.SettingGroup;
import net.minecraft.entity.living.effect.StatusEffect;

public enum AutoUsePotionTriggerOption implements SelectableOption {
   SPEED("Speed", StatusEffect.SPEED, true),
   SLOWNESS("Slowness", StatusEffect.SLOWNESS),
   HASTE("Haste", StatusEffect.HASTE),
   MINING_FATIGUE("Mining Fatigue", StatusEffect.MINING_FATIGUE),
   STRENGTH("Strength", StatusEffect.STRENGTH),
   JUMP_BOOST("Jump Boost", StatusEffect.JUMP_BOOST),
   NAUSEA("Nausea", StatusEffect.NAUSEA),
   REGENERATION("Regeneration", StatusEffect.REGENERATION),
   RESISTANCE("Resistance", StatusEffect.RESISTANCE),
   FIRE_RESISTANCE("Fire Resistance", StatusEffect.FIRE_RESISTANCE),
   WATER_BREATHING("Water Breathing", StatusEffect.WATER_BREATHING),
   INVISIBILITY("Invisibility", StatusEffect.INVISIBILITY),
   BLINDNESS("Blindness", StatusEffect.BLINDNESS),
   NIGHT_VISION("Night Vision", StatusEffect.NIGHTVISION),
   HUNGER("Hunger", StatusEffect.NIGHTVISION),
   WEAKNESS("Weakness", StatusEffect.WEAKNESS),
   POISON("Poison", StatusEffect.POISON),
   WITHER("Wither", StatusEffect.WITHER),
   HEALTH_BOOST("Health Boost", StatusEffect.HEALTH_BOOST),
   ABSORPTION("Absorption", StatusEffect.ABSORPTION),
   SATURATION("Saturation", StatusEffect.SATURATION);

   private final String name;
   private final StatusEffect potion;
   private boolean selected;
   private DoubleValue minDurationSetting;

   AutoUsePotionTriggerOption(String str, StatusEffect potion2) {
      this.name = str;
      this.potion = potion2;
   }

   AutoUsePotionTriggerOption(String str, StatusEffect potion2, boolean flag) {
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

   public static StatusEffect getPotion(AutoUsePotionTriggerOption option) {
      return option.potion;
   }

   public static DoubleValue getMinDurationSetting(AutoUsePotionTriggerOption option) {
      return option.minDurationSetting;
   }
}
