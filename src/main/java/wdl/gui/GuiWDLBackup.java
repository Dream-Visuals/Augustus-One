package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import wdl.WDL;
import wdl.WorldBackupType;

public class GuiWDLBackup extends C_85740840 {
   private C_85740840 parent;
   private String description;
   private WorldBackupType backupType;

   public void m_47002234() {
      WDL.baseProps.setProperty("Backup", this.backupType.name());
      WDL.saveProps();
   }

   public GuiWDLBackup(C_85740840 screen) {
      this.parent = screen;
      this.description = C_38554624.m_54126296("wdl.gui.backup.description1")
         + "\n\n"
         + C_38554624.m_54126296("wdl.gui.backup.description2")
         + "\n\n"
         + C_38554624.m_54126296("wdl.gui.backup.description3");
   }

   public void m_41805697() {
      this.backupType = WorldBackupType.match(WDL.baseProps.getProperty("Backup", "ZIP"));
      this.f_78519977.add(new C_85125467(0, this.f_05230747 / 2 - 100, 32, this.getBackupButtonText()));
      this.f_78519977.add(new C_85125467(100, this.f_05230747 / 2 - 100, this.f_07021018 - 29, C_38554624.m_54126296("gui.done")));
   }

   public void m_30778170(C_85125467 button) {
      if (button.f_89460239) {
         if (button.f_92999450 == 0) {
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

            button.f_35112386 = this.getBackupButtonText();
         } else if (button.f_92999450 == 100) {
            C_85740840 parent2 = this.parent;
            this.f_78495264.m_52715402(parent2);
         }
      }
   }

   private String getBackupButtonText() {
      return C_38554624.m_54126296("wdl.gui.backup.backupMode", new Object[]{this.backupType.getDescription()});
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      Utils.drawListBackground(23, 32, 0, 0, this.f_07021018, this.f_05230747);
      GuiElementStatics.drawCenteredString(this.f_11884601, C_38554624.m_54126296("wdl.gui.backup.title"), this.f_05230747 / 2, 8, 16777215);
      super.m_93956703(mouseX, mouseY, partialTicks);
      Utils.drawGuiInfoBox(this.description, this.f_05230747 - 50, 3 * this.f_07021018 / 5, this.f_05230747, this.f_07021018, 48);
   }
}
