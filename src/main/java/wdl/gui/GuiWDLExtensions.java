package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import wdl.api.ModInfo;

public class GuiWDLExtensions extends C_85740840 {
   private int bottomLocation;
   private static final int TOP_HEIGHT = 23;
   private static final int MIDDLE_HEIGHT = 19;
   private static final int BOTTOM_HEIGHT = 32;
   private int selectedModIndex = -1;
   private final C_85740840 parent;
   private ExtensionModList list;
   private GuiWDLExtensionsModDetailList detailsList;
   private boolean dragging = false;
   private int dragOffset;

   public static void updateDetailsListFor(GuiWDLExtensions guiWDLExtensions, ModInfo modInfo) {
      guiWDLExtensions.updateDetailsList(modInfo);
   }

   public static C_23014920 getFontRendererForEntryHeight(GuiWDLExtensions guiWDLExtensions) {
      return guiWDLExtensions.f_11884601;
   }

   public static int getBottomLocation(GuiWDLExtensions guiWDLExtensions) {
      return guiWDLExtensions.bottomLocation;
   }

   public void m_52921597(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      if (this.dragging) {
         this.bottomLocation = mouseY - this.dragOffset;
      }

      if (this.bottomLocation < 31) {
         this.bottomLocation = 31;
      }

      if (this.bottomLocation > this.f_07021018 - 32 - 8) {
         this.bottomLocation = this.f_07021018 - 32 - 8;
      }
   }

   public static Minecraft getMinecraftForDetailList(GuiWDLExtensions guiWDLExtensions) {
      return guiWDLExtensions.f_78495264;
   }

   public void m_47537840(int mouseX, int mouseY, int state) {
      this.dragging = false;
      if (!this.list.m_33824159(mouseX, mouseY, state) && !this.detailsList.m_33824159(mouseX, mouseY, state)) {
         super.m_47537840(mouseX, mouseY, state);
      }
   }

   public void m_41805697() {
      this.bottomLocation = this.f_07021018 - 100;
      this.dragging = false;
      this.list = new ExtensionModList(this);
      this.detailsList = new GuiWDLExtensionsModDetailList(this);
      this.f_78519977.add(new C_85125467(0, this.f_05230747 / 2 - 100, this.f_07021018 - 29, C_38554624.m_54126296("gui.done")));
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      this.m_34695786();
      if (this.bottomLocation < 56) {
         this.bottomLocation = 56;
      }

      if (this.bottomLocation > this.f_07021018 - 19 - 32 - 33) {
         this.bottomLocation = this.f_07021018 - 19 - 32 - 33;
      }

      this.list.m_60498464(mouseX, mouseY, partialTicks);
      this.detailsList.m_60498464(mouseX, mouseY, partialTicks);
      GuiElementStatics.drawCenteredString(this.f_11884601, C_38554624.m_54126296("wdl.gui.extensions.title"), this.f_05230747 / 2, 8, 16777215);
      super.m_93956703(mouseX, mouseY, partialTicks);
   }

   public void m_29921564() {
      super.m_29921564();
      this.list.m_97643239();
      this.detailsList.m_97643239();
   }

   public void m_30778170(C_85125467 button) {
      if (button.f_92999450 == 0) {
         C_85740840 parent2 = this.parent;
         this.f_78495264.m_52715402(parent2);
      }
   }

   private void updateDetailsList(ModInfo modInfo) {
      this.detailsList.clearLines();
      if (modInfo != null) {
         String info = modInfo.getInfo();
         this.detailsList.addLine(info);
      }
   }

   public GuiWDLExtensions(C_85740840 screen) {
      this.parent = screen;
   }

   public static C_23014920 getFontRendererForDetailsCaption(GuiWDLExtensions guiWDLExtensions) {
      return guiWDLExtensions.f_11884601;
   }

   public static int getSelectedModIndex(GuiWDLExtensions guiWDLExtensions) {
      return guiWDLExtensions.selectedModIndex;
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      if (mouseY > this.bottomLocation && mouseY < this.bottomLocation + 19) {
         this.dragging = true;
         this.dragOffset = mouseY - this.bottomLocation;
      } else if (!this.list.m_29843171(mouseX, mouseY, mouseButton) && !this.detailsList.m_29843171(mouseX, mouseY, mouseButton)) {
         super.m_23755539(mouseX, mouseY, mouseButton);
      }
   }

   public static C_23014920 getFontRendererForEntryDraw(GuiWDLExtensions guiWDLExtensions) {
      return guiWDLExtensions.f_11884601;
   }

   public static int setSelectedModIndex(GuiWDLExtensions guiWDLExtensions, int n) {
      return guiWDLExtensions.selectedModIndex = n;
   }

   public static Minecraft getMinecraftForModList(GuiWDLExtensions guiWDLExtensions) {
      return guiWDLExtensions.f_78495264;
   }
}
