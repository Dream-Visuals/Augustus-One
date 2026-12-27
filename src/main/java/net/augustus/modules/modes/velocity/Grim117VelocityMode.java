package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventMotion;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.SettingGroup;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndAngles;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class Grim117VelocityMode extends VelocityMode implements PacketListener, MotionListener {
   private int lastSetbackTick = 0;
   private int cancelStage = 1;

   public Grim117VelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "Grim-1.17");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(18);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new Grim117VelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.canApplyVelocity()) {
         Packet packet = event.getPacket();
         if (packet instanceof EntityVelocityS2CPacket) {
            if (((EntityVelocityS2CPacket)packet).getId() == mc.player.getNetworkId() && this.lastSetbackTick != mc.player.ticks) {
               event.cancel();
               this.cancelStage = 1;
            }
         } else if (packet instanceof PlayerMoveS2CPacket) {
            this.lastSetbackTick = mc.player.ticks;
         }
      }
   }

   @Override
   public void onPreMotion(EventMotion event) {
      if (this.cancelStage > 0 && this.canApplyVelocity()) {
         this.cancelStage++;
         if (this.cancelStage == 2) {
            mc.player
               .networkHandler
               .addToSendQueueUnchecked(
                  new PositionAndAngles(
                     mc.player.lastX, mc.player.lastY, mc.player.lastZ, mc.player.lastYaw, mc.player.lastPitch, mc.player.lastY % 0.015625 == 0.0
                  )
               );
            mc.player.networkHandler.addToSendQueueUnchecked(new PlayerHandActionC2SPacket(Action.START_DESTROY_BLOCK, new BlockPos(mc.player), Direction.UP));
         } else {
            this.cancelStage = 0;
         }
      }
   }
}
