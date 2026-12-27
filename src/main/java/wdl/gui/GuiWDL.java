package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import wdl.WDL;

public class GuiWDL extends C_85740840 {
   private String displayedTooltip = null;
   private String title = "";
   private C_85740840 parent;
   private C_16178213 worldname;
   private GuiWDLButtonList list;

   public static Minecraft getMinecraftForButtonList(GuiWDL guiWDL) {
      return guiWDL.f_78495264;
   }

   public static Minecraft getMinecraftForMultiworldSelect(GuiWDL guiWDL) {
      return guiWDL.f_78495264;
   }

   public void m_29116903(char typedChar, int keyCode) {
      super.m_29116903(typedChar, keyCode);
      this.worldname.m_47314154(typedChar, keyCode);
   }

   public void m_47002234() {
      if (this.worldname != null) {
         WDL.baseProps.setProperty("ServerName", this.worldname.m_79292215());
         WDL.saveProps();
      }
   }

   public static String setDisplayedTooltip(GuiWDL guiWDL, String str) {
      return guiWDL.displayedTooltip = str;
   }

   public void m_47537840(int mouseX, int mouseY, int state) {
      if (!this.list.m_33824159(mouseX, mouseY, state)) {
         super.m_47537840(mouseX, mouseY, state);
      }
   }

   public GuiWDL(C_85740840 screen) {
      this.parent = screen;
   }

   public void m_53520780() {
      this.worldname.m_85307449();
      super.m_53520780();
   }

   public static Minecraft getMinecraftForMultiworldCancel(GuiWDL guiWDL) {
      return guiWDL.f_78495264;
   }

   public static Minecraft getMinecraftForSetupSelected(GuiWDL guiWDL) {
      return guiWDL.f_78495264;
   }

   public static Minecraft getMinecraftForSetupCancel(GuiWDL guiWDL) {
      return guiWDL.f_78495264;
   }

   public void m_41805697() {
      if (WDL.isMultiworld && WDL.worldName.isEmpty()) {
         this.f_78495264
            .m_52715402(
               new GuiWDLMultiworldSelect(
                  C_38554624.m_54126296("wdl.gui.multiworldSelect.title.changeOptions"), new GuiWDLOptionsMultiworldSelectCallback(this)
               )
            );
      } else if (!WDL.propsFound) {
         this.f_78495264.m_52715402(new GuiWDLMultiworld(new GuiWDLOptionsMultiworldCallback(this)));
      } else {
         this.f_78519977.clear();
         this.title = C_38554624.m_54126296("wdl.gui.wdl.title", new Object[]{WDL.baseFolderName.replace('@', ':')});
         if (WDL.baseProps.getProperty("ServerName").isEmpty()) {
            WDL.baseProps.setProperty("ServerName", WDL.getServerName());
         }

         this.worldname = new C_16178213(42, this.f_11884601, this.f_05230747 / 2 - 155, 19, 150, 18);
         this.worldname.m_31911570(WDL.baseProps.getProperty("ServerName"));
         this.f_78519977.add(new C_85125467(100, this.f_05230747 / 2 - 100, this.f_07021018 - 29, C_38554624.m_54126296("gui.done")));
         this.list = new GuiWDLButtonList(this);
      }
   }

   public void m_30778170(C_85125467 button) {
      if (button.f_89460239 && button.f_92999450 == 100) {
         C_85740840 parent2 = this.parent;
         this.f_78495264.m_52715402(parent2);
      }
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      this.list.m_29843171(mouseX, mouseY, mouseButton);
      super.m_23755539(mouseX, mouseY, mouseButton);
      this.worldname.m_27301372(mouseX, mouseY, mouseButton);
   }

   public static Minecraft getMinecraftForWorldSelected(GuiWDL guiWDL) {
      return guiWDL.f_78495264;
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      this.m_34695786();
      this.displayedTooltip = null;
      this.list.m_60498464(mouseX, mouseY, partialTicks);
      GuiElementStatics.drawCenteredString(this.f_11884601, this.title, this.f_05230747 / 2, 8, 16777215);
      String str = C_38554624.m_54126296("wdl.gui.wdl.worldname");
      this.m_62884682(this.f_11884601, str, this.worldname.f_62122459 - this.f_11884601.m_09235706(str + " "), 26, 16777215);
      this.worldname.m_30049367();
      super.m_93956703(mouseX, mouseY, partialTicks);
      Utils.drawGuiInfoBox(this.displayedTooltip, this.f_05230747, this.f_07021018, 48);
   }

   public static Minecraft getMinecraftForSelectCancel(GuiWDL guiWDL) {
      return guiWDL.f_78495264;
   }

   public static Minecraft getMinecraftForReturnToOptions(GuiWDL guiWDL) {
      return guiWDL.f_78495264;
   }

   public void m_29921564() {
      super.m_29921564();
      this.list.m_97643239();
   }
}
