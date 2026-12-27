package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import wdl.WDL;
import wdl.WDLPluginChannels;

public class GuiWDLEntities extends C_85740840 {
   private GuiEntityList entityList;
   private C_85740840 parent;
   private C_85125467 rangeModeButton;
   private C_85125467 presetsButton;
   private String mode;

   private String getRangeModeText() {
      String property = WDL.worldProps.getProperty("Entity.TrackDistanceMode");
      return C_38554624.m_54126296("wdl.gui.entities.trackDistanceMode." + property);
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
      this.rangeModeButton.f_35112386 = this.getRangeModeText();
      this.presetsButton.f_89460239 = this.shouldEnablePresetsButton();
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      if (!this.entityList.m_29843171(mouseX, mouseY, mouseButton)) {
         super.m_23755539(mouseX, mouseY, mouseButton);
      }
   }

   public void m_29921564() {
      super.m_29921564();
      this.entityList.m_97643239();
   }

   public void m_30778170(C_85125467 button) {
      if (button.f_92999450 == 100) {
         this.cycleRangeMode();
      }

      if (button.f_92999450 == 101 && button.f_89460239) {
         this.f_78495264.m_52715402(new GuiWDLEntityRangePresets(this));
      }

      if (button.f_92999450 == 200) {
         C_85740840 parent2 = this.parent;
         this.f_78495264.m_52715402(parent2);
      }
   }

   public void m_41805697() {
      this.f_78519977.add(new C_85125467(200, this.f_05230747 / 2 - 100, this.f_07021018 - 29, "OK"));
      this.rangeModeButton = new C_85125467(100, this.f_05230747 / 2 - 155, 18, 150, 20, this.getRangeModeText());
      this.presetsButton = new C_85125467(101, this.f_05230747 / 2 + 5, 18, 150, 20, C_38554624.m_54126296("wdl.gui.entities.rangePresets"));
      this.mode = WDL.worldProps.getProperty("Entity.TrackDistanceMode");
      this.presetsButton.f_89460239 = this.shouldEnablePresetsButton();
      this.f_78519977.add(this.rangeModeButton);
      this.f_78519977.add(this.presetsButton);
      this.entityList = new GuiEntityList(this);
   }

   public static Minecraft getMinecraft(GuiWDLEntities guiWDLEntities) {
      return guiWDLEntities.f_78495264;
   }

   public GuiWDLEntities(C_85740840 screen) {
      this.parent = screen;
   }

   private boolean shouldEnablePresetsButton() {
      return this.mode.equals("user");
   }

   public void m_47002234() {
      WDL.saveProps();
   }

   public static C_23014920 getFontRenderer(GuiWDLEntities guiWDLEntities) {
      return guiWDLEntities.f_11884601;
   }

   public void m_47537840(int mouseX, int mouseY, int state) {
      if (!this.entityList.m_33824159(mouseX, mouseY, state)) {
         super.m_47537840(mouseX, mouseY, state);
      }
   }

   public static String getMode(GuiWDLEntities guiWDLEntities) {
      return guiWDLEntities.mode;
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      this.m_34695786();
      this.entityList.m_60498464(mouseX, mouseY, partialTicks);
      GuiElementStatics.drawCenteredString(this.f_11884601, C_38554624.m_54126296("wdl.gui.entities.title"), this.f_05230747 / 2, 8, 16777215);
      super.m_93956703(mouseX, mouseY, partialTicks);
   }
}
