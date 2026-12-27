package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.block.Block;
import net.minecraft.block.CobwebBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.SignBlock;
import net.minecraft.block.SugarCaneBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.TrapdoorBlock.Half;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class VClip extends Module implements TickListener, PacketListener {
   public final DoubleValue distance = new DoubleValue(this, "Distance", -6.0, -10.0, 10.0, 2).visibleWhen(() -> isManualDistanceVisible());
   public final BooleanValue smartDistance = new BooleanValue(this, "SmartDistance", true);
   public final DoubleValue maxSmartDistance;
   public final DoubleValue distanceToHeadBlock;
   public final BooleanValue intave;
   private boolean intaveClipping;
   private int intavePacketPhase;
   private int intaveClipTicks;
   private boolean receivedInitialSetback;

   public VClip() {
      super("VClip", "VKlammer", new Color(63, 255, 0, 255), Categorys.MOVEMENT);
      DoubleValue maxSmartDistanceSetting = new DoubleValue(this, "MaxSmartDistance", -9.9, -10.0, -1.0, 2);
      BooleanValue smartDistance2 = this.smartDistance;
      BooleanValue booleanValue = smartDistance2;
      this.maxSmartDistance = maxSmartDistanceSetting.visibleWhen(() -> booleanValue.getValue());
      DoubleValue distanceToHeadBlockSetting = new DoubleValue(this, "DistanceToHeadBlock", 0.1, 0.0, 1.0, 2);
      smartDistance2 = this.smartDistance;
      BooleanValue booleanValue2 = smartDistance2;
      this.distanceToHeadBlock = distanceToHeadBlockSetting.visibleWhen(() -> booleanValue2.getValue());
      this.intave = new BooleanValue(this, "Intave", false);
      this.intaveClipping = false;
      this.intavePacketPhase = 0;
      this.intaveClipTicks = 0;
      this.receivedInitialSetback = false;
   }

   @Override
   public void onEnable() {
      if (!this.intaveClipping) {
         if (this.intave.getValue()) {
            this.startIntaveClip();
         } else {
            this.performDirectVClip();
            this.toggle();
         }
      }
   }

   @Override
   public void onDisable() {
      this.intaveClipping = false;
      this.receivedInitialSetback = false;
      this.intavePacketPhase = 0;
      this.intaveClipTicks = 0;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(26);
   }

   private void performDirectVClip() {
      if (mc.world != null && mc.player != null) {
         if (!this.smartDistance.getValue()) {
            mc.player.setPosition(mc.player.x, mc.player.y + this.distance.getValue(), mc.player.z);
         } else {
            double d = 0.0;

            for (int i = 1; i < 10; i++) {
               BlockPos pos = new BlockPos(mc.player.x, mc.player.y - i, mc.player.z);
               if (BlockUtil.isSolidBlock(pos)) {
                  double d2 = mc.world.getBlockState(pos).getBlock().getMaxY() + pos.getY();
                  d = Math.abs(mc.player.y - d2);
                  break;
               }
            }

            double value = this.maxSmartDistance.getValue();

            for (int j = (int)(-1.0 - d); j >= Math.min(value, -1.0); j--) {
               BlockPos pos2 = new BlockPos(mc.player.x, mc.player.y + j, mc.player.z);
               if (!BlockUtil.hasCollisionBox(pos2) && !BlockUtil.hasCollisionBox(pos2.up())) {
                  double d3 = j + 0.2 - d % 1.0 - Math.max(this.distanceToHeadBlock.getValue(), 0.0);
                  if (!(d3 < Math.min(value, -1.0))) {
                     mc.player.setPosition(mc.player.x, mc.player.y + d3, mc.player.z);
                     return;
                  }
               }
            }

            this.sendChatMessage("No vclip possible");
         }
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.intaveClipping) {
         this.intaveClipTicks++;
         if (this.intaveClipTicks == 1) {
            this.sendChatMessage("Started clipping");
         }

         if (this.intaveClipTicks >= 130) {
            this.sendChatMessage("Stop clipping");
            this.toggle();
         } else {
            for (int i = 0; i < 9; i++) {
               this.intavePacketPhase++;
               if (this.intavePacketPhase == 1) {
                  LocalClientPlayerEntity thePlayer = mc.player;

                  for (int j = 0; j < 9; j++) {
                     mc.player.networkHandler.sendPacket(new Position(thePlayer.x, thePlayer.y + j + 15.0, thePlayer.z, true));
                  }
               } else if (this.intavePacketPhase == 2) {
                  mc.player.networkHandler.sendPacket(new Position(mc.player.x, mc.player.y + 15.0, mc.player.z, true));
               } else if (this.intavePacketPhase >= 3) {
                  this.intavePacketPhase = 0;
               }
            }
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.intaveClipping && event.getPacket() instanceof PlayerMoveS2CPacket) {
         if (((PlayerMoveS2CPacket)event.getPacket()).getY() > mc.player.y + 0.5) {
            this.sendChatMessage("Toggle at " + this.intaveClipTicks);
            this.toggle();
         }

         if (this.receivedInitialSetback) {
            event.cancel();
            return;
         }

         this.receivedInitialSetback = true;
      }
   }

   private void startIntaveClip() {
      if (!this.intaveClipping) {
         if (this.hasNearbyClipBlock()) {
            this.intaveClipping = true;
            this.intavePacketPhase = 0;
         } else {
            this.sendChatMessage("Invalid clip position");
            this.toggle();
         }
      }
   }

   private boolean hasNearbyClipBlock() {
      LocalClientPlayerEntity thePlayer = mc.player;

      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            for (int k = -1; k <= 1; k++) {
               int n = MathHelper.floor(thePlayer.x + i);
               int n2 = MathHelper.floor(thePlayer.y + j);
               int n3 = MathHelper.floor(thePlayer.z + k);
               BlockState blockState2 = mc.world.getBlockState2(n, n2, n3);
               Block block = blockState2.getBlock();
               if (block instanceof PaneBlock
                  || block instanceof FenceBlock
                  || block instanceof WallBlock
                  || block instanceof DoorBlock
                  || block instanceof LadderBlock
                  || block instanceof VineBlock
                  || block instanceof SugarCaneBlock
                  || block instanceof SignBlock
                  || block instanceof CobwebBlock
                  || block instanceof FireBlock
                  || this.isClosedBottomTrapdoor(blockState2)
                  || block.getMaterial() == Material.WATER) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private boolean isClosedBottomTrapdoor(BlockState state) {
      return state.getBlock() instanceof TrapdoorBlock && !((Boolean)state.get(TrapdoorBlock.OPEN)) && state.get(TrapdoorBlock.HALF) == Half.BOTTOM;
   }

   private static boolean isManualDistanceVisible() {
      return !ClientManagers.moduleManager.vClip.smartDistance.getValue();
   }
}
