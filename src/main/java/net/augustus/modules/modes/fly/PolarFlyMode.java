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
import net.minecraft.unmapped.C_05042406;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_31847740;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_36877109;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_92666871;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_36877109.C_29575995;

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
   private C_32594356 originBlockPos = C_32594356.f_39884733;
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
      if (mc.f_28396371 != null) {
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
         C_28786548 north = C_28786548.f_85894169;
         this.northWaterFlowed = this.northWaterCleared = this.isAdjacentBlockSolid(this.originBlockPos, north);
         C_28786548 south = C_28786548.f_69435489;
         this.southWaterFlowed = this.southWaterCleared = this.isAdjacentBlockSolid(this.originBlockPos, south);
         C_28786548 east = C_28786548.f_13837784;
         this.eastWaterFlowed = this.eastWaterCleared = this.isAdjacentBlockSolid(this.originBlockPos, east);
         C_28786548 west = C_28786548.f_22873477;
         this.westWaterFlowed = this.westWaterCleared = this.isAdjacentBlockSolid(this.originBlockPos, west);
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onEarlyTick() {
      if (!this.initializedOnGround && mc.f_28396371.f_47825615) {
         if (this.hasClearAirAroundPlayer()) {
            this.initializedOnGround = true;
            this.originBlockPos = new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.lastGroundY, mc.f_28396371.f_97691941);
            this.startY = mc.f_28396371.lastGroundY;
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
         ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
         containerSlotQuery = containerSlotQuery.fromSlot(36);
         OptionalInt optionalInt = containerSlotQuery.filterItemExact(C_97448347.f_13410684).findFirstSlotIndex();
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
      C_03562565 packet = event.getPacket();
      if (this.blinkRequested) {
         this.blinkActive = true;
      }

      if (packet instanceof C_92666871) {
         C_92666871 packet2 = (C_92666871)packet;
         C_32594356 blockPosition = packet2.m_55588133();
         if (this.isNearOrigin(blockPosition)) {
            C_15815210 blockState = packet2.m_57300253();
            C_81592558 block = blockState.m_41958956();
            if (block instanceof C_13709197) {
               float f = ((Integer)blockState.m_55588988(C_13709197.f_64120905)).intValue();
               this.debugLog("Value: " + f);
            }

            this.updateAdjacentWaterState(blockPosition, block);
            this.debugLog("Water flowing block " + blockPosition + " " + blockState.m_41958956() + " " + this.getElapsedMs());
         }
      }

      if (packet instanceof C_31847740) {
         this.debugLog("Confirm transaction " + this.getElapsedMs());
      }

      if (packet instanceof C_36877109) {
         C_29575995[] changedBlocks = ((C_36877109)packet).m_20124707();
         boolean flag = false;

         for (C_29575995 blockUpdateData : changedBlocks) {
            C_32594356 pos = blockUpdateData.m_83138081();
            if (this.isNearOrigin(pos)) {
               C_15815210 blockState2 = blockUpdateData.m_22058575();
               C_81592558 block2 = blockState2.m_41958956();
               if (block2 instanceof C_13709197) {
                  float f2 = ((Integer)blockState2.m_55588988(C_13709197.f_64120905)).intValue();
                  this.debugLog("Value: " + f2);
               }

               this.updateAdjacentWaterState(pos, block2);
               this.debugLog("Water flowing multi block " + pos + " " + blockState2.m_41958956() + " " + this.getElapsedMs());
               flag = true;
            }
         }

         if (flag) {
            this.debugLog("Multi block END");
         }
      }

      if (event.getPacket() instanceof C_24866764) {
         this.fly.setToggled(false);
      }

      if (!this.blinkRequested) {
         this.blinkActive = false;
      }

      if (this.blinkActive) {
         event.setDelayed(true);
      }

      if (this.blinkRequested && packet instanceof C_31847740) {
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
         C_81592558 block = event.getBlock();
         if ((block instanceof C_63816781 || block instanceof C_13709197) && event.getBlockPos().m_62825721() < this.startY) {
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

   private void updateAdjacentWaterState(C_32594356 pos, C_81592558 block) {
      if (this.originBlockPos.m_10876766().equals(pos) && block instanceof C_05042406) {
         this.northWaterFlowed = true;
      }

      if (this.originBlockPos.m_76976825().equals(pos) && block instanceof C_05042406) {
         this.southWaterFlowed = true;
      }

      if (this.originBlockPos.m_27527718().equals(pos) && block instanceof C_05042406) {
         this.westWaterFlowed = true;
      }

      if (this.originBlockPos.m_15177183().equals(pos) && block instanceof C_05042406) {
         this.eastWaterFlowed = true;
      }

      if (this.originBlockPos.m_10876766().equals(pos) && block instanceof C_63816781) {
         this.northWaterCleared = true;
      }

      if (this.originBlockPos.m_76976825().equals(pos) && block instanceof C_63816781) {
         this.southWaterCleared = true;
      }

      if (this.originBlockPos.m_27527718().equals(pos) && block instanceof C_63816781) {
         this.westWaterCleared = true;
      }

      if (this.originBlockPos.m_15177183().equals(pos) && block instanceof C_63816781) {
         this.eastWaterCleared = true;
      }
   }

   private boolean isNearOrigin(C_32594356 pos) {
      if (this.flyingActive) {
         return false;
      } else {
         for (int i = -1; i <= 1; i++) {
            for (int j = -2; j <= 0; j++) {
               for (int k = -1; k <= 1; k++) {
                  int n = this.originBlockPos.m_32364273() + i;
                  int n2 = this.originBlockPos.m_62825721() + j;
                  int n3 = this.originBlockPos.m_23514936() + k;
                  if (n == pos.m_32364273() && n2 == pos.m_62825721() && n3 == pos.m_23514936()) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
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

   private boolean isAdjacentBlockSolid(C_32594356 pos, C_28786548 facing) {
      return mc.f_26407825
            .getBlockState2(pos.m_32364273() + facing.m_48689500(), pos.m_62825721() + facing.m_29389506(), pos.m_23514936() + facing.m_22521050())
            .m_41958956()
            .m_80029306()
         != C_89604096.f_74758574;
   }

   private boolean hasClearAirAroundPlayer() {
      for (int i = -1; i <= 1; i++) {
         for (C_28786548 facing : C_28786548.f_89301433) {
            if (facing.m_25426570().m_19017659()) {
               double d = mc.f_28396371.f_78826675 + facing.m_48689500();
               double d2 = mc.f_28396371.f_31030949 + i;
               double d3 = mc.f_28396371.f_97691941 + facing.m_22521050();
               if (mc.f_26407825.getBlockState(d, d2, d3).m_41958956().m_80029306() != C_89604096.f_74758574) {
                  return false;
               }
            }
         }
      }

      return true;
   }
}
