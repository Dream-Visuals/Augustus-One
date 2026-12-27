package baritone.utils.pathing;

import net.minecraft.world.border.WorldBorder;

public class BetterWorldBorder {
   private final double minX;
   private final double maxX;
   private final double minZ;
   private final double maxZ;

   public boolean entirelyContains(int n, int n2) {
      return n + 1 > this.minX && n < this.maxX && n2 + 1 > this.minZ && n2 < this.maxZ;
   }

   public BetterWorldBorder(WorldBorder worldBorder) {
      this.minX = worldBorder.getMinX();
      this.maxX = worldBorder.getMaxX();
      this.minZ = worldBorder.getMinZ();
      this.maxZ = worldBorder.getMaxZ();
   }

   public boolean canPlaceAt(int n, int n2) {
      return n > this.minX && n + 1 < this.maxX && n2 > this.minZ && n2 + 1 < this.maxZ;
   }
}
