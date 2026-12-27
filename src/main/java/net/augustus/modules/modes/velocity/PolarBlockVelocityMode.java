package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.SettingGroup;
import net.minecraft.block.state.BlockState;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

public class PolarBlockVelocityMode extends VelocityMode implements PacketListener {
   public PolarBlockVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "PolarBlock");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new PolarBlockVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.canApplyVelocity()
         && !event.isCancelled()
         && event.getPacket() instanceof EntityVelocityS2CPacket
         && mc.player != null
         && mc.world != null
         && mc.player.onGround) {
         int n = MathHelper.floor(mc.player.x);
         int n2 = MathHelper.floor(mc.player.y + 2.0);
         int n3 = MathHelper.floor(mc.player.z);
         BlockState blockState2 = mc.world.getBlockState2(n, n2, n3);
         Box collisionBoundingBox = blockState2.getBlock().getCollisionBoundingBox(mc.world, blockState2, n, n2, n3);
         if (collisionBoundingBox != null
            && mc.player.getShape() != null
            && mc.player.getShape().moved(0.0, 2.0F - mc.player.height + 0.05, 0.0).intersects(collisionBoundingBox)) {
            ((EntityVelocityS2CPacket)event.getPacket()).setApplyHorizontalVelocity(false);
         }
      }
   }
}
