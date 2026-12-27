package wdl.gui;

import net.minecraft.client.gui.screen.Screen;
import wdl.WDL;

public class GuiWDLOptionsSetupMultiworldSelectCallback implements WorldSelectionCallback {
   public final GuiWDLOptionsMultiworldCallback parentCallback;

   public GuiWDLOptionsSetupMultiworldSelectCallback(GuiWDLOptionsMultiworldCallback callback) {
      this.parentCallback = callback;
   }

   @Override
   public void onCancel() {
      GuiWDL.getMinecraftForSetupCancel(this.parentCallback.parentGui).openScreen((Screen)null);
   }

   @Override
   public void onWorldSelected(String str) {
      WDL.worldName = str;
      WDL.isMultiworld = true;
      WDL.propsFound = true;
      WDL.worldProps = WDL.loadWorldProps(str);
      GuiWDL.getMinecraftForSetupSelected(this.parentCallback.parentGui).openScreen(this.parentCallback.parentGui);
   }
}
