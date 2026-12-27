package net.augustus.ui.menu;

import net.augustus.Augustus;
import net.augustus.ui.TabbedMenuScreen;
import net.minecraft.unmapped.C_85740840;

public class ClientTabContainerScreen extends TabbedMenuScreen {
   public ClientTabContainerScreen(C_85740840 screen, int initialTabIndex) {
      super(Augustus.getInstance().getClientTabManager().getTabs(), screen, initialTabIndex);
   }
}
