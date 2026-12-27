package net.augustus.modules.modes.fly;

import java.util.OptionalInt;
import net.augustus.ClientManagers;
import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventClick;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacketDelay;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.player.ContainerSlotQuery;
import net.augustus.utils.player.SilentSlotManager;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.CobwebBlock;
import net.minecraft.block.FlowingLiquidBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket.BlockUpdate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class Polar2FlyMode extends FlyMode {
   private int waterBucketSlot = -1;
   private volatile boolean waitingWaterPickup = false;
   private volatile boolean shouldJumpAfterPickup = false;
   private boolean initializedOnGround = false;
   private boolean pendingFirstClick = false;
   private boolean pendingSecondClick = false;
   private boolean jumpedAfterPickup = false;
   private boolean delayIncomingPackets = false;
   private boolean landedWaitingGlide = false;
   private boolean flyingActive = false;
   private double startY;
   private volatile boolean waterPlacedDetected = false;
   private final TimeHelper initDelayTimer = new TimeHelper();
   private final TimeHelper secondClickTimer = new TimeHelper();
   private final TimeHelper pickupConfirmTimer = new TimeHelper();
   private final TimeHelper postLandTimer = new TimeHelper();
   private BlockPos waterPlacePos = new BlockPos(0, 0, 0);

   public Polar2FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      if (mc.player != null) {
         this.pendingSecondClick = false;
         this.shouldJumpAfterPickup = false;
         this.pendingFirstClick = true;
         this.jumpedAfterPickup = false;
         this.initializedOnGround = false;
         this.flyingActive = false;
         this.waterBucketSlot = -1;
         this.delayIncomingPackets = false;
         this.landedWaitingGlide = false;
         this.waterPlacedDetected = true;
         this.waitingWaterPickup = false;
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onEarlyTick() {
      if (!this.initializedOnGround && mc.player.onGround) {
         this.startY = mc.player.y;
         this.initializedOnGround = true;
         this.initDelayTimer.reset();
         this.waterPlacePos = new BlockPos(mc.player.x, mc.player.y, mc.player.z);
      }

      if (this.waterBucketSlot >= 0) {
         Fly fly2 = this.fly;
         float f = 90.0F;
         ClientManagers.rotationController.requestPitch(f, -90, fly2);
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      if (this.delayIncomingPackets) {
         event.setDelayed(true);
      }

      Packet packet = event.getPacket();
      if (packet instanceof BlockUpdateS2CPacket) {
         BlockUpdateS2CPacket packet2 = (BlockUpdateS2CPacket)packet;
         this.onBlockStateChange(packet2.getPos(), packet2.getBlockState());
      }

      if (packet instanceof BlocksUpdateS2CPacket) {
         for (BlockUpdate blockUpdateData : ((BlocksUpdateS2CPacket)packet).getUpdates()) {
            this.onBlockStateChange(blockUpdateData.getBlockPos(), blockUpdateData.getBlockState());
         }
      }
   }

   @Override
   public void onMoveInput(EventMoveInput event) {
      if (this.flyingActive) {
         if (this.postLandTimer.reached(325L)) {
            event.setMoveForward(1.0F);
            if (this.postLandTimer.reached(425L)) {
               event.setJump(true);
            } else {
               event.setJump(false);
            }
         } else {
            event.setMoveForward(0.0F);
            event.setJump(false);
         }
      } else {
         event.setMoveForward(0.0F);
         event.setJump(false);
      }

      if (this.shouldJumpAfterPickup) {
         this.shouldJumpAfterPickup = false;
         event.setJump(true);
         this.jumpedAfterPickup = true;
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (this.initDelayTimer.reached(525L) && this.initializedOnGround && this.waterBucketSlot >= 0) {
         if (this.pendingFirstClick) {
            this.pendingFirstClick = false;
            event.addRightClicks(1);
            this.secondClickTimer.reset();
            this.pendingSecondClick = true;
         } else if (this.pendingSecondClick && this.secondClickTimer.reached(575L)) {
            this.pendingSecondClick = false;
            event.addRightClicks(1);
            this.waitingWaterPickup = true;
         }
      }

      if (this.pendingSecondClick && this.waterPlacedDetected && !this.delayIncomingPackets) {
         this.delayIncomingPackets = true;
      }

      if (this.jumpedAfterPickup && mc.player.onGround && mc.player.onGroundTicks > 5) {
         this.jumpedAfterPickup = false;
         this.delayIncomingPackets = false;
         this.landedWaitingGlide = true;
         this.postLandTimer.reset();
      }

      if (this.landedWaitingGlide && this.postLandTimer.reached(325L)) {
         this.delayIncomingPackets = true;
         if (this.postLandTimer.reached(375L)) {
            this.flyingActive = true;
         }
      }
   }

   @Override
   public void onSilentSlot() {
      if (this.waterBucketSlot == -1 && this.initializedOnGround) {
         ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.player.playerMenu);
         containerSlotQuery = containerSlotQuery.fromSlot(36);
         OptionalInt optionalInt = containerSlotQuery.filterItemExact(Items.WATER_BUCKET).findFirstSlotIndex();
         if (optionalInt.isPresent()) {
            this.waterBucketSlot = optionalInt.getAsInt() - 36;
            this.initDelayTimer.reset();
         } else {
            String str = "§cYou need a water bucket in your hotbar. Fly disabled.";
            this.fly.sendChatMessage(str);
            this.waterBucketSlot = -2;
            this.fly.setToggled(false);
         }
      }

      if (this.waterBucketSlot >= 0 && !this.flyingActive) {
         int waterBucketSlot2 = this.waterBucketSlot;
         SilentSlotManager.requestSlot(this.fly, -10, waterBucketSlot2, true);
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (this.flyingActive) {
         Block block = event.getBlock();
         if ((block instanceof AirBlock || block instanceof LiquidBlock || block instanceof CobwebBlock) && event.getBlockPos().getY() < this.startY) {
            BlockPos blockPos = event.getBlockPos();
            event.setBoundingBox(new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1));
         }
      }
   }

   private void onBlockStateChange(BlockPos pos, BlockState state) {
      Block block = state.getBlock();
      if (pos.equals(this.waterPlacePos) && block instanceof FlowingLiquidBlock) {
         this.waterPlacedDetected = true;
      }

      if (this.waitingWaterPickup && pos.equals(this.waterPlacePos) && block instanceof AirBlock) {
         this.pickupConfirmTimer.reset();
         this.shouldJumpAfterPickup = true;
      }
   }
}
