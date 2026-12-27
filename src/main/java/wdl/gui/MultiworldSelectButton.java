package wdl.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_85125467;

public class MultiworldSelectButton extends C_85125467 {
   public final GuiWDLMultiworldSelect parentGui;

   public MultiworldSelectButton(GuiWDLMultiworldSelect guiWDLMultiworldSelect, int n, int n2, int n3, String str, String str2) {
      super(n, n2, n3, "");
      this.parentGui = guiWDLMultiworldSelect;
   }

   public MultiworldInfo getWorldInfo() {
      int n = GuiWDLMultiworldSelect.getIndex(this.parentGui) + this.f_92999450;
      if (n < 0) {
         return null;
      } else {
         return n >= GuiWDLMultiworldSelect.getLinkedWorldsFiltered(this.parentGui).size()
            ? null
            : (MultiworldInfo)GuiWDLMultiworldSelect.getLinkedWorldsFiltered(this.parentGui).get(n);
      }
   }

   public MultiworldSelectButton(GuiWDLMultiworldSelect guiWDLMultiworldSelect, int n, int n2, int n3, int n4, int n5) {
      super(n, n2, n3, n4, n5, "");
      this.parentGui = guiWDLMultiworldSelect;
   }

   public void m_43811351(Minecraft mc, int n, int n2) {
      MultiworldInfo worldInfo = this.getWorldInfo();
      if (worldInfo == null) {
         this.f_35112386 = "";
         this.f_89460239 = false;
      } else {
         this.f_35112386 = worldInfo.displayName;
         this.f_89460239 = true;
      }

      if (worldInfo != null && worldInfo == GuiWDLMultiworldSelect.getSelectedMultiWorld(this.parentGui)) {
         m_57734177(this.f_99054304 - 2, this.f_24716782 - 2, this.f_99054304 + this.f_64784750 + 2, this.f_24716782 + this.f_00173992 + 2, -16744704);
      }

      super.m_43811351(mc, n, n2);
   }
}
