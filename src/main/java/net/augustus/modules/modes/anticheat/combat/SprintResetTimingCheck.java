package net.augustus.modules.modes.anticheat.combat;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.math.NumberFormatUtil;
import net.augustus.utils.math.StatisticalSampleBuffer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket.Action;

public class SprintResetTimingCheck extends ModuleMode {
   private boolean didSprintReset;
   private final StatisticalSampleBuffer resetCountBuffer;
   private int ticksSinceAttack;
   private final StatisticalSampleBuffer startHurtTimeBuffer = new StatisticalSampleBuffer(20);
   private int ticksSinceHurt;
   private final StatisticalSampleBuffer stopSprintDurationBuffer;
   private final StatisticalSampleBuffer resetSuccessBuffer;
   private final StatisticalSampleBuffer endHurtTimeBuffer = new StatisticalSampleBuffer(20);
   private int sprintStartCount;
   private LivingEntity targetEntity;
   private int ticksSinceStopSprint;

   @Override
   public void onClientPacket(Packet packet) {
   }

   private boolean hasActiveTarget() {
      return this.targetEntity != null && this.ticksSinceAttack <= 40;
   }

   public void handlePlayerPacket(PlayerMoveC2SPacket packet) {
      this.ticksSinceAttack++;
      if (this.ticksSinceStopSprint != -1) {
         this.ticksSinceStopSprint++;
      }

      if (this.hasActiveTarget()) {
         this.ticksSinceHurt++;
         if (this.targetEntity.damagedTimer == 9) {
            this.ticksSinceHurt = 0;
            if (this.sprintStartCount > 0) {
               double sprintStartCount2 = this.sprintStartCount;
               this.resetCountBuffer.add(sprintStartCount2);
               if (this.resetCountBuffer.isFull()) {
                  this.logMessage(
                     "Count AVG: "
                        + NumberFormatUtil.formatDecimal(this.resetCountBuffer.mean(), 3)
                        + " "
                        + NumberFormatUtil.formatDecimal(this.resetCountBuffer.stdDev(), 3)
                  );
               }
            }

            this.sprintStartCount = 0;
            double d = this.didSprintReset ? 1.0 : 0.0;
            this.resetSuccessBuffer.add(d);
            this.didSprintReset = false;
         }
      }
   }

   public void handleEntityActionPacket(PlayerMovementActionC2SPacket packet) {
      if (!this.hasActiveTarget()) {
         this.ticksSinceStopSprint = -1;
         this.sprintStartCount = 0;
      } else {
         Action action = packet.getAction();
         if (action == Action.START_SPRINTING) {
            this.sprintStartCount++;
            double ticksSinceHurt2 = this.ticksSinceHurt;
            this.startHurtTimeBuffer.add(ticksSinceHurt2);
            if (this.ticksSinceStopSprint != -1) {
               if (this.ticksSinceStopSprint == 0) {
                  this.logMessage("IMPOSSIBLE DURATION!");
               }

               double ticksSinceStopSprint2 = this.ticksSinceStopSprint;
               this.stopSprintDurationBuffer.add(ticksSinceStopSprint2);
            }

            this.didSprintReset = true;
            if (this.isDebugOutputEnabled()) {
               if (this.startHurtTimeBuffer.isFull()) {
                  String str2 = "StartHurtTimes AVG: "
                     + NumberFormatUtil.formatDecimal(this.startHurtTimeBuffer.mean(), 3)
                     + " "
                     + NumberFormatUtil.formatDecimal(this.startHurtTimeBuffer.stdDev(), 3);
                  this.logMessage(str2);
               }

               if (this.endHurtTimeBuffer.isFull()) {
                  String str3 = "EndHurtTimes AVG: "
                     + NumberFormatUtil.formatDecimal(this.endHurtTimeBuffer.mean(), 3)
                     + " "
                     + NumberFormatUtil.formatDecimal(this.endHurtTimeBuffer.stdDev(), 3);
                  this.logMessage(str3);
               }

               this.logMessage(
                  "Success AVG: "
                     + NumberFormatUtil.formatDecimal(this.resetSuccessBuffer.mean(), 3)
                     + " "
                     + NumberFormatUtil.formatDecimal(this.resetSuccessBuffer.stdDev(), 3)
               );
               if (this.stopSprintDurationBuffer.isFull()) {
                  this.logMessage(
                     "Duration AVG: "
                        + NumberFormatUtil.formatDecimal(this.stopSprintDurationBuffer.mean(), 3)
                        + " "
                        + NumberFormatUtil.formatDecimal(this.stopSprintDurationBuffer.stdDev(), 3)
                  );
               }
            }
         } else if (action == Action.STOP_SPRINTING) {
            double ticksSinceHurt3 = this.ticksSinceHurt;
            this.endHurtTimeBuffer.add(ticksSinceHurt3);
            this.ticksSinceStopSprint = 0;
         }
      }
   }

   public SprintResetTimingCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.stopSprintDurationBuffer = new StatisticalSampleBuffer(20);
      this.resetCountBuffer = new StatisticalSampleBuffer(40);
      this.resetSuccessBuffer = new StatisticalSampleBuffer(200);
      this.ticksSinceStopSprint = -1;
      this.sprintStartCount = 0;
      this.ticksSinceHurt = 0;
      this.targetEntity = null;
      this.didSprintReset = false;
   }

   private boolean isDebugOutputEnabled() {
      return true;
   }

   public void handleAttackPacket(PlayerInteractEntityC2SPacket packet) {
      Entity entityFromWorld = packet.getInteractTarget(mc.world);
      if (entityFromWorld instanceof LivingEntity) {
         this.targetEntity = (LivingEntity)entityFromWorld;
      }

      this.ticksSinceAttack = 0;
   }

   @Override
   public void onTick() {
   }

   private void logMessage(String str) {
      ChatUtil.sendChat(str);
   }
}
