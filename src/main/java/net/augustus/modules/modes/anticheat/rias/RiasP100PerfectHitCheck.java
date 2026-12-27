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

public class RiasP100PerfectHitCheck extends ModuleMode {
   private int attacksThisTick;
   private LivingEntity targetEntity = null;
   private final StatisticalSampleBuffer hitTimingBuffer = new StatisticalSampleBuffer(25);

   @Override
   public void onTick() {
   }

   public RiasP100PerfectHitCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }

   @Override
   public void onClientPacket(Packet packet) {
      if (packet instanceof PlayerInteractEntityC2SPacket) {
         PlayerInteractEntityC2SPacket packet2 = (PlayerInteractEntityC2SPacket)packet;
         if (packet2.getAction() == Action.ATTACK) {
            Entity entityFromWorld = packet2.getInteractTarget(mc.world);
            if (entityFromWorld instanceof LivingEntity) {
               this.targetEntity = (LivingEntity)entityFromWorld;
               this.attacksThisTick++;
            }
         }
      }
   }

   private void alertPerfectHit() {
      ChatUtil.sendChat("Rias P100: PerfectHit1!");
   }
}
