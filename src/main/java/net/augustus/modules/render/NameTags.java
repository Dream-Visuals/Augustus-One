package net.augustus.modules.render;

import java.awt.Color;
import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import net.augustus.font.FontManager;
import net.augustus.font.FormattedUnicodeFontRenderer;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.ActionSetting;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.utils.file.ClientFileUtil;
import net.augustus.utils.player.PlayerUtil;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_76536438;

public class NameTags extends Module {
   public final StringValue mode = new StringValue(this, "Mode", "Custom", new String[]{"None", "Vanilla", "Custom"});
   public final DoubleValue scale = new DoubleValue(this, "Scale", 1.2, 0.0, 3.0, 2).visibleWhen(() -> this.isScaleVisible());
   public final DoubleValue height = new DoubleValue(this, "Height", 0.0, -3.0, 3.0, 2).visibleWhen(() -> this.isHeightVisible());
   public final BooleanValue outline = (BooleanValue)new BooleanValue(this, "Outline", true).withVisibility(() -> this.isOutlineVisible());
   public final BooleanValue armor = (BooleanValue)new BooleanValue(this, "Armor", false).withVisibility(() -> this.isArmorVisible());
   public final BooleanValue armorDurability = (BooleanValue)new BooleanValue(this, "ArmorDurability", false)
      .withVisibility(() -> this.isArmorDurabilityVisible());
   public final BooleanValue armorEnchantments = (BooleanValue)new BooleanValue(this, "ArmorEnchantments", false)
      .withVisibility(() -> this.isArmorEnchantmentsVisible());
   public final BooleanValue potionEffects = new BooleanValue(this, "PotionEffects", false);
   public final BooleanValue showExtraServerNametag = new BooleanValue(this, "ShowExtraServerNametag", false);
   public final StringValue healthMode = (StringValue)new StringValue(this, "HealthMode", "None", new String[]{"None", "Entity", "TabList", "NameTags"})
      .withVisibility(() -> this.isHealthModeVisible());
   public final BooleanValue ping = new BooleanValue(this, "Ping", false);
   public final BooleanValue throughWalls = new BooleanValue(this, "ThroughWalls", true);
   public final BooleanValue ignoreTeammates = new BooleanValue(this, "IgnoreTeammates", false);
   public final BooleanValue myself = new BooleanValue(this, "Myself", true);
   public final BooleanValue armorStands = new BooleanValue(this, "ArmorStands", false);
   public final BooleanValue invisible = new BooleanValue(this, "Invisible", true);
   public final BooleanValue invisibleTeam = new BooleanValue(this, "InvisibleTeam", true);
   public final BooleanValue transparent = new BooleanValue(this, "Transparent", false);
   public final BooleanValue shadow = new BooleanValue(this, "Shadow", true);
   public final BooleanValue shadowFont;
   public final BooleanValue blur;
   public final StringValue font;
   public final ActionSetting openCustomFontFolder;
   public final DoubleValue maximumRenderDistance;
   public HashMap enchantmentAbbreviations;
   public FormattedUnicodeFontRenderer customFontRenderer;

   public NameTags() {
      super("NameTags", "Namensschilder", new Color(21, 35, 81), Categorys.RENDER);
      BooleanValue booleanValue5 = new BooleanValue(this, "ShadowFont", true);
      SettingVisibilityCondition condition8 = () -> this.shadow.getValue() && this.transparent.getValue();
      this.shadowFont = (BooleanValue)booleanValue5.withVisibility(condition8);
      this.blur = (BooleanValue)new BooleanValue(this, "Blur", true).withVisibility(() -> this.isBlurVisible());
      this.font = (StringValue)((StringValue)new StringValue(this, "Font", "Minecraft", new String[]{"Minecraft"})
            .withChangeListener(() -> this.updateSelectedFont()))
         .withVisibility(() -> this.isFontVisible());
      this.openCustomFontFolder = new ActionSetting(this, "Open custom font folder", () -> openCustomFontFolder());
      this.maximumRenderDistance = new DoubleValue(this, "MaximumRenderDistance", 500.0, 0.0, 500.0, 0);
      this.enchantmentAbbreviations = new HashMap();
   }

   @Override
   public void onEnable() {
      int[] ints = new int[]{
         C_24720596.f_88357557.f_24269289,
         C_24720596.f_73649798.f_24269289,
         C_24720596.f_37266794.f_24269289,
         C_24720596.f_91803515.f_24269289,
         C_24720596.f_08820866.f_24269289,
         C_24720596.f_37018649.f_24269289,
         C_24720596.f_92040376.f_24269289,
         C_24720596.f_56779549.f_24269289,
         C_24720596.f_67989039.f_24269289,
         C_24720596.f_06138247.f_24269289,
         C_24720596.f_30727397.f_24269289
      };
      this.enchantmentAbbreviations.clear();

      for (int n : ints) {
         String str = C_76536438.m_79832914(C_24720596.m_66456092(n).m_27822537());

         for (int i = 1; i <= str.length(); i++) {
            String str2 = str.substring(0, i).toLowerCase();
            if (!this.enchantmentAbbreviations.containsValue(str2)) {
               this.enchantmentAbbreviations.put(n, str2);
               break;
            }
         }
      }

      FontManager.reloadCustomFonts();
      this.refreshAvailableFonts();
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
   }

   public float getPlayerHealth(C_40996800 player) {
      return PlayerUtil.getPlayerHealthByMode(this.healthMode, player);
   }

   public int getPlayerPing(C_23527099 clientPlayer) {
      return clientPlayer.m_96591750() == null ? -1 : clientPlayer.m_96591750().m_77971615();
   }

   private void refreshAvailableFonts() {
      HashSet set = new HashSet<>(Arrays.asList(this.font.getOptions()));
      set.addAll(new java.util.ArrayList(FontManager.customDynamicFonts.keySet()));
      java.util.ArrayList<String> list2 = new java.util.ArrayList(set);
      Collections.sort(list2);
      this.font.setOptions(list2.toArray(new String[0]));
      this.customFontRenderer = (FormattedUnicodeFontRenderer)FontManager.customFormattedFonts.get(this.font.getSelectedValue());
   }

   private void updateSelectedFont() {
      this.customFontRenderer = (FormattedUnicodeFontRenderer)FontManager.customFormattedFonts.get(this.font.getSelectedValue());
   }

   public boolean isRenderableEntity(C_42232651 entity) {
      return entity instanceof C_40996800 || this.armorStands.getValue() && entity instanceof C_32974152;
   }

   private static void openCustomFontFolder() {
      ClientFileUtil.openFolder(FontManager.CLIENT_DATA_DIR + File.separator + "fonts");
   }

   private boolean isFontVisible() {
      return this.mode.getSelectedValue().equals("Custom");
   }

   private boolean isBlurVisible() {
      return this.mode.getSelectedValue().equals("Custom");
   }

   private boolean isHealthModeVisible() {
      return !this.mode.getSelectedValue().equals("None");
   }

   private boolean isArmorEnchantmentsVisible() {
      return this.armor.isVisible() && this.armor.getValue();
   }

   private boolean isArmorDurabilityVisible() {
      return this.armor.isVisible() && this.armor.getValue();
   }

   private boolean isArmorVisible() {
      return !this.mode.getSelectedValue().equals("None");
   }

   private boolean isOutlineVisible() {
      return this.mode.getSelectedValue().equals("Custom");
   }

   private boolean isHeightVisible() {
      return !this.mode.getSelectedValue().equals("None");
   }

   private boolean isScaleVisible() {
      return !this.mode.getSelectedValue().equals("None");
   }
}
