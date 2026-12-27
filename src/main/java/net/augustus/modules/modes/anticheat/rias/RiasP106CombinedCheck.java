package net.augustus.modules.modes.anticheat.rias;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.math.StatisticalSampleBuffer;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_94816707.C_11587539;

public class RiasP106CombinedCheck extends ModuleMode {
   private int ticksInRange;
   private boolean attackedThisTick;
   private final StatisticalSampleBuffer hitDelayBuffer;
   private final StatisticalSampleBuffer firstHitBuffer = new StatisticalSampleBuffer(20);
   private int ticksSinceAttack;
   private C_74425583 targetEntity;
   private boolean wasInRange;
   private final StatisticalSampleBuffer combinedScoreBuffer;

   @Override
   public void onTick() {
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

   private void alertCombined(double d, double d2) {
      ChatUtil.sendChat("Rias P106: Combined: " + d + ", " + d2);
   }

   public RiasP106CombinedCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.hitDelayBuffer = new StatisticalSampleBuffer(20);
      this.combinedScoreBuffer = new StatisticalSampleBuffer(20);
   }
}
