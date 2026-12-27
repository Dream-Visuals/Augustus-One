package wdl;

import net.augustus.utils.interfaces.MC;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import wdl.gui.GuiWDLMultiworldSelect;
import wdl.gui.MultiworldCallback;

public final class StartDownloadMultiworldCallback implements MultiworldCallback {
   @Override
   public void onCancel() {
      MC.mc.openScreen((Screen)null);
      WDL.cancelDownload();
   }

   @Override
   public void onSelect(boolean flag) {
      WDL.isMultiworld = flag;
      if (WDL.isMultiworld) {
         MC.mc
            .openScreen(
               new GuiWDLMultiworldSelect(I18n.translate("wdl.gui.multiworldSelect.title.startDownload", new Object[0]), new StartDownloadSetupMultiworldSelectCallback(this))
            );
      } else {
         WDL.baseProps.setProperty("LinkedWorlds", "");
         WDL.saveProps();
         WDL.propsFound = true;
         MC.mc.openScreen((Screen)null);
         WDL.startDownload();
      }
   }
}
