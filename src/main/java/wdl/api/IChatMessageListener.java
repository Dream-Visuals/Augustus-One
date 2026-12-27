package wdl.api;

import net.minecraft.client.world.ClientWorld;

public interface IChatMessageListener extends IWDLMod {
   void onChat(ClientWorld var1, String var2);
}
