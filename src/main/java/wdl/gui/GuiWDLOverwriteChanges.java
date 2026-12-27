package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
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
   private C_85125467 backupAsZipButton;
   private C_85125467 backupAsFolderButton;
   private C_85125467 downloadNowButton;
   private C_85125467 cancelButton;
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
   public void m_41805697() {
      this.backingUp = false;
      this.title = C_38554624.m_54126296("wdl.gui.overwriteChanges.title");
      if (this.lastSaved != -1L) {
         this.footer = C_38554624.m_54126296("wdl.gui.overwriteChanges.footer", new Object[]{this.lastSaved, this.lastPlayed});
      } else {
         this.footer = C_38554624.m_54126296("wdl.gui.overwriteChanges.footerNeverSaved", new Object[]{this.lastPlayed});
      }

      this.captionTitle = C_38554624.m_54126296("wdl.gui.overwriteChanges.captionTitle");
      this.captionSubtitle = C_38554624.m_54126296("wdl.gui.overwriteChanges.captionSubtitle");
      this.overwriteWarning1 = C_38554624.m_54126296("wdl.gui.overwriteChanges.overwriteWarning1");
      this.overwriteWarning2 = C_38554624.m_54126296("wdl.gui.overwriteChanges.overwriteWarning2");
      this.backingUpTitle = C_38554624.m_54126296("wdl.gui.overwriteChanges.backingUp.title");
      this.infoBoxWidth = this.f_11884601.m_09235706(this.overwriteWarning1);
      this.infoBoxHeight = 132;
      if (this.infoBoxWidth < 200) {
         this.infoBoxWidth = 200;
      }

      this.infoBoxY = 48;
      this.infoBoxX = this.f_05230747 / 2 - this.infoBoxWidth / 2;
      int n = this.f_05230747 / 2 - 100;
      int n2 = this.infoBoxY + 22;
      this.backupAsZipButton = new C_85125467(0, n, n2, C_38554624.m_54126296("wdl.gui.overwriteChanges.asZip.name"));
      this.f_78519977.add(this.backupAsZipButton);
      n2 += 22;
      this.backupAsFolderButton = new C_85125467(1, n, n2, C_38554624.m_54126296("wdl.gui.overwriteChanges.asFolder.name"));
      this.f_78519977.add(this.backupAsFolderButton);
      n2 += 22;
      this.downloadNowButton = new C_85125467(2, n, n2, C_38554624.m_54126296("wdl.gui.overwriteChanges.startNow.name"));
      this.f_78519977.add(this.downloadNowButton);
      n2 += 22;
      this.cancelButton = new C_85125467(3, n, n2, C_38554624.m_54126296("wdl.gui.overwriteChanges.cancel.name"));
      this.f_78519977.add(this.cancelButton);
      super.m_41805697();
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
      return guiWDLOverwriteChanges.f_78495264;
   }

   public void m_30778170(C_85125467 button) {
      if (!this.backingUp) {
         if (button.f_92999450 == 0) {
            this.backingUp = true;
            new GuiWDLOverwriteBackupThread(this, true).start();
         }

         if (button.f_92999450 == 1) {
            this.backingUp = true;
            new GuiWDLOverwriteBackupThread(this, false).start();
         }

         if (button.f_92999450 == 2) {
            WDL.overrideLastModifiedCheck = true;
            this.f_78495264.m_52715402((C_85740840)null);
            WDL.startDownload();
         }

         if (button.f_92999450 == 3) {
            this.f_78495264.m_52715402((C_85740840)null);
         }
      }
   }

   @Override
   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      if (this.backingUp) {
         this.m_28963996(0);
         GuiElementStatics.drawCenteredString(this.f_11884601, this.backingUpTitle, this.f_05230747 / 2, this.f_07021018 / 4 - 40, 16777215);
         GuiElementStatics.drawCenteredString(this.f_11884601, this.backupData, this.f_05230747 / 2, this.f_07021018 / 4 - 10, 16777215);
         if (this.backupFile != null) {
            String str = C_38554624.m_54126296(
               "wdl.gui.overwriteChanges.backingUp.progress", new Object[]{this.backupCurrent, this.backupCount, this.backupFile}
            );
            GuiElementStatics.drawCenteredString(this.f_11884601, str, this.f_05230747 / 2, this.f_07021018 / 4 + 10, 16777215);
         }
      } else {
         this.m_34695786();
         Utils.drawBorder(32, 22, 0, 0, this.f_07021018, this.f_05230747);
         GuiElementStatics.drawCenteredString(this.f_11884601, this.title, this.f_05230747 / 2, 8, 16777215);
         GuiElementStatics.drawCenteredString(this.f_11884601, this.footer, this.f_05230747 / 2, this.f_07021018 - 8 - this.f_11884601.f_30706543, 16777215);
         m_57734177(this.infoBoxX - 5, this.infoBoxY - 5, this.infoBoxX + this.infoBoxWidth + 5, this.infoBoxY + this.infoBoxHeight + 5, -1342177280);
         GuiElementStatics.drawCenteredString(this.f_11884601, this.captionTitle, this.f_05230747 / 2, this.infoBoxY, 16777215);
         GuiElementStatics.drawCenteredString(this.f_11884601, this.captionSubtitle, this.f_05230747 / 2, this.infoBoxY + this.f_11884601.f_30706543, 16777215);
         GuiElementStatics.drawCenteredString(this.f_11884601, this.overwriteWarning1, this.f_05230747 / 2, this.infoBoxY + 115, 16777215);
         GuiElementStatics.drawCenteredString(
            this.f_11884601, this.overwriteWarning2, this.f_05230747 / 2, this.infoBoxY + 115 + this.f_11884601.f_30706543, 16777215
         );
         super.m_93956703(mouseX, mouseY, partialTicks);
         String str2 = null;
         if (this.backupAsZipButton.m_26949167()) {
            str2 = C_38554624.m_54126296("wdl.gui.overwriteChanges.asZip.description");
         } else if (this.backupAsFolderButton.m_26949167()) {
            str2 = C_38554624.m_54126296("wdl.gui.overwriteChanges.asFolder.description");
         } else if (this.downloadNowButton.m_26949167()) {
            str2 = C_38554624.m_54126296("wdl.gui.overwriteChanges.startNow.description");
         } else if (this.cancelButton.m_26949167()) {
            str2 = C_38554624.m_54126296("wdl.gui.overwriteChanges.cancel.description");
         }

         Utils.drawGuiInfoBox(str2, this.f_05230747, this.f_07021018, 48);
      }
   }

   public static String setBackupData(GuiWDLOverwriteChanges guiWDLOverwriteChanges, String str) {
      return guiWDLOverwriteChanges.backupData = str;
   }

   public void m_29116903(char typedChar, int keyCode) {
      if (keyCode != 1) {
         super.m_29116903(typedChar, keyCode);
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
