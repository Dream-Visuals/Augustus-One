package baritone.api.event.events;

import net.minecraft.unmapped.C_32594356;

public final class BlockInteractEvent {
   private final C_32594356 pos;
   private final BlockInteractEvent.Type type;

   public final C_32594356 getPos() {
      return this.pos;
   }

   public BlockInteractEvent(C_32594356 pos2, BlockInteractEvent.Type type2) {
      this.pos = pos2;
      this.type = type2;
   }

   public final BlockInteractEvent.Type getType() {
      return this.type;
   }

   public static enum Type {
      START_BREAK,
      USE;
   }
}
