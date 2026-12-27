package net.augustus.settings.options;

import net.augustus.clickgui.ClickGuiScreen;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.SelectableOption;
import net.augustus.utils.UnaryFunction;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.game.inventory.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.game.inventory.SurvivalInventoryScreen;
import net.minecraft.client.gui.screen.menu.GameMenuScreen;

public enum CustomGuiBgScreenOption implements SelectableOption {
   CLICK_GUI("ClickGui", true, obj -> isClickGuiScreen((Screen)obj)),
   INVENTORY("Inventory", true, obj -> isInventoryScreen((Screen)obj)),
   ESCAPE_MENU("EscapeMenu", true, obj -> isEscapeMenuScreen((Screen)obj)),
   OTHER_MENUS("OtherMenus", true, obj -> isOtherMenuScreen((Screen)obj));

   private final String name;
   private boolean selected;
   private final UnaryFunction screenMatcher;
   private ColorSetting backgroundColorSetting;
   private BooleanValue blurSetting;

   CustomGuiBgScreenOption(String str, boolean flag, UnaryFunction unaryFunction) {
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

   private static Boolean isOtherMenuScreen(Screen screen) {
      return !(Boolean)CLICK_GUI.screenMatcher.apply(screen)
         || !(Boolean)INVENTORY.screenMatcher.apply(screen)
         || !(Boolean)ESCAPE_MENU.screenMatcher.apply(screen);
   }

   private static Boolean isEscapeMenuScreen(Screen screen) {
      return screen instanceof GameMenuScreen;
   }

   private static Boolean isInventoryScreen(Screen screen) {
      return screen instanceof SurvivalInventoryScreen || screen instanceof CreativeInventoryScreen;
   }

   private static Boolean isClickGuiScreen(Screen screen) {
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
