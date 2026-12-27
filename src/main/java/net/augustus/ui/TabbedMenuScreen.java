package net.augustus.ui;

import fr.augustusfabric.added.ScreenStatics;
import java.io.IOException;
import java.util.List;
import net.augustus.modules.misc.ClientSettings;
import net.augustus.render.RenderUtil;
import net.augustus.ui.menu.ClientMenuTab;
import net.augustus.utils.render.BlurShadowManager;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.opengl.GL11;

public class TabbedMenuScreen extends AugustusGuiScreen {
   public static final int TAB_BUTTON_HEIGHT = 20;
   private final List<ClientMenuTab> tabs;
   public static final int HEADER_HEIGHT = 52;
   public static final int TAB_SPACING = 4;
   public static final int SIDEBAR_WIDTH = 102;
   private int selectedTabIndex;

   private void onTabSelected(ClientMenuTab clientMenuTab, C_85125467 button) {
      this.selectedTabIndex = this.getTabs().indexOf(clientMenuTab);
      ClientMenuTab selectedTab = this.getSelectedTab();
      int height2 = this.f_07021018;
      int width2 = this.f_05230747;
      selectedTab.m_95528742(this.f_78495264, width2, height2);
   }

   public void m_81260096() {
      super.m_81260096();
      if (this.getSelectedTab() != null) {
         this.getSelectedTab().m_81260096();
      }
   }

   public List<ClientMenuTab> getTabs() {
      return this.tabs;
   }

   public TabbedMenuScreen(List list, C_85740840 screen, int n) {
      super(screen);
      this.selectedTabIndex = n;
      this.setParentScreen(screen);
      this.tabs = list;

      for (ClientMenuTab clientMenuTab : this.tabs) {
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
   public void m_53520780() {
      super.m_53520780();
      if (this.getSelectedTab() != null) {
         this.getSelectedTab().m_53520780();
      }
   }

   public void m_47002234() {
      super.m_47002234();
      if (this.getSelectedTab() != null) {
         this.getSelectedTab().m_47002234();
      }
   }

   @Override
   public void initContent() {
      super.initContent();
      ScreenStatics.NO_TOGGLE_SCREENS.add(this);
      int n = 0;

      for (ClientMenuTab clientMenuTab : this.getTabs()) {
         this.addButton(5, 52 + n * 24, 90, 20, clientMenuTab.getTabTitle(), button -> this.onTabSelected(clientMenuTab, button));
         n++;
      }

      this.getSelectedTab().m_55923303(Minecraft.m_20213497(), this.f_05230747, this.f_07021018);
   }

   @Override
   public void m_95528742(Minecraft mc2, int n, int n2) {
      super.m_95528742(mc2, n, n2);
      if (this.getSelectedTab() != null) {
         this.getSelectedTab().m_95528742(mc2, n, n2);
      }
   }

   @Override
   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      this.m_34695786();
      this.getSelectedTab().disableDefaultBackground();
      this.getSelectedTab().m_93956703(mouseX, mouseY, partialTicks);
      BlurShadowManager.flushRenderQueues(new C_43718703(this.f_78495264), true);
      BlurShadowManager.enableOneShotPass(true, false);
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> {
         RenderUtil.drawRect(0, 50, 100, this.f_07021018, Integer.MIN_VALUE);
         RenderUtil.drawRect(0, 0, this.f_05230747, 50, Integer.MIN_VALUE);
      });
      super.m_93956703(mouseX, mouseY, partialTicks);
      GL11.glPushMatrix();
      GL11.glTranslatef(51.0F, 0.0F, 0.0F);
      String str = C_49122968.f_40250287 + this.getSelectedTab().getTabTitle();
      float f = this.f_05230747 / 4.0F;
      float f2 = 2.0F;
      this.drawCenteredScaledString(str, f, 8.0F, f2);
      GL11.glPopMatrix();
      ClientSettings.renderMainMenuAccountInfo();
      String statusText = ClientMenuTab.getStatusText(this.getSelectedTab());
      if (statusText != null) {
         float f5 = (102 + this.f_05230747) / 2.0F;
         int rgb = ClientMenuTab.getStatusColor(this.getSelectedTab()).getRGB();
         this.drawCenteredString(statusText, f5, 38.0F, rgb);
      }
   }

   public ClientMenuTab getSelectedTab() {
      return (ClientMenuTab)this.getTabs().get(this.selectedTabIndex);
   }

   public void m_29921564() {
      super.m_29921564();
      if (this.getSelectedTab() != null) {
         this.getSelectedTab().m_29921564();
      }
   }
}
