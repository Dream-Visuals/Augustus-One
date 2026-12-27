package net.augustus.modules.combat.helper;

import com.google.common.util.concurrent.AtomicDouble;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.augustus.events.EventPacket;
import net.augustus.utils.clicker.SwingDelayPair;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_48895263;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_98608386;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_94816707.C_11587539;
import net.minecraft.unmapped.C_98608386.C_61305662;

public class ClickSpeedMonitor implements MC {
   private int previousSwingDelay;
   public int zeroDelaySwingCount;
   private final boolean strictCheck;
   private boolean exceedsCpsLimit;
   private int ticksSinceLastSwing;
   private boolean placedBlockThisTick;
   private final ArrayList recentSwingDelays;
   private final ArrayList delayHistory;
   private final ArrayList<SwingDelayPair> pendingSwingPairs;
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
      return mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_19478796 && mc.f_81460813.f_38514196 instanceof C_74425583;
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
      if (event.getPacket() instanceof C_04694721) {
         this.zeroDelaySwingCount = 0;
      }
   }

   private double calculateCps(List list) {
      return 20.0 / this.calculateAverageDelay(list);
   }

   public void onPacketSend(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_20099658) {
         this.exceedsCpsLimit = false;

         for (SwingDelayPair swingDelayPair : this.pendingSwingPairs) {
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

      if (packet instanceof C_48895263 && !this.digging && !this.placedBlockThisTick) {
         boolean flag2 = this.ticksSinceLastSwing > 0;
         if (this.ticksSinceLastSwing <= 15 && this.previousSwingDelay <= 15 && flag2) {
            SwingDelayPair swingDelayPair2 = new SwingDelayPair(this.ticksSinceLastSwing, this.previousSwingDelay);
            this.pendingSwingPairs.add(swingDelayPair2);
         }

         this.previousSwingDelay = this.ticksSinceLastSwing;
         this.ticksSinceLastSwing = 0;
      }

      if (packet instanceof C_94816707 && ((C_94816707)packet).m_62746061() == C_11587539.f_13181237) {
         this.ticksSinceAttack = 0;
      }

      if (packet instanceof C_18902094) {
         this.placedBlockThisTick = true;
      }

      if (packet instanceof C_98608386) {
         C_98608386 packet3 = (C_98608386)packet;
         if (packet3.m_94032130() == C_61305662.f_00180718) {
            this.digging = true;
            if (mc.f_17639899.m_87073809()) {
               this.digging = false;
            }
         }

         if (packet3.m_94032130() == C_61305662.f_77610326 || packet3.m_94032130() == C_61305662.f_86491769) {
            this.digging = false;
         }
      }
   }

   private double calculateStandardDeviation(Collection<Integer> items) {
      double d = 0.0;
      double d2 = 0.0;

      for (Integer num : items) {
         d += num.doubleValue();
      }

      double d3 = d / items.size();

      for (Integer num2 : items) {
         d2 += (num2.doubleValue() - d3) * (num2.doubleValue() - d3);
      }

      return Math.sqrt(d2 / items.size());
   }

   public boolean isExceedsCpsLimit() {
      return this.exceedsCpsLimit;
   }
}
