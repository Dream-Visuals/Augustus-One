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
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_20099658.C_80598010;
import net.minecraft.unmapped.C_24654288.C_25850426;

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
      if (mc.f_58088711.f_16700522.m_70603120()
         && mc.f_81460813 != null
         && mc.f_81460813.f_92820457 == C_25850426.f_13890456
         && this.targetPos[0] == Double.POSITIVE_INFINITY) {
         C_32594356 blockPos = mc.f_81460813.m_76126067();
         C_81592558 block = mc.f_26407825.m_77852500(blockPos).m_41958956();
         this.targetPos = new double[]{
            mc.f_81460813.m_76126067().m_32364273() + 0.5,
            mc.f_81460813.m_76126067().m_62825721() + block.m_34246495(),
            mc.f_81460813.m_76126067().m_23514936() + 0.5
         };
         this.teleportPending = true;
         this.oldVulcanTimer.reset();
      }

      if (this.mode.getSelectedValue().equals("Vulcan") && mc.f_28396371.f_47825615 && this.vulcanPostJumpPhase) {
         mc.f_28396371.m_70517412(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + 2.0, mc.f_28396371.f_97691941);
         this.vulcanPostJumpPhase = false;
         this.vulcanAirWalkTimer.reset();
         this.airFloorY = (int)mc.f_28396371.f_31030949;
      }

      if (this.mode.getSelectedValue().equals("VulcanNew")
         && mc.f_28396371.f_47825615
         && this.vulcanNewTeleported
         && !this.vulcanPostJumpPhase
         && this.vulcanAirWalkTimer.reached(500L)) {
         this.vulcanPostJumpPhase = true;
         mc.f_28396371.m_47773948();
         this.airFloorY = (int)mc.f_28396371.f_31030949 + 1;
         this.vulcanNewPacketCount = 0;
      }

      if (this.teleportPending) {
         String str = this.mode.getSelectedValue();
         switch (str) {
            case "OldKarhu":
               if (!mc.f_28396371.f_47825615) {
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(this.targetPos[0], this.targetPos[1] + 0.3, this.targetPos[2], true));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(this.targetPos[0], this.targetPos[1] + 0.3, this.targetPos[2], false));
                  this.teleportPending = false;
                  this.teleportCompleted = true;
                  this.targetPos = new double[]{Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
               }

               if (mc.f_28396371.f_47825615) {
                  mc.f_28396371.m_47773948();
               }
               break;
            case "Vanilla":
               mc.f_28396371.m_70517412(this.targetPos[0], this.targetPos[1] + 0.3, this.targetPos[2]);
               mc.f_28396371.f_92520382.m_43500316(new C_80598010(this.targetPos[0], this.targetPos[1] + 0.3, this.targetPos[2], false));
               this.teleportPending = false;
               this.teleportCompleted = true;
               break;
            case "Vulcan":
               this.delayingPackets = true;
               mc.f_28396371.m_70517412(this.targetPos[0], this.targetPos[1] + 1.0, this.targetPos[2]);
               this.teleportPending = false;
               this.vulcanPostJumpPhase = true;
               break;
            case "VulcanNew":
               if (mc.f_28396371.f_47825615) {
                  mc.f_28396371.m_47773948();
                  this.teleportPending = false;
                  this.vulcanNewActive = true;
                  this.airFloorY = (int)mc.f_28396371.f_31030949 + 1;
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
      C_03562565 packet = event.getPacket();
      String str = this.mode.getSelectedValue();
      switch (str) {
         case "OldVulcan":
            if (packet instanceof C_24866764 && this.teleportPending) {
               C_24866764 packet2 = (C_24866764)packet;
               if (packet2.m_08637855() == this.targetPos[0] && packet2.m_74552989() == this.targetPos[1] && packet2.m_29318203() == this.targetPos[2]) {
                  this.teleportPending = false;
                  this.teleportCompleted = true;
                  this.targetPos = new double[]{Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
               }
            }
            break;
         case "VulcanNew":
            if (this.vulcanNewActive && packet instanceof C_24866764) {
               event.cancel();
               if (this.vulcanNewPacketCount > 1 && !this.vulcanNewTeleported) {
                  mc.f_28396371.m_70517412(this.targetPos[0], this.targetPos[1] + 0.3, this.targetPos[2]);
                  this.vulcanNewTeleported = true;
                  this.airFloorY = (int)mc.f_28396371.f_31030949;
                  this.vulcanNewPacketCount = 0;
                  this.vulcanAirWalkTimer.reset();
               }

               this.vulcanNewPacketCount++;
            }
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (this.mode.getSelectedValue().equals("OldVulcan") && packet instanceof C_20099658 && this.teleportPending) {
         C_20099658 packet2 = (C_20099658)packet;
         packet2.setPositionX(this.targetPos[0]);
         packet2.setPositionY(this.targetPos[1]);
         packet2.setPositionZ(this.targetPos[2]);
         mc.f_28396371.m_70517412(this.targetPos[0], this.targetPos[1], this.targetPos[2]);
         mc.f_28396371.f_47825615 = true;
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
      String str = this.mode.getSelectedValue();
      switch (str) {
         case "Vulcan":
            if (!this.vulcanAirWalkTimer.reached(1500L) && event.getBlock() instanceof C_63816781 && event.getBlockPos().m_62825721() < this.airFloorY) {
               C_32594356 blockPos = event.getBlockPos();
               C_82690114 box = new C_82690114(
                  blockPos.m_32364273(),
                  blockPos.m_62825721(),
                  blockPos.m_23514936(),
                  blockPos.m_32364273() + 1,
                  blockPos.m_62825721() + 1,
                  blockPos.m_23514936() + 1
               );
               event.setBoundingBox(box);
            }
            break;
         case "VulcanNew":
            if ((this.vulcanNewActive && !this.vulcanNewTeleported && this.vulcanNewPacketCount < 1 || this.vulcanPostJumpPhase)
               && event.getBlock() instanceof C_63816781
               && event.getBlockPos().m_62825721() < this.airFloorY) {
               C_32594356 blockPos2 = event.getBlockPos();
               C_82690114 box2 = new C_82690114(
                  blockPos2.m_32364273(),
                  blockPos2.m_62825721(),
                  blockPos2.m_23514936(),
                  blockPos2.m_32364273() + 1,
                  blockPos2.m_62825721() + 1,
                  blockPos2.m_23514936() + 1
               );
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
