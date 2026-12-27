package wdl.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_90932323;
import net.minecraft.unmapped.C_90932323.C_14718929;

public class GuiWDLButtonList extends C_90932323 {
   private List entries;
   public final GuiWDL parentGui;

   public static Minecraft getMinecraftForButtonPress(GuiWDLButtonList guiWDLButtonList) {
      return guiWDLButtonList.f_42297045;
   }

   public static Minecraft getMinecraftForOpenScreen(GuiWDLButtonList guiWDLButtonList) {
      return guiWDLButtonList.f_42297045;
   }

   public static Minecraft getMinecraftForButtonDraw(GuiWDLButtonList guiWDLButtonList) {
      return guiWDLButtonList.f_42297045;
   }

   public GuiWDLButtonList(GuiWDL guiWDL) {
      super(GuiWDL.getMinecraftForButtonList(guiWDL), guiWDL.f_05230747, guiWDL.f_07021018, 39, guiWDL.f_07021018 - 32, 20);
      this.parentGui = guiWDL;
      this.entries = new GuiWDLButtonEntries(this);
   }

   public int m_87897431() {
      return this.entries.size();
   }

   public C_14718929 m_35436980(int n) {
      return (C_14718929)this.entries.get(n);
   }

   public static Minecraft getMinecraftForButtonSound(GuiWDLButtonList guiWDLButtonList) {
      return guiWDLButtonList.f_42297045;
   }
}
