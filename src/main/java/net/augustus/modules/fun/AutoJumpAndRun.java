package net.augustus.modules.fun;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;

public class AutoJumpAndRun extends Module implements TickListener, MoveInputListener {
   public final StringValue mode = new StringValue(this, "Mode", "Gomme", new String[]{"Gomme"});
   private final TimeHelper timeHelper = new TimeHelper();
   private BlockPos nextWoolBlock = null;
   private BlockPos currentStandingBlock = null;
   private boolean wasAirborne;

   public AutoJumpAndRun() {
      super("AutoJumpAndRun", "AutoSpringenUndLaufen", new Color(119, 148, 61), Categorys.FUN);
   }

   @Override
   public void onEnable() {
      this.timeHelper.reset();
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onEarlyTick() {
      if (mc.player.onGround) {
         BlockPos pos = new BlockPos(mc.player.x, mc.player.y - 0.5, mc.player.z);
         this.currentStandingBlock = mc.world.getBlockState(pos).getBlock().isOpaque() ? pos : this.currentStandingBlock;
         if (this.currentStandingBlock == null) {
            return;
         }

         if (this.wasAirborne) {
            this.timeHelper.reset();
         }

         this.nextWoolBlock = this.findNearbyWoolBlock(new BlockPos(mc.player.x, mc.player.y - 0.5, mc.player.z));
         if (this.nextWoolBlock != null) {
            float f;
            if (this.timeHelper.reached(1000L)) {
               double d = this.nextWoolBlock.getX() + 0.5;
               double d2 = this.nextWoolBlock.getY() + 0.5;
               double d3 = this.nextWoolBlock.getZ() + 0.5;
               Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
               float f2 = 180.0F;
               f = RotationUtil.getRotationsToPos(d, d2, d3, previousRotation, 180.0F, f2, false).yaw;
            } else {
               double d4 = this.currentStandingBlock.getX() + 0.5;
               double d5 = this.currentStandingBlock.getY() + 0.5;
               double d6 = this.currentStandingBlock.getZ() + 0.5;
               Rotation previousRotation2 = ClientManagers.rotationController.getPreviousRotation();
               float f4 = 180.0F;
               f = RotationUtil.getRotationsToPos(d4, d5, d6, previousRotation2, 180.0F, f4, false).yaw;
            }

            ClientManagers.rotationController.requestYaw(f, 10, this);
         } else {
            ClientManagers.rotationController.requestYaw(ClientManagers.rotationController.getPreviousRotation().yaw, 10, this);
         }

         this.wasAirborne = false;
      } else {
         this.wasAirborne = true;
         ClientManagers.rotationController.requestYaw(ClientManagers.rotationController.getPreviousRotation().yaw, 10, this);
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (mc.isNotInGui() && mc.player != null && this.nextWoolBlock != null && this.currentStandingBlock != null) {
         if (this.timeHelper.reached(2000L)) {
            Block block = mc.world.getBlockState(new BlockPos(mc.player.x, mc.player.y - 1.0, mc.player.z)).getBlock();
            double d = 1.29;
            double d2 = 0.29;
            double posX = mc.player.x;
            double posZ = mc.player.z;
            posX += (mc.player.x - mc.player.lastX) * 0.0;
            posZ += (mc.player.z - mc.player.lastZ) * 0.0;
            double d3 = this.currentStandingBlock.getX() + d;
            double d4 = this.currentStandingBlock.getX() - d2;
            double d5 = this.currentStandingBlock.getZ() + d;
            double d6 = this.currentStandingBlock.getZ() - d2;
            if (mc.player.distanceTo(this.nextWoolBlock.getX(), this.nextWoolBlock.getY(), this.nextWoolBlock.getZ()) > 2.6) {
               if (posX > d3 || posX < d4 || posZ > d5 || posZ < d6) {
                  event.setJump(true);
               }
            } else if (!block.isOpaque()) {
               event.setJump(true);
            }

            event.setMoveForward(1.0F);

            for (int i = 1; i < 4; i++) {
               BlockPos pos = new BlockPos(mc.player.x, mc.player.y - i, mc.player.z);
               if (BlockUtil.isSolidBlock(pos) && pos.equalsPos(this.nextWoolBlock)) {
                  event.setMoveForward(-1.0F);
                  if (mc.player.onGround) {
                     event.setSneak(true);
                  }
               }
            }
         } else if (!this.timeHelper.reached(1000L)) {
            event.setMoveForward(1.0F);
            event.setSneak(true);
         }
      }
   }

   private BlockPos findNearbyWoolBlock(BlockPos pos) {
      for (int i = -6; i <= 6; i++) {
         for (int j = 0; j <= 1; j++) {
            for (int k = -6; k <= 6; k++) {
               int n = pos.getX() + i;
               int n2 = pos.getY() + j;
               int n3 = pos.getZ() + k;
               if (BlockUtil.isSolidBlock(n, n2, n3)) {
                  Block block = mc.world.getBlockState2(n, n2, n3).getBlock();
                  Block block2 = mc.world.getBlockState2(n, n2 + 1, n3).getBlock();
                  if (block.equals(Blocks.WOOL) && !block2.isOpaque()) {
                     return pos.add(i, j, k);
                  }
               }
            }
         }
      }

      return null;
   }
}
