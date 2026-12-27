package net.augustus.modules.modes.velocity;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BiFunction;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.network.PacketFlushMarker;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_11134548;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_31847740;
import net.minecraft.unmapped.C_44929569;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_67358769;

public class IntavePolarFlagVelocityMode extends VelocityMode implements PacketListener, UpdateListener {
   private final BooleanValue polar = (BooleanValue)new BooleanValue(this.parentModule, "Polar", false).withVisibility(() -> this.isSelected());
   private final Queue queuedPackets = new ConcurrentLinkedQueue();
   private boolean sinkingActive;
   private double hurtStartY;
   private int transactionCounter;

   public IntavePolarFlagVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "Intave/PolarFlag");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(43);
   }

   @Override
   public void onEnable() {
      if (mc.f_28396371 != null) {
         this.queuedPackets.forEach(obj -> {
            try {
               if (!(obj instanceof PacketFlushMarker)) {
                  ((C_03562565)obj).m_04853589(mc.m_55181026().m_35397109().m_00769931());
               }
            } catch (Exception e) {
            }
         });
      }

      this.queuedPackets.clear();
   }

   @Override
   public void onDisable() {
      this.sinkingActive = false;
      this.queuedPackets.clear();
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new IntavePolarFlagVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (!this.canApplyVelocity()) {
         if (!this.queuedPackets.isEmpty()) {
            this.flushQueuedPackets();
         }

         this.sinkingActive = false;
      } else if (mc.f_28396371 != null && mc.f_28396371.f_41909716 >= 100) {
         if (event.getPacket() instanceof C_31847740 && !this.sinkingActive) {
            this.transactionCounter++;
            if (this.polar.getValue() ? this.transactionCounter > 2 : this.transactionCounter > 0) {
               this.transactionCounter = 0;
               this.flushQueuedPackets();
            }
         }

         if (event.getPacket() instanceof C_11134548) {
            C_11134548 packet = (C_11134548)event.getPacket();
            if (packet.m_16748207(mc.f_26407825) == mc.f_28396371 && packet.m_59227312() == 2 && mc.f_28396371.f_47825615) {
               if (!this.sinkingActive) {
                  this.hurtStartY = mc.f_28396371.f_31030949;
               }

               this.sinkingActive = true;
            }
         }

         if (!(event.getPacket() instanceof C_47185453)
            && !(event.getPacket() instanceof C_11134548)
            && !(event.getPacket() instanceof C_67358769)
            && !(event.getPacket() instanceof C_44929569)) {
            this.queuedPackets.add(event.getPacket());
            event.setCancelled(true);
         }

         if (event.getPacket() instanceof C_24866764) {
            C_24866764 packet2 = (C_24866764)event.getPacket();
            this.sinkingActive = false;
         }
      } else {
         this.queuedPackets.clear();
      }
   }

   @Override
   public void onPreUpdate() {
      if (this.canApplyVelocity() && mc.f_28396371 != null && !this.sinkingActive) {
         int n = C_45510667.m_80489169(mc.f_28396371.m_41837471().f_80314167);
         int n2 = C_45510667.m_78771816(mc.f_28396371.m_41837471().f_80314167);
         if (Math.abs(n - mc.f_28396371.m_41837471().f_80314167) < 1.0E-4) {
            mc.f_28396371.m_70517412(mc.f_28396371.f_78826675, n, mc.f_28396371.f_97691941);
         } else if (Math.abs(n2 - mc.f_28396371.m_41837471().f_80314167) < 1.0E-4) {
            mc.f_28396371.m_70517412(mc.f_28396371.f_78826675, n2, mc.f_28396371.f_97691941);
         }
      }
   }

   @Override
   public void onPostUpdate() {
      if (this.canApplyVelocity() && mc.f_28396371 != null && mc.f_26407825 != null) {
         if (this.sinkingActive) {
            mc.f_28396371.f_31030949 -= 1.0E-7;
         }

         if (this.hurtStartY - mc.f_28396371.f_31030949 > 0.03 || !(mc.f_26407825.m_77852500(mc.f_28396371.m_07161287()).m_41958956() instanceof C_63816781)) {
            this.sinkingActive = false;
         }
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      if (event.getPacket() instanceof C_20099658 && ((C_20099658)event.getPacket()).m_30439642()) {
         mc.f_28396371.m_70517412(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941);
      }
   }

   private void flushQueuedPackets() {
      this.queuedPackets.forEach(obj -> {
         try {
            if (!(obj instanceof PacketFlushMarker)) {
               ((C_03562565)obj).m_04853589(mc.m_55181026().m_35397109().m_00769931());
            }
         } catch (Exception e) {
         }
      });
      this.queuedPackets.clear();
   }
}
