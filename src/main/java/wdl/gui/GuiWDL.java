package wdl.gui;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import wdl.WDL;

public class GuiWDL extends Screen {
   private String displayedTooltip = null;
   private String title = "";
   private Screen parent;
   private TextFieldWidget worldname;
   private GuiWDLButtonList list;

   public static Minecraft getMinecraftForButtonList(GuiWDL guiWDL) {
      return guiWDL.minecraft;
   }

   public static Minecraft getMinecraftForMultiworldSelect(GuiWDL guiWDL) {
      return guiWDL.minecraft;
   }

   @Override
   public void keyPressed(char typedChar, int keyCode) throws IOException {
      super.keyPressed(typedChar, keyCode);
      this.worldname.keyPressed(typedChar, keyCode);
   }

   @Override
   public void removed() {
      if (this.worldname != null) {
         WDL.baseProps.setProperty("ServerName", this.worldname.getText());
         WDL.saveProps();
      }
   }

   public static String setDisplayedTooltip(GuiWDL guiWDL, String str) {
      return guiWDL.displayedTooltip = str;
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY, int state) {
      if (!this.list.mouseReleased(mouseX, mouseY, state)) {
         super.mouseReleased(mouseX, mouseY, state);
      }
   }

   public GuiWDL(Screen screen) {
      this.parent = screen;
   }

   @Override
   public void tick() {
      this.worldname.tick();
      super.tick();
   }

   public static Minecraft getMinecraftForMultiworldCancel(GuiWDL guiWDL) {
      return guiWDL.minecraft;
   }

   public static Minecraft getMinecraftForSetupSelected(GuiWDL guiWDL) {
      return guiWDL.minecraft;
   }

   public static Minecraft getMinecraftForSetupCancel(GuiWDL guiWDL) {
      return guiWDL.minecraft;
   }

   @Override
   public void init() {
      if (WDL.isMultiworld && WDL.worldName.isEmpty()) {
         this.minecraft
            .openScreen(
               new GuiWDLMultiworldSelect(I18n.translate("wdl.gui.multiworldSelect.title.changeOptions", new Object[0]), new GuiWDLOptionsMultiworldSelectCallback(this))
            );
      } else if (!WDL.propsFound) {
         this.minecraft.openScreen(new GuiWDLMultiworld(new GuiWDLOptionsMultiworldCallback(this)));
      } else {
         this.buttons.clear();
         this.title = I18n.translate("wdl.gui.wdl.title", WDL.baseFolderName.replace('@', ':'));
         if (WDL.baseProps.getProperty("ServerName").isEmpty()) {
            WDL.baseProps.setProperty("ServerName", WDL.getServerName());
         }

         this.worldname = new TextFieldWidget(42, this.textRenderer, this.width / 2 - 155, 19, 150, 18);
         this.worldname.setText(WDL.baseProps.getProperty("ServerName"));
         this.buttons.add(new ButtonWidget(100, this.width / 2 - 100, this.height - 29, I18n.translate("gui.done", new Object[0])));
         this.list = new GuiWDLButtonList(this);
      }
   }

   @Override
   public void buttonClicked(ButtonWidget button) {
      if (button.active && button.id == 100) {
         Screen parent2 = this.parent;
         this.minecraft.openScreen(parent2);
      }
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      this.list.mouseClicked(mouseX, mouseY, mouseButton);
      super.mouseClicked(mouseX, mouseY, mouseButton);
      this.worldname.mouseClicked(mouseX, mouseY, mouseButton);
   }

   public static Minecraft getMinecraftForWorldSelected(GuiWDL guiWDL) {
      return guiWDL.minecraft;
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      this.displayedTooltip = null;
      this.list.render(mouseX, mouseY, partialTicks);
      drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
      String str = I18n.translate("wdl.gui.wdl.worldname", new Object[0]);
      this.drawString(this.textRenderer, str, this.worldname.x - this.textRenderer.getWidth(str + " "), 26, 16777215);
      this.worldname.render();
      super.render(mouseX, mouseY, partialTicks);
      Utils.drawGuiInfoBox(this.displayedTooltip, this.width, this.height, 48);
   }

   public static Minecraft getMinecraftForSelectCancel(GuiWDL guiWDL) {
      return guiWDL.minecraft;
   }

   public static Minecraft getMinecraftForReturnToOptions(GuiWDL guiWDL) {
      return guiWDL.minecraft;
   }

   @Override
   public void handleMouse() throws IOException {
      super.handleMouse();
      this.list.handleMouse();
   }
}
