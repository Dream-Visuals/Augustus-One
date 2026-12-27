package wdl.gui;

import net.minecraft.unmapped.C_85740840;
import wdl.WDL;

public class GuiWDLOptionsSetupMultiworldSelectCallback implements WorldSelectionCallback {
   public final GuiWDLOptionsMultiworldCallback parentCallback;

   public GuiWDLOptionsSetupMultiworldSelectCallback(GuiWDLOptionsMultiworldCallback callback) {
      this.parentCallback = callback;
   }

   @Override
   public void onCancel() {
      GuiWDL.getMinecraftForSetupCancel(this.parentCallback.parentGui).m_52715402((C_85740840)null);
   }

   @Override
   public void onWorldSelected(String str) {
      WDL.worldName = str;
      WDL.isMultiworld = true;
      WDL.propsFound = true;
      WDL.worldProps = WDL.loadWorldProps(str);
      GuiWDL.getMinecraftForSetupSelected(this.parentCallback.parentGui).m_52715402(this.parentCallback.parentGui);
   }
}
