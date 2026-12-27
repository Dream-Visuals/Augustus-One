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
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Action;
import net.minecraft.world.HitResult.Type;

public class TestLatencyModule extends Module implements PacketDelayListener, TickListener, ClickListener {
   private LivingEntity targetEntity;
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
      Packet packet = event.getPacket();
      if (this.delayingOutgoing) {
         event.setDelayed(true);
      }

      if (packet instanceof PlayerInteractEntityC2SPacket) {
         PlayerInteractEntityC2SPacket packet2 = (PlayerInteractEntityC2SPacket)packet;
         if (packet2.getAction() == Action.ATTACK) {
            Entity entityFromWorld = packet2.getInteractTarget(mc.world);
            if (entityFromWorld instanceof LivingEntity) {
               this.targetEntity = (LivingEntity)entityFromWorld;
               this.timeHelper.reset();
               if (this.targetEntity.damagedTimer <= 1 && this.remainingTicks <= 0 && !event.isDelayed()) {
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
         if (mc.crosshairTarget == null || mc.crosshairTarget.type != Type.ENTITY || !mc.crosshairTarget.entity.equals(this.targetEntity)) {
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
