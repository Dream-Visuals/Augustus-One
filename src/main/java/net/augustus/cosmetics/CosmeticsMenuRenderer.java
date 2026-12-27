package net.augustus.cosmetics;

import net.augustus.cosmetics.ui.CosmeticsMenuTab;
import net.augustus.cosmetics.ui.CosmeticsWidgetList;

public interface CosmeticsMenuRenderer {
   void drawListScrollbar(CosmeticsWidgetList var1);

   void drawRoundedRect(int var1, int var2, int var3, int var4, int var5, int var6);

   void drawGridScrollbar();

   default void drawTooltip(String[] strings) {
   }

   void drawBackground();

   void setPopupOverlay(boolean var1, float var2);

   void drawTab(int var1, boolean var2, boolean var3, CosmeticsMenuTab var4);
}
