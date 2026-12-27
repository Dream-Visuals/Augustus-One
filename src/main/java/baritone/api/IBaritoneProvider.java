package baritone.api;

import baritone.api.cache.IWorldScanner;
import baritone.api.command.ICommandSystem;
import baritone.api.schematic.ISchematicSystem;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88014908;

public interface IBaritoneProvider {
   default IBaritone getBaritoneForMinecraft(Minecraft mc) {
      for (IBaritone baritone : this.getAllBaritones()) {
         if (Objects.equals(mc, baritone.getPlayerContext().getMc())) {
            return baritone;
         }
      }

      return null;
   }

   boolean destroyBaritone(IBaritone baritone);

   IWorldScanner getInstance3();

   default IBaritone getBaritoneForPlayer(C_57778754 player) {
      for (IBaritone baritone : this.getAllBaritones()) {
         if (Objects.equals(player, baritone.getPlayerContext().player())) {
            return baritone;
         }
      }

      return null;
   }

   ICommandSystem getInstance2();

   IBaritone getPrimaryBaritone();

   List<IBaritone> getAllBaritones();

   ISchematicSystem getInstance();

   default IBaritone getBaritoneForConnection(C_88014908 netHandlerPlayClient) {
      for (IBaritone baritone : this.getAllBaritones()) {
         C_57778754 player = baritone.getPlayerContext().player();
         if (player != null && player.f_92520382 == netHandlerPlayClient) {
            return baritone;
         }
      }

      return null;
   }

   IBaritone createBaritone(Minecraft mc);
}
