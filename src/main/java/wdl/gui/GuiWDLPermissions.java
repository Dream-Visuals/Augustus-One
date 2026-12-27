package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import wdl.WDL;
import wdl.WDLPluginChannels;

public class GuiWDLPermissions extends C_85740840 {
   private static final int TOP_MARGIN = 61;
   private static final int BOTTOM_MARGIN = 32;
   private C_85125467 reloadButton;
   private int refreshTicks = -1;
   private final C_85740840 parent;
   private TextList list;

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      if (this.list != null) {
         this.list.m_60498464(mouseX, mouseY, partialTicks);
         GuiElementStatics.drawCenteredString(this.f_11884601, "Permission info", this.f_05230747 / 2, 8, 16777215);
         if (!WDLPluginChannels.hasPermissions()) {
            GuiElementStatics.drawCenteredString(
               this.f_11884601,
               "No permissions received; defaulting to everything enabled.",
               this.f_05230747 / 2,
               (this.f_07021018 - 32 - 23) / 2 + 23 - this.f_11884601.f_30706543 / 2,
               16777215
            );
         }

         super.m_93956703(mouseX, mouseY, partialTicks);
      }
   }

   public void m_47002234() {
      WDL.saveProps();
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      this.list.m_29843171(mouseX, mouseY, mouseButton);
      super.m_23755539(mouseX, mouseY, mouseButton);
   }

   public void m_47537840(int mouseX, int mouseY, int state) {
      if (!this.list.m_33824159(mouseX, mouseY, state)) {
         super.m_47537840(mouseX, mouseY, state);
      }
   }

   public void m_30778170(C_85125467 button) {
      if (button.f_92999450 == 1) {
         button.f_89460239 = false;
         button.f_35112386 = "Refershing...";
         this.refreshTicks = 50;
      }

      if (button.f_92999450 == 100) {
         C_85740840 parent2 = this.parent;
         this.f_78495264.m_52715402(parent2);
      }

      if (button.f_92999450 == 200) {
      }

      if (button.f_92999450 == 201) {
         this.f_78495264.m_52715402(new GuiWDLPermissionRequest(this.parent));
      }

      if (button.f_92999450 == 202) {
         this.f_78495264.m_52715402(new GuiWDLChunkOverrides(this.parent));
      }
   }

   public void m_53520780() {
      if (this.refreshTicks > 0) {
         this.refreshTicks--;
      } else if (this.refreshTicks == 0) {
         this.m_41805697();
         this.refreshTicks = -1;
      }
   }

   public GuiWDLPermissions(C_85740840 screen) {
      this.parent = screen;
   }

   public void m_29921564() {
      super.m_29921564();
      this.list.m_97643239();
   }

   public void m_41805697() {
      this.f_78519977.clear();
      this.f_78519977.add(new C_85125467(100, this.f_05230747 / 2 - 100, this.f_07021018 - 29, C_38554624.m_54126296("gui.done")));
      this.f_78519977.add(new C_85125467(200, this.f_05230747 / 2 - 155, 39, 100, 20, C_38554624.m_54126296("wdl.gui.permissions.current")));
      if (WDLPluginChannels.canRequestPermissions()) {
         this.f_78519977.add(new C_85125467(201, this.f_05230747 / 2 - 50, 39, 100, 20, C_38554624.m_54126296("wdl.gui.permissions.request")));
         this.f_78519977.add(new C_85125467(202, this.f_05230747 / 2 + 55, 39, 100, 20, C_38554624.m_54126296("wdl.gui.permissions.overrides")));
      }

      this.reloadButton = new C_85125467(1, this.f_05230747 / 2 + 5, 18, 150, 20, "Reload permissions");
      this.f_78519977.add(this.reloadButton);
      this.list = new TextList(this.f_78495264, this.f_05230747, this.f_07021018, 61, 32);
      this.list.addLine("§c§lThis is a work in progress.");
      if (WDLPluginChannels.hasPermissions()) {
         this.list.addBlankLine();
         if (!WDLPluginChannels.canRequestPermissions()) {
            this.list
               .addLine(
                  "§cThe serverside permission plugin is out of date and does support permission requests.  Please go ask a server administrator to update the plugin."
               );
            this.list.addBlankLine();
         }

         if (WDLPluginChannels.getRequestMessage() != null) {
            this.list.addLine("Note from the server moderators: ");
            this.list.addLine(WDLPluginChannels.getRequestMessage());
            this.list.addBlankLine();
         }

         this.list.addLine("These are your current permissions:");
         this.list.addLine("Can download: " + WDLPluginChannels.canDownloadInGeneral());
         this.list.addLine("Can save chunks as you move: " + WDLPluginChannels.canCacheChunks());
         if (!WDLPluginChannels.canCacheChunks() && WDLPluginChannels.canDownloadInGeneral()) {
            this.list.addLine("Nearby chunk save radius: " + WDLPluginChannels.getSaveRadius());
         }

         this.list.addLine("Can save entities: " + WDLPluginChannels.canSaveEntities());
         this.list.addLine("Can save tile entities: " + WDLPluginChannels.canSaveTileEntities());
         this.list.addLine("Can save containers: " + WDLPluginChannels.canSaveContainers());
         this.list
            .addLine("Received entity ranges: " + WDLPluginChannels.hasServerEntityRange() + " (" + WDLPluginChannels.getEntityRanges().size() + " total)");
      }
   }
}
