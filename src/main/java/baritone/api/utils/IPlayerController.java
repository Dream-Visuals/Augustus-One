package baritone.api.utils;

import baritone.api.BaritoneAPI;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings.GameMode;

public interface IPlayerController {
   boolean processRightClick(PlayerEntity var1, World var2, ItemStack var3);

   void syncHeldItem();

   boolean clickBlock(BlockPos var1, Direction var2);

   ItemStack windowClick(int var1, int var2, int var3, int var4, PlayerEntity var5);

   boolean hasBrokenBlock();

   GameMode getGameType();

   void setHittingBlock(boolean var1);

   default double getBlockReachDistance() {
      return this.getGameType().isCreative() ? 5.0 : ((Float)BaritoneAPI.getSettings().blockReachDistance.value).floatValue();
   }

   boolean processRightClickBlock(LocalClientPlayerEntity var1, ClientWorld var2, ItemStack var3, BlockPos var4, Direction var5, Vec3d var6);

   boolean onPlayerDamageBlock(BlockPos var1, Direction var2);

   void resetBlockRemoving();
}
