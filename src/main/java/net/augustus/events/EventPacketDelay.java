package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import java.util.Queue;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.augustus.events.listeners.PacketDelayListener;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_10918870;
import net.minecraft.unmapped.C_35369014;
import net.minecraft.unmapped.C_74425583;

public class EventPacketDelay extends AbstractEvent<PacketDelayListener> {
   private double maxTargetDistance;
   private C_03562565 packet;
   private C_35369014 packetDirection;
   public static final int ID = 25;
   private int outgoingDelayMs;
   private C_74425583 targetEntity;
   private ReentrantReadWriteLock queueLock;
   private Queue outboundQueue;
   private boolean delayed = false;
   private int incomingDelayMs;
   private C_10918870 netHandler;
   private final PacketDelayDirection direction;

   public int getIncomingDelayMs() {
      return this.incomingDelayMs;
   }

   public EventPacketDelay(PacketDelayDirection packetDelayDirection, C_03562565 packet2, C_10918870 netHandler2, C_35369014 enumPacketDirection) {
      this.targetEntity = null;
      this.incomingDelayMs = -1;
      this.outgoingDelayMs = -1;
      this.direction = packetDelayDirection;
      this.packet = packet2;
      this.netHandler = netHandler2;
      this.packetDirection = enumPacketDirection;
   }

   public void setIncomingDelayWithTarget(int n, C_74425583 entity, double d) {
      this.incomingDelayMs = n;
      this.targetEntity = entity;
      this.maxTargetDistance = d;
   }

   public ReentrantReadWriteLock getQueueLock() {
      return this.queueLock;
   }

   public void setDelayed(boolean flag) {
      if (flag) {
         this.delayed = true;
      }
   }

   public void setPacket(C_03562565 packet2) {
      this.packet = packet2;
   }

   public C_03562565 getPacket() {
      return this.packet;
   }

   public C_74425583 getTargetEntity() {
      return this.targetEntity;
   }

   public boolean isDelayed() {
      return this.delayed;
   }

   public double getMaxTargetDistance() {
      return this.maxTargetDistance;
   }

   public void setQueueLock(ReentrantReadWriteLock reentrantReadWriteLock) {
      this.queueLock = reentrantReadWriteLock;
   }

   public void setDelayedWithTarget(boolean flag, C_74425583 entity, double d) {
      if (flag) {
         this.delayed = true;
         this.targetEntity = entity;
         this.maxTargetDistance = d;
      }
   }

   public void call(PacketDelayListener listener) {
      if (this.direction == PacketDelayDirection.INCOMING) {
         listener.onIncomingPacketDelay(this);
      } else {
         listener.onOutgoingPacketDelay(this);
      }
   }

   public Queue getOutboundQueue() {
      return this.outboundQueue;
   }

   public void setPacketDirection(C_35369014 enumPacketDirection) {
      this.packetDirection = enumPacketDirection;
   }

   public void setOutboundQueue(Queue queue) {
      this.outboundQueue = queue;
   }

   public boolean hasOutgoingDelay() {
      return this.getOutgoingDelayMs() > 0;
   }

   public int getOutgoingDelayMs() {
      return this.outgoingDelayMs;
   }

   public C_10918870 getNetHandler() {
      return this.netHandler;
   }

   public EventPacketDelay(PacketDelayDirection packetDelayDirection, C_03562565 packet2, Queue queue, ReentrantReadWriteLock reentrantReadWriteLock) {
      this.targetEntity = null;
      this.incomingDelayMs = -1;
      this.outgoingDelayMs = -1;
      this.direction = packetDelayDirection;
      this.packet = packet2;
      this.outboundQueue = queue;
      this.queueLock = reentrantReadWriteLock;
   }

   public void setOutgoingDelayMs(int n) {
      this.outgoingDelayMs = n;
   }

   public void setNetHandler(C_10918870 netHandler2) {
      this.netHandler = netHandler2;
   }

   public C_35369014 getPacketDirection() {
      return this.packetDirection;
   }

   public void setIncomingDelayMs(int n) {
      this.incomingDelayMs = n;
   }

   public boolean hasIncomingDelay() {
      return this.getIncomingDelayMs() > 0;
   }
}
