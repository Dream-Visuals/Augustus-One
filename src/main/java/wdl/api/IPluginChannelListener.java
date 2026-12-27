package wdl.api;

import net.minecraft.unmapped.C_34399650;

public interface IPluginChannelListener extends IWDLMod {
   void onPluginChannelPacket(C_34399650 value, String str, byte[] bs);
}
