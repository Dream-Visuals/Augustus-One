package baritone.api;

import baritone.api.cache.IWorldScanner;
import baritone.api.command.ICommandSystem;
import baritone.api.schematic.ISchematicSystem;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;

public interface IBaritoneProvider {
   default IBaritone getBaritoneForMinecraft(Minecraft mc) {
      for (IBaritone baritone : (Iterable<IBaritone>)(Iterable)this.getAllBaritones()) {
         if (Objects.equals(mc, baritone.getPlayerContext().getMc())) {
            return baritone;
         }
      }

      return null;
   }

   boolean destroyBaritone(IBaritone var1);

   IWorldScanner getInstance3();

   default IBaritone getBaritoneForPlayer(LocalClientPlayerEntity player) {
      for (IBaritone baritone : (Iterable<IBaritone>)(Iterable)this.getAllBaritones()) {
         if (Objects.equals(player, baritone.getPlayerContext().player())) {
            return baritone;
         }
      }

      return null;
   }

   ICommandSystem getInstance2();

   IBaritone getPrimaryBaritone();

   List getAllBaritones();

   ISchematicSystem getInstance();

   default IBaritone getBaritoneForConnection(ClientPlayNetworkHandler netHandlerPlayClient) {
      for (IBaritone baritone : (Iterable<IBaritone>)(Iterable)this.getAllBaritones()) {
         LocalClientPlayerEntity player = baritone.getPlayerContext().player();
         if (player != null && player.networkHandler == netHandlerPlayClient) {
            return baritone;
         }
      }

      return null;
   }

   IBaritone createBaritone(Minecraft var1);
}
