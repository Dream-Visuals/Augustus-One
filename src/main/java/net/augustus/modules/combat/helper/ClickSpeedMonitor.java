package net.augustus.modules.combat.helper;

import com.google.common.util.concurrent.AtomicDouble;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.augustus.events.EventPacket;
import net.augustus.utils.clicker.SwingDelayPair;
import net.augustus.utils.interfaces.MC;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ArmSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Action;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.world.HitResult.Type;

public class ClickSpeedMonitor implements MC {
   private int previousSwingDelay;
   public int zeroDelaySwingCount;
   private final boolean strictCheck;
   private boolean exceedsCpsLimit;
   private int ticksSinceLastSwing;
   private boolean placedBlockThisTick;
   private final ArrayList recentSwingDelays;
   private final ArrayList delayHistory;
   private final ArrayList pendingSwingPairs;
   private boolean digging;
   private int ticksSinceAttack;
   private final boolean monitoringEnabled = true;
   private int sampleWindowSize;

   private double calculateAverageDelay(List list) {
      ArrayList list2 = new ArrayList(list);
      if (!list2.isEmpty()) {
         list2.remove(0);
         list2.add(1);
         return list2.stream().mapToDouble(obj -> ((Number)obj).doubleValue()).average().orElse(0.0);
      } else {
         return 0.0;
      }
   }

   private static void accumulateSquaredDeviation(AtomicDouble atomicDouble, double d, Integer num) {
      atomicDouble.getAndAdd(Math.pow(num.doubleValue() - d, 2.0));
   }

   private boolean isPointingAtLivingEntity() {
      return mc.crosshairTarget != null && mc.crosshairTarget.type == Type.ENTITY && mc.crosshairTarget.entity instanceof LivingEntity;
   }

   public ClickSpeedMonitor(int n) {
      this.strictCheck = false;
      this.pendingSwingPairs = new ArrayList();
      this.ticksSinceAttack = 0;
      this.zeroDelaySwingCount = 0;
      this.delayHistory = new ArrayList();
      this.recentSwingDelays = new ArrayList();
      this.ticksSinceLastSwing = 0;
      this.placedBlockThisTick = false;
      this.digging = false;
      this.exceedsCpsLimit = false;
      this.sampleWindowSize = n;
   }

   public void onPacketReceive(EventPacket event) {
      if (event.getPacket() instanceof PlayerRespawnS2CPacket) {
         this.zeroDelaySwingCount = 0;
      }
   }

   private double calculateCps(List list) {
      return 20.0 / this.calculateAverageDelay(list);
   }

   public void onPacketSend(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof PlayerMoveC2SPacket) {
         this.exceedsCpsLimit = false;

         for (SwingDelayPair swingDelayPair : (Iterable<SwingDelayPair>)(Iterable)this.pendingSwingPairs) {
            if (this.ticksSinceAttack <= 0 || this.isPointingAtLivingEntity()) {
               if (swingDelayPair.currentDelay == 0) {
                  this.zeroDelaySwingCount++;
               }

               this.recentSwingDelays.add(swingDelayPair.currentDelay);

               while (this.recentSwingDelays.size() > this.sampleWindowSize) {
                  this.recentSwingDelays.remove(0);
               }

               this.exceedsCpsLimit = this.calculateCps(this.recentSwingDelays) > 14.75;
            }
         }

         this.pendingSwingPairs.clear();
         this.ticksSinceLastSwing++;
         this.ticksSinceAttack++;
         this.placedBlockThisTick = false;
      }

      if (packet instanceof ArmSwingC2SPacket && !this.digging && !this.placedBlockThisTick) {
         boolean flag2 = this.ticksSinceLastSwing > 0;
         if (this.ticksSinceLastSwing <= 15 && this.previousSwingDelay <= 15 && flag2) {
            SwingDelayPair swingDelayPair2 = new SwingDelayPair(this.ticksSinceLastSwing, this.previousSwingDelay);
            this.pendingSwingPairs.add(swingDelayPair2);
         }

         this.previousSwingDelay = this.ticksSinceLastSwing;
         this.ticksSinceLastSwing = 0;
      }

      if (packet instanceof PlayerInteractEntityC2SPacket && ((PlayerInteractEntityC2SPacket)packet).getAction() == Action.ATTACK) {
         this.ticksSinceAttack = 0;
      }

      if (packet instanceof PlayerUseC2SPacket) {
         this.placedBlockThisTick = true;
      }

      if (packet instanceof PlayerHandActionC2SPacket) {
         PlayerHandActionC2SPacket packet3 = (PlayerHandActionC2SPacket)packet;
         if (packet3.getAction() == net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket.Action.START_DESTROY_BLOCK) {
            this.digging = true;
            if (mc.interactionManager.hasCreativeInventory()) {
               this.digging = false;
            }
         }

         if (packet3.getAction() == net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket.Action.ABORT_DESTROY_BLOCK
            || packet3.getAction() == net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket.Action.STOP_DESTROY_BLOCK) {
            this.digging = false;
         }
      }
   }

   private double calculateStandardDeviation(Collection items) {
      double d = 0.0;
      double d2 = 0.0;

      for (Integer num : (Iterable<Integer>)(Iterable)items) {
         d += num.doubleValue();
      }

      double d3 = d / items.size();

      for (Integer num2 : (Iterable<Integer>)(Iterable)items) {
         d2 += (num2.doubleValue() - d3) * (num2.doubleValue() - d3);
      }

      return Math.sqrt(d2 / items.size());
   }

   public boolean isExceedsCpsLimit() {
      return this.exceedsCpsLimit;
   }
}
