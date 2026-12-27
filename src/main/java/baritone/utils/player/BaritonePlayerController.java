package baritone.utils.player;

import baritone.api.utils.IPlayerController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings.GameMode;

public final class BaritonePlayerController implements IPlayerController {
   private final Minecraft mc;

   @Override
   public GameMode getGameType() {
      return this.mc.interactionManager.getGameMode();
   }

   @Override
   public boolean onPlayerDamageBlock(BlockPos pos, Direction facing) {
      return this.mc.interactionManager.tickBlockMining(pos, facing);
   }

   @Override
   public ItemStack windowClick(int n, int n2, int n3, int n4, PlayerEntity player) {
      return this.mc.interactionManager.clickSlot(n, n2, n3, n4, player);
   }

   public BaritonePlayerController(Minecraft mc2) {
      this.mc = mc2;
   }

   @Override
   public boolean hasBrokenBlock() {
      return this.mc.interactionManager.target.getY() == -1;
   }

   @Override
   public boolean clickBlock(BlockPos pos, Direction facing) {
      return this.mc.interactionManager.startMiningBlock(pos, facing);
   }

   @Override
   public boolean processRightClickBlock(LocalClientPlayerEntity player, ClientWorld world, ItemStack stack, BlockPos pos, Direction facing, Vec3d vec) {
      return this.mc.interactionManager.useBlock(player, world, stack, pos, facing, vec);
   }

   @Override
   public void syncHeldItem() {
      this.mc.interactionManager.updateSelectedHotbarSlot();
   }

   @Override
   public boolean processRightClick(PlayerEntity player, World world, ItemStack stack) {
      return this.mc.interactionManager.useItem(player, world, stack);
   }

   @Override
   public void setHittingBlock(boolean flag) {
      this.mc.interactionManager.isMiningBlock = flag;
   }

   @Override
   public void resetBlockRemoving() {
      this.mc.interactionManager.stopMiningBlock();
   }
}
