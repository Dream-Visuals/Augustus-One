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

public class RiasP100PerfectHitCheck extends ModuleMode {
   private int attacksThisTick;
   private C_74425583 targetEntity = null;
   private final StatisticalSampleBuffer hitTimingBuffer = new StatisticalSampleBuffer(25);

   @Override
   public void onTick() {
   }

   public RiasP100PerfectHitCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_94816707) {
         C_94816707 packet2 = (C_94816707)packet;
         if (packet2.m_62746061() == C_11587539.f_13181237) {
            C_42232651 entityFromWorld = packet2.m_22189017(mc.f_26407825);
            if (entityFromWorld instanceof C_74425583) {
               this.targetEntity = (C_74425583)entityFromWorld;
               this.attacksThisTick++;
            }
         }
      }
   }

   private void alertPerfectHit() {
      ChatUtil.sendChat("Rias P100: PerfectHit1!");
   }
}
