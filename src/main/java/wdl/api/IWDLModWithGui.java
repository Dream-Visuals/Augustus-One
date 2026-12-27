package wdl.api;

import net.minecraft.unmapped.C_85740840;

public interface IWDLModWithGui extends IWDLMod {
   void openGui(C_85740840 value);

   String getButtonName();
}
