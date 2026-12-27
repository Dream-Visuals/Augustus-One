package wdl.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_90932323;
import net.minecraft.unmapped.C_90932323.C_14718929;

public class GuiMessageTypeList extends C_90932323 {
   private List entries;
   public final GuiWDLMessages parentGui;

   public static Minecraft getMinecraftForTypeButtonPress(GuiMessageTypeList guiMessageTypeList) {
      return guiMessageTypeList.f_42297045;
   }

   public static Minecraft getMinecraftForCategoryButtonDraw(GuiMessageTypeList guiMessageTypeList) {
      return guiMessageTypeList.f_42297045;
   }

   public static Minecraft getMinecraftForTypeButtonSound(GuiMessageTypeList guiMessageTypeList) {
      return guiMessageTypeList.f_42297045;
   }

   public C_14718929 m_35436980(int n) {
      return (C_14718929)this.entries.get(n);
   }

   public static Minecraft getMinecraftForCategoryFontHeight(GuiMessageTypeList guiMessageTypeList) {
      return guiMessageTypeList.f_42297045;
   }

   public int m_87897431() {
      return this.entries.size();
   }

   public static Minecraft getMinecraftForCategoryButtonPress(GuiMessageTypeList guiMessageTypeList) {
      return guiMessageTypeList.f_42297045;
   }

   public GuiMessageTypeList(GuiWDLMessages guiWDLMessages) {
      super(GuiWDLMessages.getMinecraft(guiWDLMessages), guiWDLMessages.f_05230747, guiWDLMessages.f_07021018, 39, guiWDLMessages.f_07021018 - 32, 20);
      this.parentGui = guiWDLMessages;
      this.entries = new MessageTypeEntryList(this);
   }

   public static Minecraft getMinecraftForTypeButtonDraw(GuiMessageTypeList guiMessageTypeList) {
      return guiMessageTypeList.f_42297045;
   }

   public static Minecraft getMinecraftForCategoryButtonSound(GuiMessageTypeList guiMessageTypeList) {
      return guiMessageTypeList.f_42297045;
   }
}
