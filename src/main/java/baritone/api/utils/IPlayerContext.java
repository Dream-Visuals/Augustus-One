package baritone.api.utils;

import baritone.api.cache.IWorldData;
import java.util.Optional;
import net.minecraft.block.SlabBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.HitResult.Type;

public interface IPlayerContext {
   default Vec3d playerHead() {
      return new Vec3d(this.player().x, this.player().y + this.player().getEyeHeight(), this.player().z);
   }

   static double eyeHeight(boolean flag) {
      return flag ? 1.54 : 1.62;
   }

   default Vec3d playerMotion() {
      return new Vec3d(this.player().velocityX, this.player().velocityY, this.player().velocityZ);
   }

   BetterBlockPos viewerPos();

   default Vec3d playerFeetAsVec() {
      return new Vec3d(this.player().x, this.player().y, this.player().z);
   }

   HitResult objectMouseOver();

   default Rotation playerRotations() {
      return new Rotation(this.player().yaw, this.player().pitch);
   }

   IWorldData worldData();

   World world();

   default Optional getSelectedBlock() {
      HitResult hit = this.objectMouseOver();
      return hit != null && hit.type == Type.BLOCK ? Optional.of(hit.getPos()) : Optional.empty();
   }

   LocalClientPlayerEntity player();

   Minecraft getMc();

   IPlayerController playerController();

   default boolean isLookingAt(BlockPos pos) {
      return this.getSelectedBlock().equals(Optional.of(pos));
   }

   default BetterBlockPos playerFeet() {
      BetterBlockPos betterBlockPos = new BetterBlockPos(this.player().x, this.player().y + 0.1251, this.player().z);

      try {
         if (this.world().getBlockState(betterBlockPos).getBlock() instanceof SlabBlock) {
            return betterBlockPos.up2();
         }
      } catch (NullPointerException var3) {
      }

      return betterBlockPos;
   }
}
