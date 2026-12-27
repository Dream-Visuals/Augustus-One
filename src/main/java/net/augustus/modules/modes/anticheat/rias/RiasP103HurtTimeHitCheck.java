package net.augustus.modules.modes.anticheat.rias;

import java.util.LinkedList;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.math.StatisticalSampleBuffer;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_94816707.C_11587539;

public class RiasP103HurtTimeHitCheck extends ModuleMode {
   private boolean attackedThisTick;
   private double violationLevel;
   private final StatisticalSampleBuffer[] hurtTimeBuffers = new StatisticalSampleBuffer[10];
   private final LinkedList recentHurtTimes = new LinkedList();
   private C_74425583 targetEntity;

   private double computeHurtTimeScore() {
      return 0.0;
   }

   private void alertHurtTimeHit(String str) {
      ChatUtil.sendChat("Rias P103: HurtTimeHit: " + str);
   }

   private void evaluateHurtTimeBuffers() {
   }

   private boolean areAllBuffersReady() {
      for (StatisticalSampleBuffer statisticalSampleBuffer : this.hurtTimeBuffers) {
         if (!statisticalSampleBuffer.isFull()) {
            return false;
         }
      }

      return true;
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_94816707) {
         C_94816707 packet2 = (C_94816707)packet;
         if (packet2.m_62746061() == C_11587539.f_13181237) {
            C_42232651 entityFromWorld = packet2.m_22189017(mc.f_26407825);
            if (entityFromWorld instanceof C_74425583) {
               this.targetEntity = (C_74425583)entityFromWorld;
               this.attackedThisTick = true;
            }
         }
      }
   }

   @Override
   public void onTick() {
   }

   private void clearAllBuffers() {
      for (StatisticalSampleBuffer statisticalSampleBuffer : this.hurtTimeBuffers) {
         statisticalSampleBuffer.clear();
      }
   }

   public RiasP103HurtTimeHitCheck(long l, String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);

      for (int i = 0; i < this.hurtTimeBuffers.length; i++) {
         this.hurtTimeBuffers[i] = new StatisticalSampleBuffer(20);
      }
   }

   private static double unboxDouble(Double d) {
      return d;
   }
}
