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
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket.BlockUpdate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class Polar3FlyMode extends FlyMode {
   private int waterBucketSlot = -1;
   private volatile boolean waterPickupFlag = false;
   private boolean pendingJumpPhase = false;
   private boolean initializedOnGround = false;
   private boolean clickingWater = false;
   private volatile boolean pickupTriggered = false;
   private boolean waitingLand = false;
   private boolean delayIncomingPackets = false;
   private boolean postJumpStage = false;
   private boolean flyingActive = false;
   private double startY;
   private volatile boolean pendingBlinkStart = false;
   private final TimeHelper initDelayTimer = new TimeHelper();
   private final TimeHelper clickPhaseTimer = new TimeHelper();
   private final TimeHelper pickupTimer = new TimeHelper();
   private final TimeHelper blinkDelayTimer = new TimeHelper();
   private BlockPos waterPlacePos = new BlockPos(0, 0, 0);
   private int jumpCycleCount = 0;
   private int bucketUseCount = 0;

   public Polar3FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      if (mc.player != null) {
         this.pickupTriggered = false;
         this.pendingJumpPhase = true;
         this.clickingWater = false;
         this.waitingLand = false;
         this.initializedOnGround = false;
         this.flyingActive = false;
         this.waterBucketSlot = -1;
         this.delayIncomingPackets = false;
         this.postJumpStage = false;
         this.pendingBlinkStart = false;
         this.waterPickupFlag = false;
         this.jumpCycleCount = 0;
         this.bucketUseCount = 0;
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

      if (this.waterBucketSlot >= 0 && !this.flyingActive) {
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
         BlockState blockState = packet2.getBlockState();
         this.onBlockStateChange(packet2.getPos(), blockState);
      }

      if (packet instanceof BlocksUpdateS2CPacket) {
         for (BlockUpdate blockUpdateData : ((BlocksUpdateS2CPacket)packet).getUpdates()) {
            BlockState blockState2 = blockUpdateData.getBlockState();
            this.onBlockStateChange(blockUpdateData.getBlockPos(), blockState2);
         }
      }
   }

   @Override
   public void onMoveInput(EventMoveInput event) {
      if (this.flyingActive) {
         event.setMoveForward(1.0F);
         event.setJump(true);
      } else {
         event.setMoveForward(0.0F);
         event.setMoveStrafe(0.0F);
         event.setJump(false);
      }

      if (this.pendingJumpPhase && this.initDelayTimer.reached(500L) && this.waterBucketSlot >= 0 && this.jumpCycleCount < 4) {
         event.setJump(true);
         this.clickingWater = true;
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.player.airTicks == 8) {
         this.jumpCycleCount++;
      }

      if (this.clickingWater && (this.jumpCycleCount < 4 || this.bucketUseCount % 2 != 0)) {
         event.addRightClicks(1);
         event.setRightMouseDown(true);
         this.bucketUseCount++;
         if (mc.player.ticks % 4 == 0 && this.jumpCycleCount < 4) {
            event.addRightClicks(1);
            this.bucketUseCount++;
         }
      }

      if (this.jumpCycleCount >= 4 && mc.player.onGround && !this.flyingActive) {
         this.flyingActive = true;
         this.blinkDelayTimer.reset();
         this.pendingBlinkStart = true;
      }

      if (this.blinkDelayTimer.reached(500L) && this.pendingBlinkStart) {
         this.delayIncomingPackets = true;
         this.pendingBlinkStart = false;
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
   }
}
