package net.augustus.modules.modes.criticals;

import java.util.function.BiFunction;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.modules.combat.Criticals;
import net.augustus.settings.SettingGroup;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;

public class PacketCriticalsMode extends CriticalsMode implements AttackEntityListener {
   public PacketCriticalsMode(Criticals criticals, SettingGroup doubleValue) {
      super(criticals, doubleValue, "Packet");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(1);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new PacketCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.shouldCrit()) {
         mc.player.networkHandler.sendPacket(new Position(mc.player.x, mc.player.y + 6.0E-15, mc.player.z, false));
         mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket(false));
      }
   }
}
