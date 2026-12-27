package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85740840;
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

   public void m_29116903(char typedChar, int keyCode) {
   }

   @Override
   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      if (this.doneWorking) {
         C_85740840 screen = (C_85740840)null;
         this.f_78495264.m_52715402(screen);
      } else {
         Utils.drawBorder(32, 32, 0, 0, this.f_07021018, this.f_05230747);
         String majorTaskMessage2 = this.majorTaskMessage;
         if (this.majorTaskCount > 1) {
            majorTaskMessage2 = C_38554624.m_54126296(
               "wdl.gui.saveProgress.progressInfo", new Object[]{this.majorTaskMessage, this.majorTaskNumber, this.majorTaskCount}
            );
         }

         String minorTaskMessage2 = this.minorTaskMessage;
         if (this.minorTaskMaximum > 1) {
            majorTaskMessage2 = C_38554624.m_54126296(
               "wdl.gui.saveProgress.progressInfo", new Object[]{this.minorTaskMessage, this.minorTaskProgress, this.minorTaskMaximum}
            );
         }

         GuiElementStatics.drawCenteredString(this.f_11884601, this.title, this.f_05230747 / 2, 8, 16777215);
         GuiElementStatics.drawCenteredString(this.f_11884601, majorTaskMessage2, this.f_05230747 / 2, 100, 16777215);
         if (this.minorTaskMaximum > 0) {
            this.drawProgressBar(
               110, 84, 89, this.majorTaskNumber * this.minorTaskMaximum + this.minorTaskProgress, (this.majorTaskCount + 1) * this.minorTaskMaximum
            );
         } else {
            this.drawProgressBar(110, 84, 89, this.majorTaskNumber, this.majorTaskCount);
         }

         GuiElementStatics.drawCenteredString(this.f_11884601, minorTaskMessage2, this.f_05230747 / 2, 130, 16777215);
         this.drawProgressBar(140, 64, 69, this.minorTaskProgress, this.minorTaskMaximum);
         super.m_93956703(mouseX, mouseY, partialTicks);
      }
   }

   @Override
   public void onNextFile(String str) {
      this.minorTaskProgress++;
      this.minorTaskMessage = C_38554624.m_54126296("wdl.saveProgress.backingUp.file", new Object[]{str});
   }

   private void drawProgressBar(int n, int n2, int n3, int n4, int n5) {
      if (n5 != 0) {
         this.f_78495264.m_65924382().m_69671809(C_29058632.f_01232700);
         int n6 = n4 * 182 / n5;
         int n7 = this.f_05230747 / 2 - 91;
         this.m_66359748(n7, n, 0, n2, 182, 5);
         this.m_66359748(n7, n, 0, n3, n6, 5);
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
