package baritone.utils.pathing;

import net.minecraft.unmapped.C_28680650;

public class BetterWorldBorder {
   private final double minX;
   private final double maxX;
   private final double minZ;
   private final double maxZ;

   public boolean entirelyContains(int n, int n2) {
      return n + 1 > this.minX && n < this.maxX && n2 + 1 > this.minZ && n2 < this.maxZ;
   }

   public BetterWorldBorder(C_28680650 worldBorder) {
      this.minX = worldBorder.m_73344432();
      this.maxX = worldBorder.m_74577425();
      this.minZ = worldBorder.m_74339605();
      this.maxZ = worldBorder.m_97514039();
   }

   public boolean canPlaceAt(int n, int n2) {
      return n > this.minX && n + 1 < this.maxX && n2 > this.minZ && n2 + 1 < this.maxZ;
   }
}
