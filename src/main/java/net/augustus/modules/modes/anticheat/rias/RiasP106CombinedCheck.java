package net.augustus.modules.modes.anticheat.rias;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.math.StatisticalSampleBuffer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Action;

public class RiasP106CombinedCheck extends ModuleMode {
   private int ticksInRange;
   private boolean attackedThisTick;
   private final StatisticalSampleBuffer hitDelayBuffer;
   private final StatisticalSampleBuffer firstHitBuffer = new StatisticalSampleBuffer(20);
   private int ticksSinceAttack;
   private LivingEntity targetEntity;
   private boolean wasInRange;
   private final StatisticalSampleBuffer combinedScoreBuffer;

   @Override
   public void onTick() {
   }

   @Override
   public void onClientPacket(Packet packet) {
      if (packet instanceof PlayerInteractEntityC2SPacket) {
         PlayerInteractEntityC2SPacket packet2 = (PlayerInteractEntityC2SPacket)packet;
         if (packet2.getAction() == Action.ATTACK) {
            Entity entityFromWorld = packet2.getInteractTarget(mc.world);
            if (entityFromWorld instanceof LivingEntity) {
               this.targetEntity = (LivingEntity)entityFromWorld;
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
