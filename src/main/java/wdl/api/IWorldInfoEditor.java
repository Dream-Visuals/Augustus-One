package wdl.api;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.AlphaWorldStorage;

public interface IWorldInfoEditor extends IWDLMod {
   void editWorldInfo(ClientWorld var1, WorldData var2, AlphaWorldStorage var3, NbtCompound var4);
}
