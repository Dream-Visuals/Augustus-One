package net.augustus.clickgui;

import fr.augustusfabric.added.ScreenStatics;
import java.awt.Color;
import java.io.IOException;
import net.augustus.ClientManagers;
import net.augustus.clickgui.components.TextFieldComponent;
import net.augustus.events.listeners.GuiScaleListener;
import net.augustus.events.listeners.RenderGuiBackgroundListener;
import net.augustus.render.RenderUtil;
import net.augustus.ui.UiIconResources;
import net.augustus.ui.config.ConfigSystemPanel;
import net.augustus.utils.audio.ClientSounds;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.GlStateSaver;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;

public class ClickGuiScreen extends C_85740840 {
   private int centerX;
   private final GlStateSaver glStateSaver;
   private final MainClickGuiWindow mainWindow = new MainClickGuiWindow("ClickGui", -1, -1, 1154, 680);
   private int centerY;
   private int framebufferHeight;
   private ClickGuiWindow activeWindow;
   private int framebufferWidth;
   public static boolean configEditable = true;
   private final ConfigSystemPanel configPanel = new ConfigSystemPanel("Configs", -1, -1, 872, 380).initPanel();
   public static boolean protectedConfigCreator = false;

   private boolean isMouseOver(int n, int n2, int n3, int n4, int n5, int n6) {
      return n5 >= n && n6 >= n2 && n5 < n + n3 && n6 < n2 + n4;
   }

