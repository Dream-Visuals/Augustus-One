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
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_36877109;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_65131087;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89915781;
import net.minecraft.unmapped.C_92666871;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_36877109.C_29575995;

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
   private C_32594356 waterPlacePos = new C_32594356(0, 0, 0);

   public Polar2FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      if (mc.f_28396371 != null) {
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
      if (!this.initializedOnGround && mc.f_28396371.f_47825615) {
         this.startY = mc.f_28396371.f_31030949;
         this.initializedOnGround = true;
         this.initDelayTimer.reset();
         this.waterPlacePos = new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941);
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

      C_03562565 packet = event.getPacket();
      if (packet instanceof C_92666871) {
         C_92666871 packet2 = (C_92666871)packet;
         this.onBlockStateChange(packet2.m_55588133(), packet2.m_57300253());
      }

      if (packet instanceof C_36877109) {
         for (C_29575995 blockUpdateData : ((C_36877109)packet).m_20124707()) {
            this.onBlockStateChange(blockUpdateData.m_83138081(), blockUpdateData.m_22058575());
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

      if (this.jumpedAfterPickup && mc.f_28396371.f_47825615 && mc.f_28396371.onGroundTicks > 5) {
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
         ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
         containerSlotQuery = containerSlotQuery.fromSlot(36);
         OptionalInt optionalInt = containerSlotQuery.filterItemExact(C_97448347.f_13410684).findFirstSlotIndex();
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
         C_81592558 block = event.getBlock();
         if ((block instanceof C_63816781 || block instanceof C_13709197 || block instanceof C_89915781) && event.getBlockPos().m_62825721() < this.startY) {
            C_32594356 blockPos = event.getBlockPos();
            event.setBoundingBox(
               new C_82690114(
                  blockPos.m_32364273(),
                  blockPos.m_62825721(),
                  blockPos.m_23514936(),
                  blockPos.m_32364273() + 1,
                  blockPos.m_62825721() + 1,
                  blockPos.m_23514936() + 1
               )
            );
         }
      }
   }

   private void onBlockStateChange(C_32594356 pos, C_15815210 state) {
      C_81592558 block = state.m_41958956();
      if (pos.equals(this.waterPlacePos) && block instanceof C_65131087) {
         this.waterPlacedDetected = true;
      }

      if (this.waitingWaterPickup && pos.equals(this.waterPlacePos) && block instanceof C_63816781) {
         this.pickupConfirmTimer.reset();
         this.shouldJumpAfterPickup = true;
      }
   }
}
