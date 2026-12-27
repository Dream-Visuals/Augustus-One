package net.augustus.ui.widgets;

import com.google.common.collect.Lists;
import java.util.List;
import net.augustus.render.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_85125467;

public class GuiTabContainer {
   private int widthRemainder = 0;
   private int x;
   private int selectedTabIndex = 0;
   private final boolean drawBackground;
   private final int y;
   private final List tabButtons;
   private final int width;
   private final List tabPages;
   private final TabLayoutMode layoutMode;

   public GuiTabContainer(int x, int y, int width, int buttonHeight, String[] tabLabels) {
      this(x, y, width, buttonHeight, TabLayoutMode.STATIC, false, createStaticTabPages(tabLabels));
   }

   public int getSelectedTabIndex() {
      return this.selectedTabIndex;
   }

   public void setSelectedTabIndex(int selectedTabIndex) {
      this.selectedTabIndex = selectedTabIndex;
   }

   private static GuiTabPage[] createStaticTabPages(String[] tabLabels) {
      GuiTabPage[] pages = new GuiTabPage[tabLabels.length];

      for (int i = 0; i < tabLabels.length; i++) {
         pages[i] = new StaticLabelTabItem(tabLabels[i]);
      }

      return pages;
   }

   public void selectTabButton(C_85125467 button) {
      this.selectedTabIndex = button.f_92999450;

      for (int i = 0; i < this.tabButtons.size(); i++) {
         ((C_85125467)this.tabButtons.get(i)).f_89460239 = i != this.selectedTabIndex;
      }
   }

   public void drawTabs(int mouseX, int mouseY) {
      this.drawTabsAtX(mouseX, mouseY, 0);
   }

   public GuiTabContainer(int x, int y, int width, String[] tabLabels) {
      this(x, y, width, 20, TabLayoutMode.STATIC, false, createStaticTabPages(tabLabels));
   }

   public TabLayoutMode getLayoutMode() {
      return this.layoutMode;
   }

   public void drawTabsAtX(int mouseX, int mouseY, int overrideX) {
      if (overrideX != 0) {
         this.x = overrideX;
      }

      GuiTabPage activePage = (GuiTabPage)this.tabPages.get(this.selectedTabIndex);
      int index = 0;

      for (Object obj : this.tabButtons) {
         C_85125467 button = (C_85125467)obj;
         if (overrideX != 0) {
            button.f_99054304 = overrideX + this.width / this.tabPages.size() * index;
         }

         button.f_24716782 = this.layoutMode.equals(TabLayoutMode.STATIC) ? this.y : this.y - activePage.getContentHeight();
         button.m_43811351(Minecraft.m_20213497(), mouseX, mouseY);
         index++;
      }

      int contentY = this.layoutMode.equals(TabLayoutMode.STATIC) ? this.y + 22 : this.y + 22 - activePage.getContentHeight();
      if (this.drawBackground) {
         RenderUtil.drawRect(this.x, contentY - 2, this.x + this.width - this.widthRemainder, contentY + activePage.getContentHeight(), Integer.MIN_VALUE);
      }

      activePage.drawContent(this.x, contentY, mouseX, mouseY);
   }

   public void handleMouseClick(int mouseX, int mouseY, int mouseButton) {
      if (mouseButton == 0 || mouseButton == 1) {
         for (Object obj : this.tabButtons) {
            C_85125467 button = (C_85125467)obj;
            if (button.m_07260289(Minecraft.m_20213497(), mouseX, mouseY)) {
               return;
            }
         }
      }
   }

   public GuiTabContainer(int n, int n2, int n3, int n4, TabLayoutMode tabLayoutMode, boolean flag, GuiTabPage[] guiTabPages) {
      this.x = n;
      this.y = n2;
      this.layoutMode = tabLayoutMode;
      this.width = n3;
      this.drawBackground = flag;
      this.tabPages = Lists.newArrayList();
      this.tabButtons = Lists.newArrayList();
      int n5 = this.width / guiTabPages.length;
      this.widthRemainder = this.width - n5 * guiTabPages.length;

      for (int i = 0; i < guiTabPages.length; i++) {
         GuiTabPage guiTabPage = guiTabPages[i];
         this.tabPages.add(guiTabPage);
         C_85125467 button;
         this.tabButtons.add(button = new C_85125467(i, n + n5 * i, n2, n5, n4, guiTabPage.getTitle()));
         button.f_89460239 = i != this.selectedTabIndex;
      }
   }

   public boolean isDrawBackground() {
      return this.drawBackground;
   }

   public int getX() {
      return this.x;
   }

   public int getWidth() {
      return this.width;
   }

   public int getY() {
      return this.y;
   }
}
