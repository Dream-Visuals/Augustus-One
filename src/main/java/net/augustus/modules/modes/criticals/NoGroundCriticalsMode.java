package net.augustus.modules.modes.criticals;

import java.util.function.BiFunction;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Criticals;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class NoGroundCriticalsMode extends PacketCriticalsModeBase implements PacketListener {
   private final DoubleValue floating = new DoubleValue(this.parentModule, "Floating", 0.0, 0.0, 1.0, 7, this.modeSetting).visibleWhen(() -> this.isSelected());

   public NoGroundCriticalsMode(Criticals criticals, SettingGroup doubleValue) {
      super(criticals, doubleValue, "NoGround");
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(26);
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new NoGroundCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacketSend(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof PlayerMoveC2SPacket && this.shouldCrit()) {
         PlayerMoveC2SPacket packet2 = (PlayerMoveC2SPacket)packet;
         packet2.setOnGround(false);
         if (this.floating.getValue() != 0.0) {
            packet2.setPositionY(packet2.getMinY() + this.floating.getValue());
         }

         this.clearPendingAttack();
      }
   }
}
