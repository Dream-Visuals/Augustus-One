package wdl.gui;

import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85740840;
import wdl.WDL;

public class GuiWDLOptionsMultiworldCallback implements MultiworldCallback {
   public final GuiWDL parentGui;

   @Override
   public void onSelect(boolean flag) {
      WDL.isMultiworld = flag;
      if (WDL.isMultiworld) {
         GuiWDL.getMinecraftForMultiworldSelect(this.parentGui)
            .m_52715402(
               new GuiWDLMultiworldSelect(
                  C_38554624.m_54126296("wdl.gui.multiworldSelect.title.changeOptions"), new GuiWDLOptionsSetupMultiworldSelectCallback(this)
               )
            );
      } else {
         WDL.baseProps.setProperty("LinkedWorlds", "");
         WDL.saveProps();
         WDL.propsFound = true;
         GuiWDL.getMinecraftForReturnToOptions(this.parentGui).m_52715402(this.parentGui);
      }
   }

   @Override
   public void onCancel() {
      GuiWDL.getMinecraftForMultiworldCancel(this.parentGui).m_52715402((C_85740840)null);
   }

   public GuiWDLOptionsMultiworldCallback(GuiWDL guiWDL) {
      this.parentGui = guiWDL;
   }
}
