package net.augustus.modules.latency;

import java.awt.Color;
import net.augustus.events.EventClick;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.utils.TimeHelper;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_94816707.C_11587539;

public class TestLatencyModule extends Module implements PacketDelayListener, TickListener, ClickListener {
   private C_74425583 targetEntity;
   private boolean delayingOutgoing = false;
   private int remainingTicks = 0;
   private boolean pendingExtraClick = false;
   private boolean unusedFlag = false;
   private final TimeHelper timeHelper = new TimeHelper();

   public TestLatencyModule() {
      super("TestLatencyModule", "TestModul", Color.red, Categorys.LATENCY);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(7);
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      C_03562565 packet = event.getPacket();
      if (this.delayingOutgoing) {
         event.setDelayed(true);
      }

      if (packet instanceof C_94816707) {
         C_94816707 packet2 = (C_94816707)packet;
         if (packet2.m_62746061() == C_11587539.f_13181237) {
            C_42232651 entityFromWorld = packet2.m_22189017(mc.f_26407825);
            if (entityFromWorld instanceof C_74425583) {
               this.targetEntity = (C_74425583)entityFromWorld;
               this.timeHelper.reset();
               if (this.targetEntity.f_51635995 <= 1 && this.remainingTicks <= 0 && !event.isDelayed()) {
                  this.remainingTicks = 10;
                  this.pendingExtraClick = true;
               }
            }
         }
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.timeHelper.reached(2000L)) {
         this.targetEntity = null;
      }

      if (this.targetEntity != null) {
         this.remainingTicks--;
      }
   }

   @Override
   public void onPostTick() {
      if (this.targetEntity != null && this.remainingTicks <= 0 && (this.delayingOutgoing || this.pendingExtraClick)) {
         this.pendingExtraClick = false;
         this.delayingOutgoing = false;
         this.unusedFlag = false;
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (this.targetEntity != null && this.remainingTicks > 0) {
         if (mc.f_81460813 == null || mc.f_81460813.f_92820457 != C_25850426.f_19478796 || !mc.f_81460813.f_38514196.equals(this.targetEntity)) {
            this.delayingOutgoing = true;
         } else if (this.pendingExtraClick && !this.delayingOutgoing) {
            event.addLeftClicks(1);
            event.setBreakingBlock(true);
            event.setCriticalHit(true);
            this.delayingOutgoing = true;
         }
      }
   }
}
