package wdl.api;

import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.storage.AlphaWorldStorage;

public interface IPlayerInfoEditor extends IWDLMod {
   void editPlayerInfo(LocalClientPlayerEntity var1, AlphaWorldStorage var2, NbtCompound var3);
}
