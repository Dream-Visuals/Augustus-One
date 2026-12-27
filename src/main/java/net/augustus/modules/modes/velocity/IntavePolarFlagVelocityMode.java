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
import net.minecraft.block.AirBlock;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuConfirmS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.util.math.MathHelper;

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
      if (mc.player != null) {
         this.queuedPackets.forEach(obj -> {
            try {
               if (!(obj instanceof PacketFlushMarker)) {
                  ((Packet)obj).handle(mc.getNetworkHandler().getConnection().getListener());
               }
            } catch (Exception var2) {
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
      } else if (mc.player != null && mc.player.ticks >= 100) {
         if (event.getPacket() instanceof InventoryMenuConfirmS2CPacket && !this.sinkingActive) {
            this.transactionCounter++;
            if (this.polar.getValue() ? this.transactionCounter > 2 : this.transactionCounter > 0) {
               this.transactionCounter = 0;
               this.flushQueuedPackets();
            }
         }

         if (event.getPacket() instanceof EntityEventS2CPacket) {
            EntityEventS2CPacket packet = (EntityEventS2CPacket)event.getPacket();
            if (packet.getEntity(mc.world) == mc.player && packet.getEvent() == 2 && mc.player.onGround) {
               if (!this.sinkingActive) {
                  this.hurtStartY = mc.player.y;
               }

               this.sinkingActive = true;
            }
         }

         if (!(event.getPacket() instanceof ChatMessageS2CPacket)
            && !(event.getPacket() instanceof EntityEventS2CPacket)
            && !(event.getPacket() instanceof DisconnectS2CPacket)
            && !(event.getPacket() instanceof EntityAnimationS2CPacket)) {
            this.queuedPackets.add(event.getPacket());
            event.setCancelled(true);
         }

         if (event.getPacket() instanceof PlayerMoveS2CPacket) {
            PlayerMoveS2CPacket packet2 = (PlayerMoveS2CPacket)event.getPacket();
            this.sinkingActive = false;
         }
      } else {
         this.queuedPackets.clear();
      }
   }

   @Override
   public void onPreUpdate() {
      if (this.canApplyVelocity() && mc.player != null && !this.sinkingActive) {
         int n = MathHelper.floor(mc.player.getShape().minY);
         int n2 = MathHelper.ceil(mc.player.getShape().minY);
         if (Math.abs(n - mc.player.getShape().minY) < 1.0E-4) {
            mc.player.setPosition(mc.player.x, n, mc.player.z);
         } else if (Math.abs(n2 - mc.player.getShape().minY) < 1.0E-4) {
            mc.player.setPosition(mc.player.x, n2, mc.player.z);
         }
      }
   }

   @Override
   public void onPostUpdate() {
      if (this.canApplyVelocity() && mc.player != null && mc.world != null) {
         if (this.sinkingActive) {
            mc.player.y -= 1.0E-7;
         }

         if (this.hurtStartY - mc.player.y > 0.03 || !(mc.world.getBlockState(mc.player.getCommandSourceBlockPos()).getBlock() instanceof AirBlock)) {
            this.sinkingActive = false;
         }
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      if (event.getPacket() instanceof PlayerMoveC2SPacket && ((PlayerMoveC2SPacket)event.getPacket()).hasPos()) {
         mc.player.setPosition(mc.player.x, mc.player.y, mc.player.z);
      }
   }

   private void flushQueuedPackets() {
      this.queuedPackets.forEach(obj -> {
         try {
            if (!(obj instanceof PacketFlushMarker)) {
               ((Packet)obj).handle(mc.getNetworkHandler().getConnection().getListener());
            }
         } catch (Exception var2) {
         }
      });
      this.queuedPackets.clear();
   }
}
