package net.augustus.ui.menu;

import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.render.RenderUtil;
import net.augustus.ui.GuiButtonClickHandler;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.client.gui.screen.menu.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.menu.options.OptionsScreen;
import net.minecraft.client.gui.screen.menu.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;

public class ClassicMainMenuScreen extends AbstractMainMenuScreen {
   private void onClientMenuClick(ButtonWidget button) {
      this.openScreen(new ClientTabContainerScreen(this, 0));
   }

   private void renderMenuBackdrop(ShaderRenderPass shaderRenderPass) {
      if (ClientManagers.moduleManager.clientSettings.roundedButtons.getValue()) {
         RenderUtil.drawRoundedRect(
            this.getCenterX() - 115,
            this.getCenterY() / 2 + 21,
            this.getCenterX() + 115,
            this.getCenterY() / 2 + 154,
            (float)ClientManagers.moduleManager.clientSettings.roundFactor.getValue(),
            1,
            Integer.MIN_VALUE
         );
      } else {
         RenderUtil.drawRect(this.getCenterX() - 115, this.getCenterY() / 2 + 21, this.getCenterX() + 115, this.getCenterY() / 2 + 154, Integer.MIN_VALUE);
      }
   }

   @Override
   public void initContent() {
      super.initContent();
      int n = this.getCenterY() / 2 + 60;
      int n2 = this.getCenterX() - 100;
      int n3 = n + 60;
      String optionsLabel2 = this.optionsLabel;
      this.addButton(n2, n3, 98, 20, optionsLabel2, button -> this.onOptionsClick(button));
      int n6 = this.getCenterX() + 2;
      n3 = n + 60;
      optionsLabel2 = this.quitLabel;
      this.addButton(n6, n3, 98, 20, optionsLabel2, button2 -> this.minecraft.stop());
      n3 = this.getCenterX() - 100;
      int n9 = n - 24;
      String singleplayerLabel2 = this.singleplayerLabel;
      GuiButtonClickHandler guiButtonClickHandler3 = button3 -> this.openScreen(new SelectWorldScreen(this));
      this.addButton(n3, n9, 200, 20, singleplayerLabel2, guiButtonClickHandler3);
      int n12 = this.getCenterX() - 100;
      optionsLabel2 = this.multiplayerLabel;
      this.addButton(n12, n, 200, 20, optionsLabel2, button4 -> this.onMultiplayerClick(button4));
      int n14 = this.getCenterX() - 100;
      n3 = n + 24;
      optionsLabel2 = Augustus.getInstance().getName();
      this.addButton(n14, n3, 200, 20, optionsLabel2, button5 -> this.onClientMenuClick(button5));
   }

   private void onMultiplayerClick(ButtonWidget button) {
      this.openScreen(new MultiplayerScreen(this));
   }

   @Override
   public void drawContent(int n, int n2, float f) {
      BlurShadowManager.enableBlurOnce();
      BlurShadowManager.enableNormalPassOnce();
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderMenuBackdrop(shaderRenderPass));
      super.drawContent(n, n2, f);
      GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.drawCenteredScaledString(
         Augustus.getInstance().getName(), this.getCenterX() / 5.0F, ((this.getCenterY() / 2.0F - 24.0F) / 5.0F - 3.0F) / 2.0F + 3.0F, 5.0F
      );
   }

   private void onOptionsClick(ButtonWidget button) {
      this.openScreen(new OptionsScreen(this, this.minecraft.options));
   }
}
