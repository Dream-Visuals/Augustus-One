package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_38554624;

public class GuiWDLExtensionsModDetailList extends TextList {
   public final GuiWDLExtensions parentGui;

   public void m_60498464(int mouseX2, int mouseY2, float partialTicks) {
      C_37925375.m_36201038(0.0F, GuiWDLExtensions.getBottomLocation(this.parentGui), 0.0F);
      this.f_41056205 = this.parentGui.f_07021018 - GuiWDLExtensions.getBottomLocation(this.parentGui);
      this.f_46226834 = this.f_41056205 - 32;
      super.m_60498464(mouseX2, mouseY2, partialTicks);
      GuiElementStatics.drawCenteredString(
         GuiWDLExtensions.getFontRendererForDetailsCaption(this.parentGui),
         C_38554624.m_54126296("wdl.gui.extensions.detailsCaption"),
         this.parentGui.f_05230747 / 2,
         5,
         16777215
      );
      C_37925375.m_36201038(0.0F, -GuiWDLExtensions.getBottomLocation(this.parentGui), 0.0F);
   }

   public GuiWDLExtensionsModDetailList(GuiWDLExtensions guiWDLExtensions) {
      super(
         GuiWDLExtensions.getMinecraftForDetailList(guiWDLExtensions),
         guiWDLExtensions.f_05230747,
         guiWDLExtensions.f_07021018 - GuiWDLExtensions.getBottomLocation(guiWDLExtensions),
         19,
         32
      );
      this.parentGui = guiWDLExtensions;
   }

   public void m_97643239() {
      this.f_57370134 = this.f_57370134 - GuiWDLExtensions.getBottomLocation(this.parentGui);
      if (this.f_57370134 > 0) {
         super.m_97643239();
      }

      this.f_57370134 = this.f_57370134 + GuiWDLExtensions.getBottomLocation(this.parentGui);
   }
}
