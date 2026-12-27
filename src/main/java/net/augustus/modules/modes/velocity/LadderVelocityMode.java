package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.SettingGroup;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;

public class LadderVelocityMode extends VelocityMode implements PacketListener {
   private final BooleanValue ladderXZOnly = (BooleanValue)new BooleanValue(this.parentModule, "LadderXZOnly", true, this.modeSetting)
      .withVisibility(() -> this.isSelected());

   public LadderVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "Ladder");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new LadderVelocityMode((Velocity)obj, (SettingGroup)obj2);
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
         && mc.player != null
         && event.getPacket() instanceof EntityVelocityS2CPacket
         && mc.player.isClimbing()) {
         EntityVelocityS2CPacket packet2 = (EntityVelocityS2CPacket)event.getPacket();
         if (packet2.getId() == mc.player.getNetworkId()) {
            packet2.setMotionX(0);
            packet2.setMotionZ(0);
            if (!this.ladderXZOnly.getValue()) {
               packet2.setMotionY(0);
            }
         }
      }
   }
}
