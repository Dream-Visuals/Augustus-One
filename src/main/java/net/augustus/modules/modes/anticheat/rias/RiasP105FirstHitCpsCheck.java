package net.augustus.modules.modes.anticheat.rias;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.math.StatisticalSampleBuffer;
import net.augustus.viaversion.packet.C0APacketSwingHand;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_48895263;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_94816707.C_11587539;

public class RiasP105FirstHitCpsCheck extends ModuleMode {
   private double violationLevel;
   private int preHitSwingCount;
   private boolean attackedThisTick;
   private boolean swungThisTick;
   private final StatisticalSampleBuffer combatCpsBuffer;
   private final StatisticalSampleBuffer firstHitCpsBuffer = new StatisticalSampleBuffer(20);
   private int combatTicks;
   private boolean inCombat;
   private int ticksSinceLastHit;
   private C_74425583 targetEntity;
   private static final String c = "Rias P105: FirstHitCps!";

   private void alertFirstHitCps() {
      ChatUtil.sendChat("Rias P105: FirstHitCps!");
   }

   public RiasP105FirstHitCpsCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.combatCpsBuffer = new StatisticalSampleBuffer(40);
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

      if (packet instanceof C_48895263 || packet instanceof C0APacketSwingHand) {
         this.swungThisTick = true;
      }
   }

   @Override
   public void onTick() {
   }
}
