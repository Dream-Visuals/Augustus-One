package wdl.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_90932323;
import net.minecraft.unmapped.C_90932323.C_14718929;

public class ExtensionModList extends C_90932323 {
   private List entries;
   public final GuiWDLExtensions parentGui;

   public static Minecraft getMinecraftForSettingsButtonPress(ExtensionModList extensionModList) {
      return extensionModList.f_42297045;
   }

   public int m_11670522() {
      return this.parentGui.f_05230747 - 10;
   }

   public boolean m_62450030(int n) {
      return n == GuiWDLExtensions.getSelectedModIndex(this.parentGui);
   }

   public int m_77111189() {
      return this.parentGui.f_05230747 - 20;
   }

   public static Minecraft getMinecraftForDisableButtonPress(ExtensionModList extensionModList) {
      return extensionModList.f_42297045;
   }

   public static Minecraft getMinecraftForSelectSound(ExtensionModList extensionModList) {
      return extensionModList.f_42297045;
   }

   public void m_60498464(int mouseX2, int mouseY2, float partialTicks) {
      this.f_41056205 = this.f_46226834 = GuiWDLExtensions.getBottomLocation(this.parentGui);
      super.m_60498464(mouseX2, mouseY2, partialTicks);
   }

   public static Minecraft getMinecraftForSettingsButtonSound(ExtensionModList extensionModList) {
      return extensionModList.f_42297045;
   }

   public static Minecraft getMinecraftForSettingsButtonDraw(ExtensionModList extensionModList) {
      return extensionModList.f_42297045;
   }

   public void m_97643239() {
      if (this.f_57370134 < GuiWDLExtensions.getBottomLocation(this.parentGui)) {
         super.m_97643239();
      }
   }

   public static Minecraft getMinecraftForDisableButtonDraw(ExtensionModList extensionModList) {
      return extensionModList.f_42297045;
   }

   public static Minecraft getMinecraftForDisableButtonSound(ExtensionModList extensionModList) {
      return extensionModList.f_42297045;
   }

   public int m_87897431() {
      return this.entries.size();
   }

   public ExtensionModList(GuiWDLExtensions guiWDLExtensions) {
      super(
         GuiWDLExtensions.getMinecraftForModList(guiWDLExtensions),
         guiWDLExtensions.f_05230747,
         GuiWDLExtensions.getBottomLocation(guiWDLExtensions),
         23,
         GuiWDLExtensions.getBottomLocation(guiWDLExtensions),
         22
      );
      this.parentGui = guiWDLExtensions;
      this.entries = new ExtensionModEntryList(this);
      this.f_39197674 = true;
   }

   public C_14718929 m_35436980(int n) {
      return (C_14718929)this.entries.get(n);
   }
}
