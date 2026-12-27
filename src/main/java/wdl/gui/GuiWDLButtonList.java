package wdl.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.EntryListWidget.Entry;

public class GuiWDLButtonList extends EntryListWidget {
   private List entries;
   public final GuiWDL parentGui;

   public static Minecraft getMinecraftForButtonPress(GuiWDLButtonList guiWDLButtonList) {
      return guiWDLButtonList.minecraft;
   }

   public static Minecraft getMinecraftForOpenScreen(GuiWDLButtonList guiWDLButtonList) {
      return guiWDLButtonList.minecraft;
   }

   public static Minecraft getMinecraftForButtonDraw(GuiWDLButtonList guiWDLButtonList) {
      return guiWDLButtonList.minecraft;
   }

   public GuiWDLButtonList(GuiWDL guiWDL) {
      super(GuiWDL.getMinecraftForButtonList(guiWDL), guiWDL.width, guiWDL.height, 39, guiWDL.height - 32, 20);
      this.parentGui = guiWDL;
      this.entries = new GuiWDLButtonEntries(this);
   }

   @Override
   public int size() {
      return this.entries.size();
   }

   @Override
   public Entry getEntry(int n) {
      return (Entry)this.entries.get(n);
   }

   public static Minecraft getMinecraftForButtonSound(GuiWDLButtonList guiWDLButtonList) {
      return guiWDLButtonList.minecraft;
   }
}
