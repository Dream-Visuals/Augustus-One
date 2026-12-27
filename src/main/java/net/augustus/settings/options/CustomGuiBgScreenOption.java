package net.augustus.settings.options;

import net.augustus.clickgui.ClickGuiScreen;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.SelectableOption;
import net.augustus.utils.UnaryFunction;
import net.minecraft.unmapped.C_55401126;
import net.minecraft.unmapped.C_70699216;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;

public enum CustomGuiBgScreenOption implements SelectableOption {
   CLICK_GUI("ClickGui", true, obj -> isClickGuiScreen((C_85740840)obj)),
   INVENTORY("Inventory", true, obj -> isInventoryScreen((C_85740840)obj)),
   ESCAPE_MENU("EscapeMenu", true, obj -> isEscapeMenuScreen((C_85740840)obj)),
   OTHER_MENUS("OtherMenus", true, obj -> isOtherMenuScreen((C_85740840)obj));

   private final String name;
   private boolean selected;
   private final UnaryFunction screenMatcher;
   private ColorSetting backgroundColorSetting;
   private BooleanValue blurSetting;

   private CustomGuiBgScreenOption(String str, boolean flag, UnaryFunction unaryFunction) {
      this.name = str;
      this.selected = flag;
      this.screenMatcher = unaryFunction;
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

   private static Boolean isOtherMenuScreen(C_85740840 screen) {
      return !(Boolean)CLICK_GUI.screenMatcher.apply(screen)
         || !(Boolean)INVENTORY.screenMatcher.apply(screen)
         || !(Boolean)ESCAPE_MENU.screenMatcher.apply(screen);
   }

   private static Boolean isEscapeMenuScreen(C_85740840 screen) {
      return screen instanceof C_55401126;
   }

   private static Boolean isInventoryScreen(C_85740840 screen) {
      return screen instanceof C_85589673 || screen instanceof C_70699216;
   }

   private static Boolean isClickGuiScreen(C_85740840 screen) {
      return screen instanceof ClickGuiScreen;
   }

   public static ColorSetting setBackgroundColorSetting(CustomGuiBgScreenOption customGuiBgScreenOption, ColorSetting colorSetting) {
      return customGuiBgScreenOption.backgroundColorSetting = colorSetting;
   }

   public static BooleanValue setBlurSetting(CustomGuiBgScreenOption customGuiBgScreenOption, BooleanValue booleanValue) {
      return customGuiBgScreenOption.blurSetting = booleanValue;
   }

   public static UnaryFunction getScreenMatcher(CustomGuiBgScreenOption customGuiBgScreenOption) {
      return customGuiBgScreenOption.screenMatcher;
   }

   public static BooleanValue getBlurSetting(CustomGuiBgScreenOption customGuiBgScreenOption) {
      return customGuiBgScreenOption.blurSetting;
   }

   public static ColorSetting getBackgroundColorSetting(CustomGuiBgScreenOption customGuiBgScreenOption) {
      return customGuiBgScreenOption.backgroundColorSetting;
   }
}
