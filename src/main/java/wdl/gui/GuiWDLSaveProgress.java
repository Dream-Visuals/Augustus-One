package wdl.gui;

import java.io.IOException;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import wdl.IBackupProgressMonitor;

public class GuiWDLSaveProgress extends GuiTurningCameraBase implements IBackupProgressMonitor {
   private final String title;
   private volatile String majorTaskMessage = "";
   private volatile String minorTaskMessage = "";
   private volatile int majorTaskNumber;
   private final int majorTaskCount;
   private volatile int minorTaskProgress;
   private volatile int minorTaskMaximum;
   private volatile boolean doneWorking = false;

   @Override
   public void keyPressed(char typedChar, int keyCode) throws IOException {
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      if (this.doneWorking) {
         Screen screen = (Screen)null;
         this.minecraft.openScreen(screen);
      } else {
         Utils.drawBorder(32, 32, 0, 0, this.height, this.width);
         String majorTaskMessage2 = this.majorTaskMessage;
         if (this.majorTaskCount > 1) {
            majorTaskMessage2 = I18n.translate("wdl.gui.saveProgress.progressInfo", this.majorTaskMessage, this.majorTaskNumber, this.majorTaskCount);
         }

         String minorTaskMessage2 = this.minorTaskMessage;
         if (this.minorTaskMaximum > 1) {
            majorTaskMessage2 = I18n.translate("wdl.gui.saveProgress.progressInfo", this.minorTaskMessage, this.minorTaskProgress, this.minorTaskMaximum);
         }

         drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
         drawCenteredString(this.textRenderer, majorTaskMessage2, this.width / 2, 100, 16777215);
         if (this.minorTaskMaximum > 0) {
            this.drawProgressBar(
               110, 84, 89, this.majorTaskNumber * this.minorTaskMaximum + this.minorTaskProgress, (this.majorTaskCount + 1) * this.minorTaskMaximum
            );
         } else {
            this.drawProgressBar(110, 84, 89, this.majorTaskNumber, this.majorTaskCount);
         }

         drawCenteredString(this.textRenderer, minorTaskMessage2, this.width / 2, 130, 16777215);
         this.drawProgressBar(140, 64, 69, this.minorTaskProgress, this.minorTaskMaximum);
         super.render(mouseX, mouseY, partialTicks);
      }
   }

   @Override
   public void onNextFile(String str) {
      this.minorTaskProgress++;
      this.minorTaskMessage = I18n.translate("wdl.saveProgress.backingUp.file", str);
   }

   private void drawProgressBar(int n, int n2, int n3, int n4, int n5) {
      if (n5 != 0) {
         this.minecraft.getTextureManager().bind(GuiElement.ICONS_LOCATION);
         int n6 = n4 * 182 / n5;
         int n7 = this.width / 2 - 91;
         this.drawTexture(n7, n, 0, n2, 182, 5);
         this.drawTexture(n7, n, 0, n3, n6, 5);
      }
   }

   public void startMajorTask(String str, int n) {
      this.majorTaskMessage = str;
      this.majorTaskNumber++;
      this.minorTaskMessage = "";
      this.minorTaskProgress = 0;
      this.minorTaskMaximum = n;
   }

   public void setDoneWorking() {
      this.doneWorking = true;
   }

   @Override
   public void setNumberOfFiles(int n) {
      this.minorTaskMaximum = n;
   }

   public void setMinorTaskProgress(String str, int n) {
      this.minorTaskMessage = str;
      this.minorTaskProgress = n;
   }

   public void setMinorTaskProgress(int n) {
      this.minorTaskProgress = n;
   }

   public GuiWDLSaveProgress(String str, int n) {
      this.title = str;
      this.majorTaskCount = n;
      this.majorTaskNumber = 0;
   }
}
