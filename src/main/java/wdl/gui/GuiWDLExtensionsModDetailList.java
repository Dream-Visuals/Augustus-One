package wdl.gui;

import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;

public class GuiWDLExtensionsModDetailList extends TextList {
   public final GuiWDLExtensions parentGui;

   @Override
   public void render(int mouseX2, int mouseY2, float partialTicks) {
      GlStateManager.translatef(0.0F, GuiWDLExtensions.getBottomLocation(this.parentGui), 0.0F);
      this.height = this.parentGui.height - GuiWDLExtensions.getBottomLocation(this.parentGui);
      this.maxY = this.height - 32;
      super.render(mouseX2, mouseY2, partialTicks);
      GuiElement.drawCenteredString(
         GuiWDLExtensions.getFontRendererForDetailsCaption(this.parentGui),
         I18n.translate("wdl.gui.extensions.detailsCaption", new Object[0]),
         this.parentGui.width / 2,
         5,
         16777215
      );
      GlStateManager.translatef(0.0F, -GuiWDLExtensions.getBottomLocation(this.parentGui), 0.0F);
   }

   public GuiWDLExtensionsModDetailList(GuiWDLExtensions guiWDLExtensions) {
      super(
         GuiWDLExtensions.getMinecraftForDetailList(guiWDLExtensions),
         guiWDLExtensions.width,
         guiWDLExtensions.height - GuiWDLExtensions.getBottomLocation(guiWDLExtensions),
         19,
         32
      );
      this.parentGui = guiWDLExtensions;
   }

   @Override
   public void handleMouse() {
      this.mouseY = this.mouseY - GuiWDLExtensions.getBottomLocation(this.parentGui);
      if (this.mouseY > 0) {
         super.handleMouse();
      }

      this.mouseY = this.mouseY + GuiWDLExtensions.getBottomLocation(this.parentGui);
   }
}
