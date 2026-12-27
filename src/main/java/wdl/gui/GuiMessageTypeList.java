package wdl.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.EntryListWidget.Entry;

public class GuiMessageTypeList extends EntryListWidget {
   private List entries;
   public final GuiWDLMessages parentGui;

   public static Minecraft getMinecraftForTypeButtonPress(GuiMessageTypeList guiMessageTypeList) {
      return guiMessageTypeList.minecraft;
   }

   public static Minecraft getMinecraftForCategoryButtonDraw(GuiMessageTypeList guiMessageTypeList) {
      return guiMessageTypeList.minecraft;
   }

   public static Minecraft getMinecraftForTypeButtonSound(GuiMessageTypeList guiMessageTypeList) {
      return guiMessageTypeList.minecraft;
   }

   @Override
   public Entry getEntry(int n) {
      return (Entry)this.entries.get(n);
   }

   public static Minecraft getMinecraftForCategoryFontHeight(GuiMessageTypeList guiMessageTypeList) {
      return guiMessageTypeList.minecraft;
   }

   @Override
   public int size() {
      return this.entries.size();
   }

   public static Minecraft getMinecraftForCategoryButtonPress(GuiMessageTypeList guiMessageTypeList) {
      return guiMessageTypeList.minecraft;
   }

   public GuiMessageTypeList(GuiWDLMessages guiWDLMessages) {
      super(GuiWDLMessages.getMinecraft(guiWDLMessages), guiWDLMessages.width, guiWDLMessages.height, 39, guiWDLMessages.height - 32, 20);
      this.parentGui = guiWDLMessages;
      this.entries = new MessageTypeEntryList(this);
   }

   public static Minecraft getMinecraftForTypeButtonDraw(GuiMessageTypeList guiMessageTypeList) {
      return guiMessageTypeList.minecraft;
   }

   public static Minecraft getMinecraftForCategoryButtonSound(GuiMessageTypeList guiMessageTypeList) {
      return guiMessageTypeList.minecraft;
   }
}
