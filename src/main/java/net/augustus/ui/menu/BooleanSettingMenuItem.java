package net.augustus.ui.menu;

import java.util.function.Supplier;
import net.augustus.settings.BooleanValue;
import net.augustus.ui.sidebar.BooleanSidebarItem;

public class BooleanSettingMenuItem extends BooleanSidebarItem {
   public BooleanSettingMenuItem(String str, BooleanValue booleanValue) {
      super(str, () -> booleanValue.getValue(), obj -> booleanValue.setValue((Boolean)obj));
      Supplier supplier = () -> booleanValue.getValue();
   }
}
