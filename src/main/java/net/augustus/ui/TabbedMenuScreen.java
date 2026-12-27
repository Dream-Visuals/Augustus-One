package net.augustus.ui;

import java.io.IOException;
import java.util.List;
import net.augustus.modules.misc.ClientSettings;
import net.augustus.render.RenderUtil;
import net.augustus.ui.menu.ClientMenuTab;
import net.augustus.utils.render.BlurShadowManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.Window;
import net.minecraft.text.Formatting;
import org.lwjgl.opengl.GL11;

public class TabbedMenuScreen extends AugustusGuiScreen {
   public static final int TAB_BUTTON_HEIGHT = 20;
   private final List tabs;
   public static final int HEADER_HEIGHT = 52;
   public static final int TAB_SPACING = 4;
   public static final int SIDEBAR_WIDTH = 102;
   private int selectedTabIndex;

   private void onTabSelected(ClientMenuTab clientMenuTab, ButtonWidget button) {
      this.selectedTabIndex = this.getTabs().indexOf(clientMenuTab);
      ClientMenuTab selectedTab = this.getSelectedTab();
      int height2 = this.height;
      int width2 = this.width;
      selectedTab.resize(this.minecraft, width2, height2);
   }

   @Override
   public void handleKeyboard() throws IOException {
      super.handleKeyboard();
      if (this.getSelectedTab() != null) {
         this.getSelectedTab().handleKeyboard();
      }
   }

   public List getTabs() {
      return this.tabs;
   }

   public TabbedMenuScreen(List list, Screen screen, int n) {
      super(screen);
      this.selectedTabIndex = n;
      this.setParentScreen(screen);
      this.tabs = list;

      for (ClientMenuTab clientMenuTab : (Iterable<ClientMenuTab>)(Iterable)this.tabs) {
         if (this.shouldHideTab(clientMenuTab)) {
            list.remove(clientMenuTab);
         }
      }

      this.disableDefaultBackground();
   }

   public boolean shouldHideTab(ClientMenuTab clientMenuTab) {
      return false;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.getSelectedTab() != null) {
         this.getSelectedTab().tick();
      }
   }

   @Override
   public void removed() {
      super.removed();
      if (this.getSelectedTab() != null) {
         this.getSelectedTab().removed();
      }
   }

   @Override
   public void initContent() {
      super.initContent();
      NO_TOGGLE_SCREENS.add(this);
      int n = 0;

      for (ClientMenuTab clientMenuTab : (Iterable<ClientMenuTab>)(Iterable)this.getTabs()) {
         this.addButton(5, 52 + n * 24, 90, 20, clientMenuTab.getTabTitle(), button -> this.onTabSelected(clientMenuTab, button));
         n++;
      }

      this.getSelectedTab().init(Minecraft.getInstance(), this.width, this.height);
   }

   @Override
   public void resize(Minecraft mc2, int n, int n2) {
      super.resize(mc2, n, n2);
      if (this.getSelectedTab() != null) {
         this.getSelectedTab().resize(mc2, n, n2);
      }
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      this.getSelectedTab().disableDefaultBackground();
      this.getSelectedTab().render(mouseX, mouseY, partialTicks);
      BlurShadowManager.flushRenderQueues(new Window(this.minecraft), true);
      BlurShadowManager.enableOneShotPass(true, false);
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> {
         RenderUtil.drawRect(0, 50, 100, this.height, Integer.MIN_VALUE);
         RenderUtil.drawRect(0, 0, this.width, 50, Integer.MIN_VALUE);
      });
      super.render(mouseX, mouseY, partialTicks);
      GL11.glPushMatrix();
      GL11.glTranslatef(51.0F, 0.0F, 0.0F);
      String str = Formatting.RED + this.getSelectedTab().getTabTitle();
      float f = this.width / 4.0F;
      float f2 = 2.0F;
      this.drawCenteredScaledString(str, f, 8.0F, f2);
      GL11.glPopMatrix();
      ClientSettings.renderMainMenuAccountInfo();
      String statusText = ClientMenuTab.getStatusText(this.getSelectedTab());
      if (statusText != null) {
         float f5 = (102 + this.width) / 2.0F;
         int rgb = ClientMenuTab.getStatusColor(this.getSelectedTab()).getRGB();
         this.drawCenteredString(statusText, f5, 38.0F, rgb);
      }
   }

   public ClientMenuTab getSelectedTab() {
      return (ClientMenuTab)this.getTabs().get(this.selectedTabIndex);
   }

   @Override
   public void handleMouse() throws IOException {
      super.handleMouse();
      if (this.getSelectedTab() != null) {
         this.getSelectedTab().handleMouse();
      }
   }
}
