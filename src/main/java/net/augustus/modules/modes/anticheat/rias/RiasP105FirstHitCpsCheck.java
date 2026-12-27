package net.augustus.modules.modes.anticheat.rias;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.math.StatisticalSampleBuffer;
import net.augustus.viaversion.packet.C0APacketSwingHand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ArmSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Action;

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
   private LivingEntity targetEntity;
   private static final String c = "Rias P105: FirstHitCps!";

   private void alertFirstHitCps() {
      ChatUtil.sendChat("Rias P105: FirstHitCps!");
   }

   public RiasP105FirstHitCpsCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.combatCpsBuffer = new StatisticalSampleBuffer(40);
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

      if (packet instanceof ArmSwingC2SPacket || packet instanceof C0APacketSwingHand) {
         this.swungThisTick = true;
      }
   }

   @Override
   public void onTick() {
   }
}
