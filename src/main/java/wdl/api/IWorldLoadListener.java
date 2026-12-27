package wdl.api;

import net.minecraft.client.world.ClientWorld;

public interface IWorldLoadListener extends IWDLMod {
   void onWorldLoad(ClientWorld var1, boolean var2);
}
