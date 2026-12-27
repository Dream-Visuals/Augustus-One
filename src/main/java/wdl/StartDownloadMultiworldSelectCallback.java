package wdl;

import net.augustus.utils.interfaces.MC;
import net.minecraft.client.gui.screen.Screen;
import wdl.gui.WorldSelectionCallback;

public final class StartDownloadMultiworldSelectCallback implements WorldSelectionCallback {
   @Override
   public void onWorldSelected(String str) {
      WDL.worldName = str;
      WDL.isMultiworld = true;
      WDL.propsFound = true;
      MC.mc.openScreen((Screen)null);
      WDL.startDownload();
   }

   @Override
   public void onCancel() {
      MC.mc.openScreen((Screen)null);
      WDL.cancelDownload();
   }
}
