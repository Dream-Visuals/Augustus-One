package wdl.gui;

import net.minecraft.unmapped.C_85740840;
import wdl.WDL;

public class GuiWDLOptionsMultiworldSelectCallback implements WorldSelectionCallback {
   public final GuiWDL parentGui;

   @Override
   public void onCancel() {
      GuiWDL.getMinecraftForSelectCancel(this.parentGui).m_52715402((C_85740840)null);
   }

   @Override
   public void onWorldSelected(String str) {
      WDL.worldName = str;
      WDL.isMultiworld = true;
      WDL.propsFound = true;
      WDL.worldProps = WDL.loadWorldProps(str);
      GuiWDL.getMinecraftForWorldSelected(this.parentGui).m_52715402(this.parentGui);
   }

   public GuiWDLOptionsMultiworldSelectCallback(GuiWDL guiWDL) {
      this.parentGui = guiWDL;
   }
}
