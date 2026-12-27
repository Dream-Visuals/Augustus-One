package wdl;

import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85740840;
import wdl.gui.GuiWDLMultiworldSelect;
import wdl.gui.MultiworldCallback;

public final class StartDownloadMultiworldCallback implements MultiworldCallback {
   @Override
   public void onCancel() {
      MC.mc.m_52715402((C_85740840)null);
      WDL.cancelDownload();
   }

   @Override
   public void onSelect(boolean flag) {
      WDL.isMultiworld = flag;
      if (WDL.isMultiworld) {
         MC.mc
            .m_52715402(
               new GuiWDLMultiworldSelect(
                  C_38554624.m_54126296("wdl.gui.multiworldSelect.title.startDownload"), new StartDownloadSetupMultiworldSelectCallback(this)
               )
            );
      } else {
         WDL.baseProps.setProperty("LinkedWorlds", "");
         WDL.saveProps();
         WDL.propsFound = true;
         MC.mc.m_52715402((C_85740840)null);
         WDL.startDownload();
      }
   }
}
