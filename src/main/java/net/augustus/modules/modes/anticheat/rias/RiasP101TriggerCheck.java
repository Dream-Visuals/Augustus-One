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

public class RiasP101TriggerCheck extends ModuleMode {
   private final StatisticalSampleBuffer triggerDelayBuffer = new StatisticalSampleBuffer(10);
   private C_74425583 targetEntity = null;
   private int attacksThisTick;
   private boolean wasLookingAtTarget;
   private int swingsThisTick;
   private boolean isInCombat;
   private int ticksOnTarget;
   private static final String c = "Rias P101: Trigger!";

   @Override
   public void onTick() {
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_48895263 || packet instanceof C0APacketSwingHand) {
         this.swingsThisTick++;
      }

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

   public RiasP101TriggerCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }

   private void alertTrigger() {
      ChatUtil.sendChat("Rias P101: Trigger!");
   }
}
