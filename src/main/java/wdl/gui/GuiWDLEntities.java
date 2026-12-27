package wdl.gui;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.resource.language.I18n;
import wdl.WDL;
import wdl.WDLPluginChannels;

public class GuiWDLEntities extends Screen {
   private GuiEntityList entityList;
   private Screen parent;
   private ButtonWidget rangeModeButton;
   private ButtonWidget presetsButton;
   private String mode;

   private String getRangeModeText() {
      String property = WDL.worldProps.getProperty("Entity.TrackDistanceMode");
      return I18n.translate("wdl.gui.entities.trackDistanceMode." + property, new Object[0]);
   }

   private void cycleRangeMode() {
      if (this.mode.equals("default")) {
         if (WDLPluginChannels.hasServerEntityRange()) {
            this.mode = "server";
         } else {
            this.mode = "user";
         }
      } else if (this.mode.equals("server")) {
         this.mode = "user";
      } else {
         this.mode = "default";
      }

      WDL.worldProps.setProperty("Entity.TrackDistanceMode", this.mode);
      this.rangeModeButton.message = this.getRangeModeText();
      this.presetsButton.active = this.shouldEnablePresetsButton();
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      if (!this.entityList.mouseClicked(mouseX, mouseY, mouseButton)) {
         super.mouseClicked(mouseX, mouseY, mouseButton);
      }
   }

   @Override
   public void handleMouse() throws IOException {
      super.handleMouse();
      this.entityList.handleMouse();
   }

   @Override
   public void buttonClicked(ButtonWidget button) throws IOException {
      if (button.id == 100) {
         this.cycleRangeMode();
      }

      if (button.id == 101 && button.active) {
         this.minecraft.openScreen(new GuiWDLEntityRangePresets(this));
      }

      if (button.id == 200) {
         Screen parent2 = this.parent;
         this.minecraft.openScreen(parent2);
      }
   }

   @Override
   public void init() {
      this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height - 29, "OK"));
      this.rangeModeButton = new ButtonWidget(100, this.width / 2 - 155, 18, 150, 20, this.getRangeModeText());
      this.presetsButton = new ButtonWidget(101, this.width / 2 + 5, 18, 150, 20, I18n.translate("wdl.gui.entities.rangePresets", new Object[0]));
      this.mode = WDL.worldProps.getProperty("Entity.TrackDistanceMode");
      this.presetsButton.active = this.shouldEnablePresetsButton();
      this.buttons.add(this.rangeModeButton);
      this.buttons.add(this.presetsButton);
      this.entityList = new GuiEntityList(this);
   }

   public static Minecraft getMinecraft(GuiWDLEntities guiWDLEntities) {
      return guiWDLEntities.minecraft;
   }

   public GuiWDLEntities(Screen screen) {
      this.parent = screen;
   }

   private boolean shouldEnablePresetsButton() {
      return this.mode.equals("user");
   }

   @Override
   public void removed() {
      WDL.saveProps();
   }

   public static TextRenderer getFontRenderer(GuiWDLEntities guiWDLEntities) {
      return guiWDLEntities.textRenderer;
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY, int state) {
      if (!this.entityList.mouseReleased(mouseX, mouseY, state)) {
         super.mouseReleased(mouseX, mouseY, state);
      }
   }

   public static String getMode(GuiWDLEntities guiWDLEntities) {
      return guiWDLEntities.mode;
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      this.entityList.render(mouseX, mouseY, partialTicks);
      drawCenteredString(this.textRenderer, I18n.translate("wdl.gui.entities.title", new Object[0]), this.width / 2, 8, 16777215);
      super.render(mouseX, mouseY, partialTicks);
   }
}
