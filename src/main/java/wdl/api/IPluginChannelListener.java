package wdl.api;

import net.minecraft.client.world.ClientWorld;

public interface IPluginChannelListener extends IWDLMod {
   void onPluginChannelPacket(ClientWorld var1, String var2, byte[] var3);
}
