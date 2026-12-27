package wdl.gui;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.resource.language.I18n;
import wdl.api.ModInfo;

public class GuiWDLExtensions extends Screen {
   private int bottomLocation;
   private static final int TOP_HEIGHT = 23;
   private static final int MIDDLE_HEIGHT = 19;
   private static final int BOTTOM_HEIGHT = 32;
   private int selectedModIndex = -1;
   private final Screen parent;
   private ExtensionModList list;
   private GuiWDLExtensionsModDetailList detailsList;
   private boolean dragging = false;
   private int dragOffset;

   public static void updateDetailsListFor(GuiWDLExtensions guiWDLExtensions, ModInfo modInfo) {
      guiWDLExtensions.updateDetailsList(modInfo);
   }

   public static TextRenderer getFontRendererForEntryHeight(GuiWDLExtensions guiWDLExtensions) {
      return guiWDLExtensions.textRenderer;
   }

   public static int getBottomLocation(GuiWDLExtensions guiWDLExtensions) {
      return guiWDLExtensions.bottomLocation;
   }

   @Override
   public void mouseDragged(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      if (this.dragging) {
         this.bottomLocation = mouseY - this.dragOffset;
      }

      if (this.bottomLocation < 31) {
         this.bottomLocation = 31;
      }

      if (this.bottomLocation > this.height - 32 - 8) {
         this.bottomLocation = this.height - 32 - 8;
      }
   }

   public static Minecraft getMinecraftForDetailList(GuiWDLExtensions guiWDLExtensions) {
      return guiWDLExtensions.minecraft;
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY, int state) {
      this.dragging = false;
      if (!this.list.mouseReleased(mouseX, mouseY, state) && !this.detailsList.mouseReleased(mouseX, mouseY, state)) {
         super.mouseReleased(mouseX, mouseY, state);
      }
   }

   @Override
   public void init() {
      this.bottomLocation = this.height - 100;
      this.dragging = false;
      this.list = new ExtensionModList(this);
      this.detailsList = new GuiWDLExtensionsModDetailList(this);
      this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height - 29, I18n.translate("gui.done", new Object[0])));
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      if (this.bottomLocation < 56) {
         this.bottomLocation = 56;
      }

      if (this.bottomLocation > this.height - 19 - 32 - 33) {
         this.bottomLocation = this.height - 19 - 32 - 33;
      }

      this.list.render(mouseX, mouseY, partialTicks);
      this.detailsList.render(mouseX, mouseY, partialTicks);
      drawCenteredString(this.textRenderer, I18n.translate("wdl.gui.extensions.title", new Object[0]), this.width / 2, 8, 16777215);
      super.render(mouseX, mouseY, partialTicks);
   }

   @Override
   public void handleMouse() throws IOException {
      super.handleMouse();
      this.list.handleMouse();
      this.detailsList.handleMouse();
   }

   @Override
   public void buttonClicked(ButtonWidget button) throws IOException {
      if (button.id == 0) {
         Screen parent2 = this.parent;
         this.minecraft.openScreen(parent2);
      }
   }

   private void updateDetailsList(ModInfo modInfo) {
      this.detailsList.clearLines();
      if (modInfo != null) {
         String info = modInfo.getInfo();
         this.detailsList.addLine(info);
      }
   }

   public GuiWDLExtensions(Screen screen) {
      this.parent = screen;
   }

   public static TextRenderer getFontRendererForDetailsCaption(GuiWDLExtensions guiWDLExtensions) {
      return guiWDLExtensions.textRenderer;
   }

   public static int getSelectedModIndex(GuiWDLExtensions guiWDLExtensions) {
      return guiWDLExtensions.selectedModIndex;
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      if (mouseY > this.bottomLocation && mouseY < this.bottomLocation + 19) {
         this.dragging = true;
         this.dragOffset = mouseY - this.bottomLocation;
      } else if (!this.list.mouseClicked(mouseX, mouseY, mouseButton) && !this.detailsList.mouseClicked(mouseX, mouseY, mouseButton)) {
         super.mouseClicked(mouseX, mouseY, mouseButton);
      }
   }

   public static TextRenderer getFontRendererForEntryDraw(GuiWDLExtensions guiWDLExtensions) {
      return guiWDLExtensions.textRenderer;
   }

   public static int setSelectedModIndex(GuiWDLExtensions guiWDLExtensions, int n) {
      return guiWDLExtensions.selectedModIndex = n;
   }

   public static Minecraft getMinecraftForModList(GuiWDLExtensions guiWDLExtensions) {
      return guiWDLExtensions.minecraft;
   }
}
