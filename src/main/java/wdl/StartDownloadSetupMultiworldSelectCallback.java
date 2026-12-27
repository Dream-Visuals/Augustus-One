package wdl;

import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_85740840;
import wdl.gui.WorldSelectionCallback;

public class StartDownloadSetupMultiworldSelectCallback implements WorldSelectionCallback {
   public final StartDownloadMultiworldCallback parentCallback;

   @Override
   public void onWorldSelected(String str) {
      WDL.worldName = str;
      WDL.isMultiworld = true;
      WDL.propsFound = true;
      MC.mc.m_52715402((C_85740840)null);
      WDL.startDownload();
   }

   @Override
   public void onCancel() {
      MC.mc.m_52715402((C_85740840)null);
      WDL.cancelDownload();
   }

   public StartDownloadSetupMultiworldSelectCallback(StartDownloadMultiworldCallback callback) {
      this.parentCallback = callback;
   }
}
