package wdl.gui;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import wdl.WDL;

public class GuiWDLOptionsMultiworldCallback implements MultiworldCallback {
   public final GuiWDL parentGui;

   @Override
   public void onSelect(boolean flag) {
      WDL.isMultiworld = flag;
      if (WDL.isMultiworld) {
         GuiWDL.getMinecraftForMultiworldSelect(this.parentGui)
            .openScreen(
               new GuiWDLMultiworldSelect(I18n.translate("wdl.gui.multiworldSelect.title.changeOptions", new Object[0]), new GuiWDLOptionsSetupMultiworldSelectCallback(this))
            );
      } else {
         WDL.baseProps.setProperty("LinkedWorlds", "");
         WDL.saveProps();
         WDL.propsFound = true;
         GuiWDL.getMinecraftForReturnToOptions(this.parentGui).openScreen(this.parentGui);
      }
   }

   @Override
   public void onCancel() {
      GuiWDL.getMinecraftForMultiworldCancel(this.parentGui).openScreen((Screen)null);
   }

   public GuiWDLOptionsMultiworldCallback(GuiWDL guiWDL) {
      this.parentGui = guiWDL;
   }
}
