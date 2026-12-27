package wdl.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.EntryListWidget.Entry;

public class GuiEntityList extends EntryListWidget {
   private int largestWidth;
   private int totalWidth;
   private List entries;
   public final GuiWDLEntities parentGui;

   @Override
   public int getScrollbarPosition() {
      return this.parentGui.width / 2 + this.totalWidth / 2 + 10;
   }

   public static Minecraft getMinecraftForCategoryButtonDraw(GuiEntityList guiEntityList) {
      return guiEntityList.minecraft;
   }

   public static Minecraft getMinecraftForSliderPress(GuiEntityList guiEntityList) {
      return guiEntityList.minecraft;
   }

   public static Minecraft getMinecraftForCategoryDraw(GuiEntityList guiEntityList) {
      return guiEntityList.minecraft;
   }

   @Override
   public Entry getEntry(int n) {
      return (Entry)this.entries.get(n);
   }

   public static Minecraft getMinecraftForEntityButtonSound(GuiEntityList guiEntityList) {
      return guiEntityList.minecraft;
   }

   public static Minecraft getMinecraftForCategoryButtonPress(GuiEntityList guiEntityList) {
      return guiEntityList.minecraft;
   }

   public GuiEntityList(GuiWDLEntities guiWDLEntities) {
      super(GuiWDLEntities.getMinecraft(guiWDLEntities), guiWDLEntities.width, guiWDLEntities.height, 39, guiWDLEntities.height - 32, 20);
      this.parentGui = guiWDLEntities;
      this.entries = new GuiWDLEntitiesListEntries(this);
   }

   public static Minecraft getMinecraftForEntityButtonPress(GuiEntityList guiEntityList) {
      return guiEntityList.minecraft;
   }

   public static int setTotalWidth(GuiEntityList guiEntityList, int n) {
      return guiEntityList.totalWidth = n;
   }

   public static int setLargestWidth(GuiEntityList guiEntityList, int n) {
      return guiEntityList.largestWidth = n;
   }

   @Override
   public int size() {
      return this.entries.size();
   }

   public static Minecraft getMinecraftForEntityDraw(GuiEntityList guiEntityList) {
      return guiEntityList.minecraft;
   }

   public static Minecraft getMinecraftForCategoryButtonSound(GuiEntityList guiEntityList) {
      return guiEntityList.minecraft;
   }

   public static int getLargestWidth(GuiEntityList guiEntityList) {
      return guiEntityList.largestWidth;
   }

   public static Minecraft getMinecraftForEntityButtonDraw(GuiEntityList guiEntityList) {
      return guiEntityList.minecraft;
   }

   public static int getTotalWidth(GuiEntityList guiEntityList) {
      return guiEntityList.totalWidth;
   }

   public static Minecraft getMinecraftForEntityFontHeight(GuiEntityList guiEntityList) {
      return guiEntityList.minecraft;
   }

   public static Minecraft getMinecraftForCategoryFontHeight(GuiEntityList guiEntityList) {
      return guiEntityList.minecraft;
   }

   public static Minecraft getMinecraftForSliderDraw(GuiEntityList guiEntityList) {
      return guiEntityList.minecraft;
   }

   public static Minecraft getMinecraftForCategoryWidth(GuiEntityList guiEntityList) {
      return guiEntityList.minecraft;
   }
}
