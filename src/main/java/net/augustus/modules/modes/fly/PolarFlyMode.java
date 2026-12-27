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
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.LiquidSourceBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuConfirmS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket.BlockUpdate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public class PolarFlyMode extends FlyMode {
   private int waterBucketSlot = -1;
   private boolean blinkRequested = false;
   private boolean blinkActive = false;
   private boolean flyingActive = false;
   private final TimeHelper initDelayTimer = new TimeHelper();
   private final TimeHelper firstClickTimer = new TimeHelper();
   private final TimeHelper secondClickTimer = new TimeHelper();
   private final TimeHelper flyStartTimer = new TimeHelper();
   private boolean pendingFirstClick;
   private boolean pendingSecondClick;
   private boolean waitingStopBlink;
   private boolean waitingStartFly;
   private double startY;
   private boolean waitingStartBlink;
   private BlockPos originBlockPos = BlockPos.ORIGIN;
   private long enableTimestampMs;
   private boolean northWaterFlowed;
   private boolean northWaterCleared;
   private boolean southWaterFlowed;
   private boolean southWaterCleared;
   private boolean eastWaterFlowed;
   private boolean eastWaterCleared;
   private boolean westWaterFlowed;
   private boolean westWaterCleared;
   private boolean initializedOnGround = false;
   private final boolean debugLogging = false;

   public PolarFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      if (mc.player != null) {
         this.initializedOnGround = false;
         this.waterBucketSlot = -1;
         this.blinkRequested = false;
         this.flyingActive = false;
         this.pendingFirstClick = true;
         this.pendingSecondClick = true;
         this.waitingStopBlink = false;
         this.waitingStartFly = false;
         this.waitingStartBlink = false;
         this.enableTimestampMs = System.currentTimeMillis();
         Direction north = Direction.NORTH;
         this.northWaterFlowed = this.northWaterCleared = this.isAdjacentBlockSolid(this.originBlockPos, north);
         Direction south = Direction.SOUTH;
         this.southWaterFlowed = this.southWaterCleared = this.isAdjacentBlockSolid(this.originBlockPos, south);
         Direction east = Direction.EAST;
         this.eastWaterFlowed = this.eastWaterCleared = this.isAdjacentBlockSolid(this.originBlockPos, east);
         Direction west = Direction.WEST;
         this.westWaterFlowed = this.westWaterCleared = this.isAdjacentBlockSolid(this.originBlockPos, west);
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onEarlyTick() {
      if (!this.initializedOnGround && mc.player.onGround) {
         if (this.hasClearAirAroundPlayer()) {
            this.initializedOnGround = true;
            this.originBlockPos = new BlockPos(mc.player.x, mc.player.lastGroundY, mc.player.z);
            this.startY = mc.player.lastGroundY;
            this.initDelayTimer.reset();
         } else {
            this.fly.setToggled(false);
            String str = "§cInvalid starting pos for PolarFly. Please build two blocks up with air to all sites.";
            this.fly.sendChatMessage(str);
         }
      }

      if (this.waterBucketSlot >= 0) {
         Fly fly2 = this.fly;
         float f = 90.0F;
         ClientManagers.rotationController.requestPitch(f, -90, fly2);
      }
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onClick(EventClick event) {
      if (this.initDelayTimer.reached(500L) && this.waterBucketSlot >= 0 && this.initializedOnGround) {
         if (this.pendingFirstClick) {
            event.addRightClicks(1);
            this.pendingFirstClick = false;
            this.firstClickTimer.reset();
            this.waitingStartBlink = true;
            this.debugLog("Click 1 " + this.getElapsedMs());
         } else if (this.pendingSecondClick && this.hasWaterFlowedAllSides()) {
            event.addRightClicks(1);
            this.secondClickTimer.reset();
            this.pendingSecondClick = false;
            this.waitingStopBlink = true;
            this.debugLog("Click 2 " + this.getElapsedMs());
         }
      }

      if (this.waitingStartBlink && this.firstClickTimer.reached(25L)) {
         this.blinkRequested = true;
         this.waitingStartBlink = false;
         this.debugLog("Start blink " + this.getElapsedMs());
      }

      if (this.waitingStopBlink && this.secondClickTimer.reached(725L)) {
         this.blinkRequested = false;
         this.waitingStopBlink = false;
         this.debugLog("Stop blink " + this.getElapsedMs());
         this.flyStartTimer.reset();
         this.waitingStartFly = true;
      }

      if (this.waitingStartFly && this.flyStartTimer.reached(475L)) {
         this.blinkRequested = true;
         this.flyingActive = true;
         this.debugLog("Start fly " + this.getElapsedMs());
         this.waitingStartFly = false;
      }
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onSilentSlot() {
      if (this.waterBucketSlot == -1 && this.initializedOnGround) {
         ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.player.playerMenu);
         containerSlotQuery = containerSlotQuery.fromSlot(36);
         OptionalInt optionalInt = containerSlotQuery.filterItemExact(Items.WATER_BUCKET).findFirstSlotIndex();
         if (optionalInt.isPresent()) {
            this.waterBucketSlot = optionalInt.getAsInt() - 36;
         } else {
            String str = "§cYou need a water bucket in your hotbar. Fly disabled.";
            this.fly.sendChatMessage(str);
            this.waterBucketSlot = -2;
            this.fly.setToggled(false);
         }
      }

      if (this.waterBucketSlot != -1 && this.pendingSecondClick) {
         int waterBucketSlot2 = this.waterBucketSlot;
         SilentSlotManager.requestSlot(this.fly, -10, waterBucketSlot2, true);
      }
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      Packet packet = event.getPacket();
      if (this.blinkRequested) {
         this.blinkActive = true;
      }

      if (packet instanceof BlockUpdateS2CPacket) {
         BlockUpdateS2CPacket packet2 = (BlockUpdateS2CPacket)packet;
         BlockPos blockPosition = packet2.getPos();
         if (this.isNearOrigin(blockPosition)) {
            BlockState blockState = packet2.getBlockState();
            Block block = blockState.getBlock();
            if (block instanceof LiquidBlock) {
               float f = ((Integer)blockState.get(LiquidBlock.LEVEL)).intValue();
               this.debugLog("Value: " + f);
            }

            this.updateAdjacentWaterState(blockPosition, block);
            this.debugLog("Water flowing block " + blockPosition + " " + blockState.getBlock() + " " + this.getElapsedMs());
         }
      }

      if (packet instanceof InventoryMenuConfirmS2CPacket) {
         this.debugLog("Confirm transaction " + this.getElapsedMs());
      }

      if (packet instanceof BlocksUpdateS2CPacket) {
         BlockUpdate[] changedBlocks = ((BlocksUpdateS2CPacket)packet).getUpdates();
         boolean flag = false;

         for (BlockUpdate blockUpdateData : changedBlocks) {
            BlockPos pos = blockUpdateData.getBlockPos();
            if (this.isNearOrigin(pos)) {
               BlockState blockState2 = blockUpdateData.getBlockState();
               Block block2 = blockState2.getBlock();
               if (block2 instanceof LiquidBlock) {
                  float f2 = ((Integer)blockState2.get(LiquidBlock.LEVEL)).intValue();
                  this.debugLog("Value: " + f2);
               }

               this.updateAdjacentWaterState(pos, block2);
               this.debugLog("Water flowing multi block " + pos + " " + blockState2.getBlock() + " " + this.getElapsedMs());
               flag = true;
            }
         }

         if (flag) {
            this.debugLog("Multi block END");
         }
      }

      if (event.getPacket() instanceof PlayerMoveS2CPacket) {
         this.fly.setToggled(false);
      }

      if (!this.blinkRequested) {
         this.blinkActive = false;
      }

      if (this.blinkActive) {
         event.setDelayed(true);
      }

      if (this.blinkRequested && packet instanceof InventoryMenuConfirmS2CPacket) {
         this.blinkActive = true;
      }
   }

   @Override
   public void onMoveInput(EventMoveInput event) {
      if (this.flyingActive) {
         event.setMoveForward(1.0F);
      } else if (!this.pendingFirstClick && this.pendingSecondClick) {
         event.setMoveForward(0.0F);
         event.setMoveStrafe(0.0F);
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (this.flyingActive) {
         Block block = event.getBlock();
         if ((block instanceof AirBlock || block instanceof LiquidBlock) && event.getBlockPos().getY() < this.startY) {
            BlockPos blockPos = event.getBlockPos();
            event.setBoundingBox(new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1));
         }
      }
   }

   private void updateAdjacentWaterState(BlockPos pos, Block block) {
      if (this.originBlockPos.north().equals(pos) && block instanceof LiquidSourceBlock) {
         this.northWaterFlowed = true;
      }

      if (this.originBlockPos.south().equals(pos) && block instanceof LiquidSourceBlock) {
         this.southWaterFlowed = true;
      }

      if (this.originBlockPos.west().equals(pos) && block instanceof LiquidSourceBlock) {
         this.westWaterFlowed = true;
      }

      if (this.originBlockPos.east().equals(pos) && block instanceof LiquidSourceBlock) {
         this.eastWaterFlowed = true;
      }

      if (this.originBlockPos.north().equals(pos) && block instanceof AirBlock) {
         this.northWaterCleared = true;
      }

      if (this.originBlockPos.south().equals(pos) && block instanceof AirBlock) {
         this.southWaterCleared = true;
      }

      if (this.originBlockPos.west().equals(pos) && block instanceof AirBlock) {
         this.westWaterCleared = true;
      }

      if (this.originBlockPos.east().equals(pos) && block instanceof AirBlock) {
         this.eastWaterCleared = true;
      }
   }

   private boolean isNearOrigin(BlockPos pos) {
      if (this.flyingActive) {
         return false;
      }

      for (int i = -1; i <= 1; i++) {
         for (int j = -2; j <= 0; j++) {
            for (int k = -1; k <= 1; k++) {
               int n = this.originBlockPos.getX() + i;
               int n2 = this.originBlockPos.getY() + j;
               int n3 = this.originBlockPos.getZ() + k;
               if (n == pos.getX() && n2 == pos.getY() && n3 == pos.getZ()) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private long getElapsedMs() {
      return System.currentTimeMillis() - this.enableTimestampMs;
   }

   private boolean hasWaterFlowedAllSides() {
      return this.northWaterFlowed && this.southWaterFlowed && this.westWaterFlowed && this.eastWaterFlowed;
   }

   private boolean hasWaterClearedAllSides() {
      return this.northWaterCleared && this.southWaterCleared && this.westWaterCleared && this.eastWaterCleared;
   }

   private void debugLog(String str) {
      this.getClass();
   }

   private boolean isAdjacentBlockSolid(BlockPos pos, Direction facing) {
      return mc.world
            .getBlockState2(pos.getX() + facing.getOffsetX(), pos.getY() + facing.getOffsetY(), pos.getZ() + facing.getOffsetZ())
            .getBlock()
            .getMaterial()
         != Material.AIR;
   }

   private boolean hasClearAirAroundPlayer() {
      for (int i = -1; i <= 1; i++) {
         for (Direction facing : Direction.ALL) {
            if (facing.getAxis().isHorizontal()) {
               double d = mc.player.x + facing.getOffsetX();
               double d2 = mc.player.y + i;
               double d3 = mc.player.z + facing.getOffsetZ();
               if (mc.world.getBlockState(d, d2, d3).getBlock().getMaterial() != Material.AIR) {
                  return false;
               }
            }
         }
      }

      return true;
   }
}
