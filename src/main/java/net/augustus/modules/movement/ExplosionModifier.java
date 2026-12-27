package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.TimeHelper;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;

public class ExplosionModifier extends Module implements PacketListener {
   private final DoubleValue xzMultiplierExplosion = new DoubleValue(this, "XZMultiplierExplosion", 1.0, 0.0, 10.0, 4);
   private final DoubleValue yMultiplierExplosion = new DoubleValue(this, "YMultiplierExplosion", 1.0, 0.0, 10.0, 4);
   private final BooleanValue modifyVelocityAfterExplosion = new BooleanValue(this, "ModifyVelocityAfterExplosion", true);
   private final DoubleValue xzMultiplierVelocity = new DoubleValue(this, "XZMultiplierVelocity", 1.0, 0.0, 10.0, 4);
   private final DoubleValue yMultiplierVelocity = new DoubleValue(this, "YMultiplierVelocity", 1.0, 0.0, 10.0, 4);
   private final TimeHelper timeHelper = new TimeHelper();

   public ExplosionModifier() {
      super("ExplosionModifier", "ExplosionModifizierer", new Color(235, 91, 52), Categorys.MOVEMENT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof ExplosionS2CPacket) {
         ExplosionS2CPacket packet2 = (ExplosionS2CPacket)packet;
         if (mc.player.distanceTo(packet2.getX(), packet2.getY(), packet2.getZ()) < 5.0) {
            this.timeHelper.reset();
         }

         packet2.setMotionX((float)(packet2.getMotionX() * this.xzMultiplierExplosion.getValue()));
         packet2.setMotionY((float)(packet2.getMotionY() * this.yMultiplierExplosion.getValue()));
         packet2.setMotionZ((float)(packet2.getMotionZ() * this.xzMultiplierExplosion.getValue()));
      }

      if (packet instanceof EntityVelocityS2CPacket && !this.timeHelper.reached(200L) && this.modifyVelocityAfterExplosion.getValue()) {
         EntityVelocityS2CPacket packet3 = (EntityVelocityS2CPacket)packet;
         packet3.setMotionX((int)(packet3.getVelocityX() * this.xzMultiplierVelocity.getValue()));
         packet3.setMotionY((int)(packet3.getVelocityY() * this.yMultiplierVelocity.getValue()));
         packet3.setMotionZ((int)(packet3.getVelocityZ() * this.xzMultiplierVelocity.getValue()));
      }
   }
}
