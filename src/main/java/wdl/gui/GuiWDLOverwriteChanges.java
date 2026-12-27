package wdl.gui;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import wdl.IBackupProgressMonitor;
import wdl.WDL;

public class GuiWDLOverwriteChanges extends GuiTurningCameraBase implements IBackupProgressMonitor {
   private volatile boolean backingUp = false;
   private volatile String backupData = "";
   private volatile int backupCount;
   private volatile int backupCurrent;
   private volatile String backupFile = "";
   private int infoBoxX;
   private int infoBoxY;
   private int infoBoxWidth;
   private int infoBoxHeight;
   private ButtonWidget backupAsZipButton;
   private ButtonWidget backupAsFolderButton;
   private ButtonWidget downloadNowButton;
   private ButtonWidget cancelButton;
   private final long lastSaved;
   private final long lastPlayed;
   private String title;
   private String footer;
   private String captionTitle;
   private String captionSubtitle;
   private String overwriteWarning1;
   private String overwriteWarning2;
   private String backingUpTitle;

   @Override
   public void init() {
      this.backingUp = false;
      this.title = I18n.translate("wdl.gui.overwriteChanges.title", new Object[0]);
      if (this.lastSaved != -1L) {
         this.footer = I18n.translate("wdl.gui.overwriteChanges.footer", this.lastSaved, this.lastPlayed);
      } else {
         this.footer = I18n.translate("wdl.gui.overwriteChanges.footerNeverSaved", this.lastPlayed);
      }

      this.captionTitle = I18n.translate("wdl.gui.overwriteChanges.captionTitle", new Object[0]);
      this.captionSubtitle = I18n.translate("wdl.gui.overwriteChanges.captionSubtitle", new Object[0]);
      this.overwriteWarning1 = I18n.translate("wdl.gui.overwriteChanges.overwriteWarning1", new Object[0]);
      this.overwriteWarning2 = I18n.translate("wdl.gui.overwriteChanges.overwriteWarning2", new Object[0]);
      this.backingUpTitle = I18n.translate("wdl.gui.overwriteChanges.backingUp.title", new Object[0]);
      this.infoBoxWidth = this.textRenderer.getWidth(this.overwriteWarning1);
      this.infoBoxHeight = 132;
      if (this.infoBoxWidth < 200) {
         this.infoBoxWidth = 200;
      }

      this.infoBoxY = 48;
      this.infoBoxX = this.width / 2 - this.infoBoxWidth / 2;
      int n = this.width / 2 - 100;
      int n2 = this.infoBoxY + 22;
      this.backupAsZipButton = new ButtonWidget(0, n, n2, I18n.translate("wdl.gui.overwriteChanges.asZip.name", new Object[0]));
      this.buttons.add(this.backupAsZipButton);
      n2 += 22;
      this.backupAsFolderButton = new ButtonWidget(1, n, n2, I18n.translate("wdl.gui.overwriteChanges.asFolder.name", new Object[0]));
      this.buttons.add(this.backupAsFolderButton);
      n2 += 22;
      this.downloadNowButton = new ButtonWidget(2, n, n2, I18n.translate("wdl.gui.overwriteChanges.startNow.name", new Object[0]));
      this.buttons.add(this.downloadNowButton);
      n2 += 22;
      this.cancelButton = new ButtonWidget(3, n, n2, I18n.translate("wdl.gui.overwriteChanges.cancel.name", new Object[0]));
      this.buttons.add(this.cancelButton);
      super.init();
   }

   @Override
   public void setNumberOfFiles(int n) {
      this.backupCount = n;
      this.backupCurrent = 0;
   }

   public static boolean setBackingUp(GuiWDLOverwriteChanges guiWDLOverwriteChanges, boolean flag) {
      return guiWDLOverwriteChanges.backingUp = flag;
   }

   public static Minecraft getMinecraft(GuiWDLOverwriteChanges guiWDLOverwriteChanges) {
      return guiWDLOverwriteChanges.minecraft;
   }

   @Override
   public void buttonClicked(ButtonWidget button) throws IOException {
      if (!this.backingUp) {
         if (button.id == 0) {
            this.backingUp = true;
            new GuiWDLOverwriteBackupThread(this, true).start();
         }

         if (button.id == 1) {
            this.backingUp = true;
            new GuiWDLOverwriteBackupThread(this, false).start();
         }

         if (button.id == 2) {
            WDL.overrideLastModifiedCheck = true;
            this.minecraft.openScreen((Screen)null);
            WDL.startDownload();
         }

         if (button.id == 3) {
            this.minecraft.openScreen((Screen)null);
         }
      }
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      if (this.backingUp) {
         this.drawBackgroundTexture(0);
         drawCenteredString(this.textRenderer, this.backingUpTitle, this.width / 2, this.height / 4 - 40, 16777215);
         drawCenteredString(this.textRenderer, this.backupData, this.width / 2, this.height / 4 - 10, 16777215);
         if (this.backupFile != null) {
            String str = I18n.translate("wdl.gui.overwriteChanges.backingUp.progress", this.backupCurrent, this.backupCount, this.backupFile);
            drawCenteredString(this.textRenderer, str, this.width / 2, this.height / 4 + 10, 16777215);
         }
      } else {
         this.renderBackground();
         Utils.drawBorder(32, 22, 0, 0, this.height, this.width);
         drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
         drawCenteredString(this.textRenderer, this.footer, this.width / 2, this.height - 8 - this.textRenderer.fontHeight, 16777215);
         fill(this.infoBoxX - 5, this.infoBoxY - 5, this.infoBoxX + this.infoBoxWidth + 5, this.infoBoxY + this.infoBoxHeight + 5, -1342177280);
         drawCenteredString(this.textRenderer, this.captionTitle, this.width / 2, this.infoBoxY, 16777215);
         drawCenteredString(this.textRenderer, this.captionSubtitle, this.width / 2, this.infoBoxY + this.textRenderer.fontHeight, 16777215);
         drawCenteredString(this.textRenderer, this.overwriteWarning1, this.width / 2, this.infoBoxY + 115, 16777215);
         drawCenteredString(this.textRenderer, this.overwriteWarning2, this.width / 2, this.infoBoxY + 115 + this.textRenderer.fontHeight, 16777215);
         super.render(mouseX, mouseY, partialTicks);
         String str2 = null;
         if (this.backupAsZipButton.isHovered()) {
            str2 = I18n.translate("wdl.gui.overwriteChanges.asZip.description", new Object[0]);
         } else if (this.backupAsFolderButton.isHovered()) {
            str2 = I18n.translate("wdl.gui.overwriteChanges.asFolder.description", new Object[0]);
         } else if (this.downloadNowButton.isHovered()) {
            str2 = I18n.translate("wdl.gui.overwriteChanges.startNow.description", new Object[0]);
         } else if (this.cancelButton.isHovered()) {
            str2 = I18n.translate("wdl.gui.overwriteChanges.cancel.description", new Object[0]);
         }

         Utils.drawGuiInfoBox(str2, this.width, this.height, 48);
      }
   }

   public static String setBackupData(GuiWDLOverwriteChanges guiWDLOverwriteChanges, String str) {
      return guiWDLOverwriteChanges.backupData = str;
   }

   @Override
   public void keyPressed(char typedChar, int keyCode) throws IOException {
      if (keyCode != 1) {
         super.keyPressed(typedChar, keyCode);
      }
   }

   public GuiWDLOverwriteChanges(long l, long l2) {
      this.lastSaved = l;
      this.lastPlayed = l2;
   }

   @Override
   public void onNextFile(String str) {
      this.backupCurrent++;
      this.backupFile = str;
   }
}
