package net.augustus.modules.modes.anticheat.rias;

import java.util.LinkedList;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.math.StatisticalSampleBuffer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Action;

public class RiasP103HurtTimeHitCheck extends ModuleMode {
   private boolean attackedThisTick;
   private double violationLevel;
   private final StatisticalSampleBuffer[] hurtTimeBuffers = new StatisticalSampleBuffer[10];
   private final LinkedList recentHurtTimes = new LinkedList();
   private LivingEntity targetEntity;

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
