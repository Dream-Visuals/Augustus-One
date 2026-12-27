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

public class RiasP101TriggerCheck extends ModuleMode {
   private final StatisticalSampleBuffer triggerDelayBuffer = new StatisticalSampleBuffer(10);
   private LivingEntity targetEntity = null;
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
   public void onClientPacket(Packet packet) {
      if (packet instanceof ArmSwingC2SPacket || packet instanceof C0APacketSwingHand) {
         this.swingsThisTick++;
      }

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

   public RiasP101TriggerCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }

   private void alertTrigger() {
      ChatUtil.sendChat("Rias P101: Trigger!");
   }
}
