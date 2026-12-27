package wdl.gui;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.resource.language.I18n;
import wdl.WDL;
import wdl.WDLMessages;

public class GuiWDLMessages extends Screen {
   private String hoveredButtonDescription = null;
   private Screen parent;
   private GuiMessageTypeList list;
   private ButtonWidget enableAllButton;
   private ButtonWidget resetButton;

   public static String setHoveredButtonDescription(GuiWDLMessages guiWDLMessages, String str) {
      return guiWDLMessages.hoveredButtonDescription = str;
   }

   @Override
   public void confirmResult(boolean flag, int n) {
      if (flag && n == 101) {
         WDLMessages.resetEnabledToDefaults();
      }

      this.minecraft.openScreen(this);
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      this.hoveredButtonDescription = null;
      this.renderBackground();
      this.list.render(mouseX, mouseY, partialTicks);
      drawCenteredString(this.textRenderer, I18n.translate("wdl.gui.messages.message.title", new Object[0]), this.width / 2, 8, 16777215);
      super.render(mouseX, mouseY, partialTicks);
      if (this.hoveredButtonDescription != null) {
         Utils.drawGuiInfoBox(this.hoveredButtonDescription, this.width, this.height, 48);
      } else if (this.enableAllButton.isHovered()) {
         Utils.drawGuiInfoBox(I18n.translate("wdl.gui.messages.all.description", new Object[0]), this.width, this.height, 48);
      } else if (this.resetButton.isHovered()) {
         Utils.drawGuiInfoBox(I18n.translate("wdl.gui.messages.reset.description", new Object[0]), this.width, this.height, 48);
      }
   }

   @Override
   public void init() {
      this.enableAllButton = new ButtonWidget(100, this.width / 2 - 155, 18, 150, 20, this.getAllEnabledText());
      this.buttons.add(this.enableAllButton);
      this.resetButton = new ButtonWidget(101, this.width / 2 + 5, 18, 150, 20, I18n.translate("wdl.gui.messages.reset", new Object[0]));
      this.buttons.add(this.resetButton);
      this.list = new GuiMessageTypeList(this);
      this.buttons.add(new ButtonWidget(102, this.width / 2 - 100, this.height - 29, I18n.translate("gui.done", new Object[0])));
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      if (!this.list.mouseClicked(mouseX, mouseY, mouseButton)) {
         super.mouseClicked(mouseX, mouseY, mouseButton);
      }
   }

   private String getAllEnabledText() {
      return I18n.translate("wdl.gui.messages.all." + WDLMessages.enableAllMessages, new Object[0]);
   }

   @Override
   public void buttonClicked(ButtonWidget button) throws IOException {
      if (button.active) {
         if (button.id == 100) {
            WDLMessages.enableAllMessages ^= true;
            WDL.baseProps.setProperty("Messages.enableAll", Boolean.toString(WDLMessages.enableAllMessages));
            button.message = this.getAllEnabledText();
         } else if (button.id == 101) {
            Minecraft mc2 = this.minecraft;
            ConfirmScreen guiYesNo = new ConfirmScreen(
               this, I18n.translate("wdl.gui.messages.reset.confirm.title", new Object[0]), I18n.translate("wdl.gui.messages.reset.confirm.subtitle", new Object[0]), 101
            );
            mc2.openScreen(guiYesNo);
         } else if (button.id == 102) {
            Screen parent2 = this.parent;
            this.minecraft.openScreen(parent2);
         }
      }
   }

   public static TextRenderer getFontRenderer(GuiWDLMessages guiWDLMessages) {
      return guiWDLMessages.textRenderer;
   }

   @Override
   public void removed() {
      WDL.saveProps();
   }

   public GuiWDLMessages(Screen screen) {
      this.parent = screen;
   }

   public static Minecraft getMinecraft(GuiWDLMessages guiWDLMessages) {
      return guiWDLMessages.minecraft;
   }

   @Override
   public void handleMouse() throws IOException {
      super.handleMouse();
      this.list.handleMouse();
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY, int state) {
      if (!this.list.mouseReleased(mouseX, mouseY, state)) {
         super.mouseReleased(mouseX, mouseY, state);
      }
   }
}
