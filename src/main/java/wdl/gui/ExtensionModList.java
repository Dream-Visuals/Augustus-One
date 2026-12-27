package wdl.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.EntryListWidget.Entry;

public class ExtensionModList extends EntryListWidget {
   private List entries;
   public final GuiWDLExtensions parentGui;

   public static Minecraft getMinecraftForSettingsButtonPress(ExtensionModList extensionModList) {
      return extensionModList.minecraft;
   }

   @Override
   public int getScrollbarPosition() {
      return this.parentGui.width - 10;
   }

   @Override
   public boolean isEntrySelected(int n) {
      return n == GuiWDLExtensions.getSelectedModIndex(this.parentGui);
   }

   @Override
   public int getRowWidth() {
      return this.parentGui.width - 20;
   }

   public static Minecraft getMinecraftForDisableButtonPress(ExtensionModList extensionModList) {
      return extensionModList.minecraft;
   }

   public static Minecraft getMinecraftForSelectSound(ExtensionModList extensionModList) {
      return extensionModList.minecraft;
   }

   @Override
   public void render(int mouseX2, int mouseY2, float partialTicks) {
      this.height = this.maxY = GuiWDLExtensions.getBottomLocation(this.parentGui);
      super.render(mouseX2, mouseY2, partialTicks);
   }

   public static Minecraft getMinecraftForSettingsButtonSound(ExtensionModList extensionModList) {
      return extensionModList.minecraft;
   }

   public static Minecraft getMinecraftForSettingsButtonDraw(ExtensionModList extensionModList) {
      return extensionModList.minecraft;
   }

   @Override
   public void handleMouse() {
      if (this.mouseY < GuiWDLExtensions.getBottomLocation(this.parentGui)) {
         super.handleMouse();
      }
   }

   public static Minecraft getMinecraftForDisableButtonDraw(ExtensionModList extensionModList) {
      return extensionModList.minecraft;
   }

   public static Minecraft getMinecraftForDisableButtonSound(ExtensionModList extensionModList) {
      return extensionModList.minecraft;
   }

   @Override
   public int size() {
      return this.entries.size();
   }

   public ExtensionModList(GuiWDLExtensions guiWDLExtensions) {
      super(
         GuiWDLExtensions.getMinecraftForModList(guiWDLExtensions),
         guiWDLExtensions.width,
         GuiWDLExtensions.getBottomLocation(guiWDLExtensions),
         23,
         GuiWDLExtensions.getBottomLocation(guiWDLExtensions),
         22
      );
      this.parentGui = guiWDLExtensions;
      this.entries = new ExtensionModEntryList(this);
      this.renderSelectionHighlight = true;
   }

   @Override
   public Entry getEntry(int n) {
      return (Entry)this.entries.get(n);
   }
}
