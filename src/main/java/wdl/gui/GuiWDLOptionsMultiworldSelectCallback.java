package wdl.gui;

import net.minecraft.client.gui.screen.Screen;
import wdl.WDL;

public class GuiWDLOptionsMultiworldSelectCallback implements WorldSelectionCallback {
   public final GuiWDL parentGui;

   @Override
   public void onCancel() {
      GuiWDL.getMinecraftForSelectCancel(this.parentGui).openScreen((Screen)null);
   }

   @Override
   public void onWorldSelected(String str) {
      WDL.worldName = str;
      WDL.isMultiworld = true;
      WDL.propsFound = true;
      WDL.worldProps = WDL.loadWorldProps(str);
      GuiWDL.getMinecraftForWorldSelected(this.parentGui).openScreen(this.parentGui);
   }

   public GuiWDLOptionsMultiworldSelectCallback(GuiWDL guiWDL) {
      this.parentGui = guiWDL;
   }
}
