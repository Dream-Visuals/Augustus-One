package wdl.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_90932323;
import net.minecraft.unmapped.C_90932323.C_14718929;

public class GuiEntityList extends C_90932323 {
   private int largestWidth;
   private int totalWidth;
   private List entries;
   public final GuiWDLEntities parentGui;

   public int m_11670522() {
      return this.parentGui.f_05230747 / 2 + this.totalWidth / 2 + 10;
   }

   public static Minecraft getMinecraftForCategoryButtonDraw(GuiEntityList guiEntityList) {
      return guiEntityList.f_42297045;
   }

   public static Minecraft getMinecraftForSliderPress(GuiEntityList guiEntityList) {
      return guiEntityList.f_42297045;
   }

   public static Minecraft getMinecraftForCategoryDraw(GuiEntityList guiEntityList) {
      return guiEntityList.f_42297045;
   }

   public C_14718929 m_35436980(int n) {
      return (C_14718929)this.entries.get(n);
   }

   public static Minecraft getMinecraftForEntityButtonSound(GuiEntityList guiEntityList) {
      return guiEntityList.f_42297045;
   }

   public static Minecraft getMinecraftForCategoryButtonPress(GuiEntityList guiEntityList) {
      return guiEntityList.f_42297045;
   }

   public GuiEntityList(GuiWDLEntities guiWDLEntities) {
      super(GuiWDLEntities.getMinecraft(guiWDLEntities), guiWDLEntities.f_05230747, guiWDLEntities.f_07021018, 39, guiWDLEntities.f_07021018 - 32, 20);
      this.parentGui = guiWDLEntities;
      this.entries = new GuiWDLEntitiesListEntries(this);
   }

   public static Minecraft getMinecraftForEntityButtonPress(GuiEntityList guiEntityList) {
      return guiEntityList.f_42297045;
   }

   public static int setTotalWidth(GuiEntityList guiEntityList, int n) {
      return guiEntityList.totalWidth = n;
   }

   public static int setLargestWidth(GuiEntityList guiEntityList, int n) {
      return guiEntityList.largestWidth = n;
   }

   public int m_87897431() {
      return this.entries.size();
   }

   public static Minecraft getMinecraftForEntityDraw(GuiEntityList guiEntityList) {
      return guiEntityList.f_42297045;
   }

   public static Minecraft getMinecraftForCategoryButtonSound(GuiEntityList guiEntityList) {
      return guiEntityList.f_42297045;
   }

   public static int getLargestWidth(GuiEntityList guiEntityList) {
      return guiEntityList.largestWidth;
   }

   public static Minecraft getMinecraftForEntityButtonDraw(GuiEntityList guiEntityList) {
      return guiEntityList.f_42297045;
   }

   public static int getTotalWidth(GuiEntityList guiEntityList) {
      return guiEntityList.totalWidth;
   }

   public static Minecraft getMinecraftForEntityFontHeight(GuiEntityList guiEntityList) {
      return guiEntityList.f_42297045;
   }

   public static Minecraft getMinecraftForCategoryFontHeight(GuiEntityList guiEntityList) {
      return guiEntityList.f_42297045;
   }

   public static Minecraft getMinecraftForSliderDraw(GuiEntityList guiEntityList) {
      return guiEntityList.f_42297045;
   }

   public static Minecraft getMinecraftForCategoryWidth(GuiEntityList guiEntityList) {
      return guiEntityList.f_42297045;
   }
}
