package wdl.api;

import net.minecraft.client.gui.screen.Screen;

public interface IWDLModWithGui extends IWDLMod {
   void openGui(Screen var1);

   String getButtonName();
}