   public void m_81260096() {
      try {
         this.mainWindow.handleKeyboardInput();
         this.configPanel.handleKeyboardInput();
         super.m_81260096();
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
   }

   public void m_29116903(char typedChar, int keyCode) {
      if ((!this.mainWindow.selectedModule.isBindingKey() || keyCode != 1)
         && (keyCode != 28 && keyCode != 156 && keyCode != 1 || !this.mainWindow.getSettingsPanel().isAnySettingFocused())) {
         super.m_29116903(typedChar, keyCode);
      }

      try {
         this.mainWindow.keyTyped(typedChar, keyCode);
         this.configPanel.keyTyped(typedChar, keyCode);
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
   }

   public ConfigSystemPanel getConfigPanel() {
      return this.configPanel;
   }

   public MainClickGuiWindow getMainWindow() {
      return this.mainWindow;
   }

   public void m_41805697() {
      super.m_41805697();
      this.f_51596313 = true;
      if (this.mainWindow.getX() < 0 || this.mainWindow.getY() < 0 || this.configPanel.getX() < 0 || this.configPanel.getY() < 0) {
         this.mainWindow.resetWindow(this.mainWindow.getName());
         this.configPanel.resetWindow(this.configPanel.getName());
         this.configPanel.setVisible(false);
      }

      this.configPanel.onPanelOpened();
      this.activeWindow = null;
      ScreenStatics.NO_TOGGLE_SCREENS.add(Minecraft.m_20213497().f_70816363);
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      this.glStateSaver.setAlpha(false);
      TextFieldComponent.anyFieldFocused = false;
      BlurShadowManager.disableGuiLayer();
      C_43718703 sr = new C_43718703(this.f_78495264);
      if (this.mainWindow.isVisible() || this.configPanel.isVisible()) {
         RenderGuiBackgroundListener.postRenderGuiBackground(this);
      }

      C_37925375.m_55305366();
      C_37925375.m_55521633(1.0 / sr.m_51467571(), 1.0 / sr.m_51467571(), 1.0);
      mouseX *= sr.m_51467571();
      mouseY *= sr.m_51467571();
      this.framebufferWidth = this.f_78495264.m_17688331().f_18064323;
      this.framebufferHeight = this.f_78495264.m_17688331().f_76989541;
      this.centerX = (int)(this.framebufferWidth / 2.0F);
      this.centerY = (int)(this.framebufferHeight / 2.0F);
      byte b = 6;
      if (!this.mainWindow.isFullScreen() && !this.configPanel.isFullScreen()) {
         BlurShadowManager.enableOneShotPass(
            ClientManagers.moduleManager.clickGui.clickGui.isBlurActive(), ClientManagers.moduleManager.clickGui.clickGui.isShadowActive()
         );
         Color color = new Color(40, 39, 39, C_45510667.m_42950628((int)ClientManagers.moduleManager.clickGui.alpha.getValue(), 0, 255));
         BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderDockBackgroundPass(b, shaderRenderPass));
         if (this.isMouseOver(this.centerX - 43 - b, 0, 42, 37 + b, mouseX, mouseY)) {
            int x = this.configPanel.getX();
            int y = this.configPanel.getY();
            int width2 = this.configPanel.getWidth();
            if (!this.isMouseOver(x, y, width2, this.configPanel.getHeight(), mouseX, mouseY) || !this.configPanel.isVisible()) {
               int x2 = this.mainWindow.getX();
               y = this.mainWindow.getY();
               width2 = this.mainWindow.getWidth();
               if (!this.isMouseOver(x2, y, width2, this.mainWindow.getHeight(), mouseX, mouseY) || !this.mainWindow.isVisible()) {
                  RenderUtil.drawRoundedRect(
                     this.centerX - 43 - b,
                     0.0F,
                     this.centerX - 1,
                     37 + b,
                     b,
                     1,
                     false,
                     false,
                     true,
                     false,
                     new Color(237, 66, 69, C_45510667.m_42950628((int)ClientManagers.moduleManager.clickGui.alpha.getValue(), 0, 255))
                  );
               }
            }
         }

         if (this.isMouseOver(this.centerX + 1, 0, 42, 37 + b, mouseX, mouseY)) {
            int x3 = this.configPanel.getX();
            int y2 = this.configPanel.getY();
            int width3 = this.configPanel.getWidth();
            if (!this.isMouseOver(x3, y2, width3, this.configPanel.getHeight(), mouseX, mouseY) || !this.configPanel.isVisible()) {
               int x4 = this.mainWindow.getX();
               y2 = this.mainWindow.getY();
               width3 = this.mainWindow.getWidth();
               if (!this.isMouseOver(x4, y2, width3, this.mainWindow.getHeight(), mouseX, mouseY) || !this.mainWindow.isVisible()) {
                  RenderUtil.drawRoundedRect(
                     this.centerX + 1,
                     0.0F,
                     this.centerX + 43 + b,
                     37 + b,
                     b,
                     1,
                     false,
                     false,
                     false,
                     true,
                     new Color(237, 66, 69, C_45510667.m_42950628((int)ClientManagers.moduleManager.clickGui.alpha.getValue(), 0, 255))
                  );
               }
            }
         }

         if (ClientManagers.moduleManager.clickGui.outline.getValue()) {
            RenderUtil.drawRoundedRectOutline(this.centerX - 43 - b, -b, this.centerX + 43 + b, 37 + b, b, 1, 1, color);
         }

         int n21 = this.centerX - 36 - 7;
         double d = 1.0;
         UiIconResources.drawIcon(UiIconResources.AUGUSTUS_TEXTURE3, n21, 2, 36, 36, d);
         int n23 = this.centerX + 7;
         double d2 = 1.0;
         UiIconResources.drawIcon(UiIconResources.AUGUSTUS_TEXTURE4, n23, 2, 36, 36, d2);
      }

      C_37925375.m_23590488();
      if (this.activeWindow != null) {
         if (this.activeWindow.equals(this.mainWindow)) {
            if (!this.mainWindow.isFullScreen()) {
               this.configPanel.drawWindow(mouseX, mouseY, partialTicks);
            }

            this.mainWindow.drawWindow(mouseX, mouseY, partialTicks);
         } else {
            if (!this.configPanel.isFullScreen()) {
               this.mainWindow.drawWindow(mouseX, mouseY, partialTicks);
            }

            this.configPanel.drawWindow(mouseX, mouseY, partialTicks);
         }
      } else {
         this.configPanel.drawWindow(mouseX, mouseY, partialTicks);
         this.mainWindow.drawWindow(mouseX, mouseY, partialTicks);
      }

      BlurShadowManager.enableGuiLayer();
      this.glStateSaver.restoreAlpha();
      super.m_93956703(mouseX, mouseY, partialTicks);
   }

   public void m_52921597(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      this.mainWindow.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
      this.configPanel.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
      super.m_52921597(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
   }

   private void renderDockBackgroundPass(int n, ShaderRenderPass shaderRenderPass) {
      if (shaderRenderPass == ShaderRenderPass.SHADOW) {
         RenderUtil.drawRoundedRect(
            this.centerX - 43 - n,
            -n,
            this.centerX + 43 + n,
            37 + n,
            n,
            1,
            ClientManagers.moduleManager.clickGui.clickGui.resolveShadowColor(Color.black.getRGB())
         );
      } else {
         RenderUtil.drawRoundedRect(this.centerX - 43 - n, -n, this.centerX + 43 + n, 37 + n, n, 1, new Color(40, 39, 39));
      }
   }

   public void m_30778170(C_85125467 button) {
      super.m_30778170(button);
      if (button.f_92999450 == 1) {
         GuiScaleListener.postGuiScale();
      }
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      super.m_23755539(mouseX, mouseY, mouseButton);
      C_43718703 sr = new C_43718703(this.f_78495264);
      mouseX *= sr.m_51467571();
      mouseY *= sr.m_51467571();
      if (this.activeWindow == null) {
         if (RenderUtil.isHovered(this.mainWindow.getX(), this.mainWindow.getY(), this.mainWindow.getWidth(), this.mainWindow.getHeight(), mouseX, mouseY)) {
            this.activeWindow = this.mainWindow;
         } else if (RenderUtil.isHovered(
            this.configPanel.getX(), this.configPanel.getY(), this.configPanel.getWidth(), this.configPanel.getHeight(), mouseX, mouseY
         )) {
            this.activeWindow = this.configPanel;
         }
      } else if (this.activeWindow.equals(this.mainWindow)) {
         if (!RenderUtil.isHovered(this.mainWindow.getX(), this.mainWindow.getY(), this.mainWindow.getWidth(), this.mainWindow.getHeight(), mouseX, mouseY)
            && RenderUtil.isHovered(this.configPanel.getX(), this.configPanel.getY(), this.configPanel.getWidth(), this.configPanel.getHeight(), mouseX, mouseY)
            )
          {
            this.activeWindow = this.configPanel;
         }
      } else if (this.activeWindow.equals(this.configPanel)
         && !RenderUtil.isHovered(this.configPanel.getX(), this.configPanel.getY(), this.configPanel.getWidth(), this.configPanel.getHeight(), mouseX, mouseY)
         && RenderUtil.isHovered(this.mainWindow.getX(), this.mainWindow.getY(), this.mainWindow.getWidth(), this.mainWindow.getHeight(), mouseX, mouseY)) {
         this.activeWindow = this.mainWindow;
      }

      if (!this.mainWindow.isVisible() && this.configPanel.isVisible()) {
         this.activeWindow = this.configPanel;
      }

      if (!this.configPanel.isVisible() && this.mainWindow.isVisible()) {
         this.activeWindow = this.mainWindow;
      }

      if (this.activeWindow != null) {
         if (this.activeWindow.equals(this.mainWindow)) {
            try {
               this.mainWindow.mouseClicked(mouseX, mouseY, mouseButton);
            } catch (IOException exception) {
               throw new RuntimeException(exception);
            }
         } else {
            try {
               this.configPanel.mouseClicked(mouseX, mouseY, mouseButton);
            } catch (IOException exception) {
               throw new RuntimeException(exception);
            }
         }
      }

      if (mouseButton == 0
         && (!this.configPanel.isFullScreen() || !this.configPanel.isVisible())
         && (!this.mainWindow.isFullScreen() || !this.mainWindow.isVisible())) {
         byte b = 6;
         if (this.isMouseOver(this.centerX - 43 - b, 0, 42, 37 + b, mouseX, mouseY)) {
            int x = this.configPanel.getX();
            int y = this.configPanel.getY();
            int width2 = this.configPanel.getWidth();
            if (!this.isMouseOver(x, y, width2, this.configPanel.getHeight(), mouseX, mouseY) || !this.configPanel.isVisible()) {
               int x2 = this.mainWindow.getX();
               y = this.mainWindow.getY();
               width2 = this.mainWindow.getWidth();
               if (!this.isMouseOver(x2, y, width2, this.mainWindow.getHeight(), mouseX, mouseY) || !this.mainWindow.isVisible()) {
                  if (!this.mainWindow.isVisible() && this.mainWindow.closed) {
                     this.activeWindow = this.mainWindow;
                  }

                  String str = "ClickGui";
                  this.mainWindow.toggleWindow(str);
                  this.activeWindow = this.mainWindow;
                  ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE);
               }
            }
         }

         if (this.isMouseOver(this.centerX + 1, 0, 42, 37 + b, mouseX, mouseY)) {
            int x3 = this.configPanel.getX();
            int y2 = this.configPanel.getY();
            int width3 = this.configPanel.getWidth();
            if (!this.isMouseOver(x3, y2, width3, this.configPanel.getHeight(), mouseX, mouseY) || !this.configPanel.isVisible()) {
               int x4 = this.mainWindow.getX();
               y2 = this.mainWindow.getY();
               width3 = this.mainWindow.getWidth();
               if (!this.isMouseOver(x4, y2, width3, this.mainWindow.getHeight(), mouseX, mouseY) || !this.mainWindow.isVisible()) {
                  if (!this.configPanel.isVisible() && this.configPanel.closed) {
                     this.activeWindow = this.configPanel;
                  }

                  String str2 = "Configs";
                  this.configPanel.toggleWindow(str2);
                  this.activeWindow = this.configPanel;
                  ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE);
               }
            }
         }
      }
   }

   public void m_53520780() {
      super.m_53520780();
      this.mainWindow.updatePanel();
   }

   public ClickGuiScreen() {
      this.glStateSaver = GlStateSaver.create();
      this.activeWindow = null;
      this.framebufferWidth = 0;
      this.framebufferHeight = 0;
      this.centerX = 0;
      this.centerY = 0;
   }

   public void setMc(Minecraft mc2) {
      this.f_78495264 = mc2;
   }

   public void m_47537840(int mouseX, int mouseY, int state) {
      this.mainWindow.mouseReleased(mouseX, mouseY, state);
      this.configPanel.mouseReleased(mouseX, mouseY, state);
      super.m_47537840(mouseX, mouseY, state);
   }

   public void m_47002234() {
      this.mainWindow.onClose();
      super.m_47002234();
   }
}
