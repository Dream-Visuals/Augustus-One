package wdl.gui;

import java.io.IOException;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import wdl.WDL;
import wdl.WorldBackupType;

public class GuiWDLBackup extends Screen {
   private Screen parent;
   private String description;
   private WorldBackupType backupType;

   @Override
   public void removed() {
      WDL.baseProps.setProperty("Backup", this.backupType.name());
      WDL.saveProps();
   }

   public GuiWDLBackup(Screen screen) {
      this.parent = screen;
      this.description = I18n.translate("wdl.gui.backup.description1", new Object[0])
         + "\n\n"
         + I18n.translate("wdl.gui.backup.description2", new Object[0])
         + "\n\n"
         + I18n.translate("wdl.gui.backup.description3", new Object[0]);
   }

   @Override
   public void init() {
      this.backupType = WorldBackupType.match(WDL.baseProps.getProperty("Backup", "ZIP"));
      this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, 32, this.getBackupButtonText()));
      this.buttons.add(new ButtonWidget(100, this.width / 2 - 100, this.height - 29, I18n.translate("gui.done", new Object[0])));
   }

   @Override
   public void buttonClicked(ButtonWidget button) throws IOException {
      if (button.active) {
         if (button.id == 0) {
            switch (GuiWDLBackupTypeSwitch.SWITCH_MAP[this.backupType.ordinal()]) {
               case 1:
                  this.backupType = WorldBackupType.FOLDER;
                  break;
               case 2:
                  this.backupType = WorldBackupType.ZIP;
                  break;
               case 3:
                  this.backupType = WorldBackupType.NONE;
            }

            button.message = this.getBackupButtonText();
         } else if (button.id == 100) {
            Screen parent2 = this.parent;
            this.minecraft.openScreen(parent2);
         }
      }
   }

   private String getBackupButtonText() {
      return I18n.translate("wdl.gui.backup.backupMode", this.backupType.getDescription());
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      Utils.drawListBackground(23, 32, 0, 0, this.height, this.width);
      drawCenteredString(this.textRenderer, I18n.translate("wdl.gui.backup.title", new Object[0]), this.width / 2, 8, 16777215);
      super.render(mouseX, mouseY, partialTicks);
      Utils.drawGuiInfoBox(this.description, this.width - 50, 3 * this.height / 5, this.width, this.height, 48);
   }
}
