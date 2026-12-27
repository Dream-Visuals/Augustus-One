package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22481487;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import wdl.WDL;
import wdl.WDLMessages;

public class GuiWDLMessages extends C_85740840 {
   private String hoveredButtonDescription = null;
   private C_85740840 parent;
   private GuiMessageTypeList list;
   private C_85125467 enableAllButton;
   private C_85125467 resetButton;

   public static String setHoveredButtonDescription(GuiWDLMessages guiWDLMessages, String str) {
      return guiWDLMessages.hoveredButtonDescription = str;
   }

   public void m_05721067(boolean flag, int n) {
      if (flag && n == 101) {
         WDLMessages.resetEnabledToDefaults();
      }

      this.f_78495264.m_52715402(this);
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      this.hoveredButtonDescription = null;
      this.m_34695786();
      this.list.m_60498464(mouseX, mouseY, partialTicks);
      GuiElementStatics.drawCenteredString(
         this.f_11884601, C_38554624.m_54126296("wdl.gui.messages.message.title"), this.f_05230747 / 2, 8, 16777215
      );
      super.m_93956703(mouseX, mouseY, partialTicks);
      if (this.hoveredButtonDescription != null) {
         Utils.drawGuiInfoBox(this.hoveredButtonDescription, this.f_05230747, this.f_07021018, 48);
      } else if (this.enableAllButton.m_26949167()) {
         Utils.drawGuiInfoBox(C_38554624.m_54126296("wdl.gui.messages.all.description"), this.f_05230747, this.f_07021018, 48);
      } else if (this.resetButton.m_26949167()) {
         Utils.drawGuiInfoBox(C_38554624.m_54126296("wdl.gui.messages.reset.description"), this.f_05230747, this.f_07021018, 48);
      }
   }

   public void m_41805697() {
      this.enableAllButton = new C_85125467(100, this.f_05230747 / 2 - 155, 18, 150, 20, this.getAllEnabledText());
      this.f_78519977.add(this.enableAllButton);
      this.resetButton = new C_85125467(101, this.f_05230747 / 2 + 5, 18, 150, 20, C_38554624.m_54126296("wdl.gui.messages.reset"));
      this.f_78519977.add(this.resetButton);
      this.list = new GuiMessageTypeList(this);
      this.f_78519977.add(new C_85125467(102, this.f_05230747 / 2 - 100, this.f_07021018 - 29, C_38554624.m_54126296("gui.done")));
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      if (!this.list.m_29843171(mouseX, mouseY, mouseButton)) {
         super.m_23755539(mouseX, mouseY, mouseButton);
      }
   }

   private String getAllEnabledText() {
      return C_38554624.m_54126296("wdl.gui.messages.all." + WDLMessages.enableAllMessages);
   }

   public void m_30778170(C_85125467 button) {
      if (button.f_89460239) {
         if (button.f_92999450 == 100) {
            WDLMessages.enableAllMessages ^= true;
            WDL.baseProps.setProperty("Messages.enableAll", Boolean.toString(WDLMessages.enableAllMessages));
            button.f_35112386 = this.getAllEnabledText();
         } else if (button.f_92999450 == 101) {
            Minecraft mc2 = this.f_78495264;
            C_22481487 guiYesNo = new C_22481487(
               this,
               C_38554624.m_54126296("wdl.gui.messages.reset.confirm.title"),
               C_38554624.m_54126296("wdl.gui.messages.reset.confirm.subtitle"),
               101
            );
            mc2.m_52715402(guiYesNo);
         } else if (button.f_92999450 == 102) {
            C_85740840 parent2 = this.parent;
            this.f_78495264.m_52715402(parent2);
         }
      }
   }

   public static C_23014920 getFontRenderer(GuiWDLMessages guiWDLMessages) {
      return guiWDLMessages.f_11884601;
   }

   public void m_47002234() {
      WDL.saveProps();
   }

   public GuiWDLMessages(C_85740840 screen) {
      this.parent = screen;
   }

   public static Minecraft getMinecraft(GuiWDLMessages guiWDLMessages) {
      return guiWDLMessages.f_78495264;
   }

   public void m_29921564() {
      super.m_29921564();
      this.list.m_97643239();
   }

   public void m_47537840(int mouseX, int mouseY, int state) {
      if (!this.list.m_33824159(mouseX, mouseY, state)) {
         super.m_47537840(mouseX, mouseY, state);
      }
   }
}
