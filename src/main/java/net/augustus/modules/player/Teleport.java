package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.listeners.BlockBoundingBoxListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.HitResult.Type;

public class Teleport extends Module implements UpdateListener, PacketListener, PacketDelayListener, BlockBoundingBoxListener, MoveInputListener {
   public StringValue mode = new StringValue(this, "Mode", "Vulcan", new String[]{"OldKarhu", "OldVulcan", "Vulcan", "VulcanNew", "Vanilla"});
   public BooleanValue autoDisable = new BooleanValue(this, "AutoDisable", true);
   private final TimeHelper oldVulcanTimer = new TimeHelper();
   private final TimeHelper vulcanAirWalkTimer = new TimeHelper();
   private double[] targetPos = new double[3];
   private boolean teleportPending;
   private boolean teleportCompleted = false;
   private boolean delayingPackets;
   private boolean vulcanPostJumpPhase = false;
   private int airFloorY = 0;
   private boolean vulcanNewActive = false;
   private int vulcanNewPacketCount = 0;
   private boolean vulcanNewTeleported = false;

   public Teleport() {
      super("Teleport", "Raumreise", new Color(141, 232, 5), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
      this.targetPos = new double[]{Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
      this.teleportPending = false;
      this.teleportCompleted = false;
      this.delayingPackets = false;
      this.vulcanNewActive = false;
      this.vulcanNewPacketCount = 0;
      this.vulcanNewTeleported = false;
      this.vulcanPostJumpPhase = false;
   }

   @Override
   public void onDisable() {
      this.targetPos = new double[3];
      this.teleportPending = false;
      this.delayingPackets = false;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(43);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(3);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onPreUpdate() {
      this.setSuffix(this.mode.getSelectedValue());
      if (mc.options.attackKey.isPressed()
         && mc.crosshairTarget != null
         && mc.crosshairTarget.type == Type.BLOCK
         && this.targetPos[0] == Double.POSITIVE_INFINITY) {
         BlockPos blockPos = mc.crosshairTarget.getPos();
         Block block = mc.world.getBlockState(blockPos).getBlock();
         this.targetPos = new double[]{
            mc.crosshairTarget.getPos().getX() + 0.5, mc.crosshairTarget.getPos().getY() + block.getMaxY(), mc.crosshairTarget.getPos().getZ() + 0.5
         };
         this.teleportPending = true;
         this.oldVulcanTimer.reset();
      }

      if (this.mode.getSelectedValue().equals("Vulcan") && mc.player.onGround && this.vulcanPostJumpPhase) {
         mc.player.setPosition(mc.player.x, mc.player.y + 2.0, mc.player.z);
         this.vulcanPostJumpPhase = false;
         this.vulcanAirWalkTimer.reset();
         this.airFloorY = (int)mc.player.y;
      }

      if (this.mode.getSelectedValue().equals("VulcanNew")
         && mc.player.onGround
         && this.vulcanNewTeleported
         && !this.vulcanPostJumpPhase
         && this.vulcanAirWalkTimer.reached(500L)) {
         this.vulcanPostJumpPhase = true;
         mc.player.jump();
         this.airFloorY = (int)mc.player.y + 1;
         this.vulcanNewPacketCount = 0;
      }

      if (this.teleportPending) {
         switch (this.mode.getSelectedValue()) {
            case "OldKarhu":
               if (!mc.player.onGround) {
                  mc.player.networkHandler.sendPacket(new Position(this.targetPos[0], this.targetPos[1] + 0.3, this.targetPos[2], true));
                  mc.player.networkHandler.sendPacket(new Position(this.targetPos[0], this.targetPos[1] + 0.3, this.targetPos[2], false));
                  this.teleportPending = false;
                  this.teleportCompleted = true;
                  this.targetPos = new double[]{Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
               }

               if (mc.player.onGround) {
                  mc.player.jump();
               }
               break;
            case "Vanilla":
               mc.player.setPosition(this.targetPos[0], this.targetPos[1] + 0.3, this.targetPos[2]);
               mc.player.networkHandler.sendPacket(new Position(this.targetPos[0], this.targetPos[1] + 0.3, this.targetPos[2], false));
               this.teleportPending = false;
               this.teleportCompleted = true;
               break;
            case "Vulcan":
               this.delayingPackets = true;
               mc.player.setPosition(this.targetPos[0], this.targetPos[1] + 1.0, this.targetPos[2]);
               this.teleportPending = false;
               this.vulcanPostJumpPhase = true;
               break;
            case "VulcanNew":
               if (mc.player.onGround) {
                  mc.player.jump();
                  this.teleportPending = false;
                  this.vulcanNewActive = true;
                  this.airFloorY = (int)mc.player.y + 1;
               }
         }
      }

      if (this.autoDisable.getValue() && this.teleportCompleted) {
         this.toggle();
      }

      if (!this.autoDisable.getValue() && this.teleportCompleted) {
         this.targetPos = new double[]{Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      switch (this.mode.getSelectedValue()) {
         case "OldVulcan":
            if (packet instanceof PlayerMoveS2CPacket && this.teleportPending) {
               PlayerMoveS2CPacket packet2 = (PlayerMoveS2CPacket)packet;
               if (packet2.getX() == this.targetPos[0] && packet2.getY() == this.targetPos[1] && packet2.getZ() == this.targetPos[2]) {
                  this.teleportPending = false;
                  this.teleportCompleted = true;
                  this.targetPos = new double[]{Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
               }
            }
            break;
         case "VulcanNew":
            if (this.vulcanNewActive && packet instanceof PlayerMoveS2CPacket) {
               event.cancel();
               if (this.vulcanNewPacketCount > 1 && !this.vulcanNewTeleported) {
                  mc.player.setPosition(this.targetPos[0], this.targetPos[1] + 0.3, this.targetPos[2]);
                  this.vulcanNewTeleported = true;
                  this.airFloorY = (int)mc.player.y;
                  this.vulcanNewPacketCount = 0;
                  this.vulcanAirWalkTimer.reset();
               }

               this.vulcanNewPacketCount++;
            }
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      Packet packet = event.getPacket();
      if (this.mode.getSelectedValue().equals("OldVulcan") && packet instanceof PlayerMoveC2SPacket && this.teleportPending) {
         PlayerMoveC2SPacket packet2 = (PlayerMoveC2SPacket)packet;
         packet2.setPositionX(this.targetPos[0]);
         packet2.setPositionY(this.targetPos[1]);
         packet2.setPositionZ(this.targetPos[2]);
         mc.player.setPosition(this.targetPos[0], this.targetPos[1], this.targetPos[2]);
         mc.player.onGround = true;
         if (this.oldVulcanTimer.reached(1000L)) {
            this.teleportPending = false;
            this.teleportCompleted = true;
            this.targetPos = new double[]{Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
         }
      }
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      if (this.mode.getSelectedValue().equals("Vulcan") && this.delayingPackets) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      switch (this.mode.getSelectedValue()) {
         case "Vulcan":
            if (!this.vulcanAirWalkTimer.reached(1500L) && event.getBlock() instanceof AirBlock && event.getBlockPos().getY() < this.airFloorY) {
               BlockPos blockPos = event.getBlockPos();
               Box box = new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1);
               event.setBoundingBox(box);
            }
            break;
         case "VulcanNew":
            if ((this.vulcanNewActive && !this.vulcanNewTeleported && this.vulcanNewPacketCount < 1 || this.vulcanPostJumpPhase)
               && event.getBlock() instanceof AirBlock
               && event.getBlockPos().getY() < this.airFloorY) {
               BlockPos blockPos2 = event.getBlockPos();
               Box box2 = new Box(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), blockPos2.getX() + 1, blockPos2.getY() + 1, blockPos2.getZ() + 1);
               event.setBoundingBox(box2);
            }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.mode.getSelectedValue().equals("Vulcan") && !this.vulcanAirWalkTimer.reached(1500L)) {
         event.setMoveForward(1.0F);
      } else if (this.delayingPackets && !this.vulcanPostJumpPhase) {
         this.delayingPackets = false;
         this.teleportCompleted = true;
         this.targetPos = new double[]{Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
      }

      if (this.mode.getSelectedValue().equals("VulcanNew") && this.vulcanNewActive) {
         if (!this.vulcanNewTeleported || this.vulcanPostJumpPhase) {
            event.setMoveForward(1.0F);
         }

         if (this.vulcanNewActive && !this.vulcanNewTeleported && this.vulcanNewPacketCount >= 1) {
            event.setMoveForward(0.0F);
            event.setMoveStrafe(0.0F);
         }

         if (this.vulcanNewPacketCount > 40 && this.vulcanNewTeleported && this.vulcanPostJumpPhase) {
            this.teleportCompleted = true;
            this.vulcanNewActive = false;
            this.vulcanNewTeleported = false;
            this.vulcanNewPacketCount = 0;
            this.vulcanPostJumpPhase = false;
            this.targetPos = new double[]{Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
         }
      }
   }
}
