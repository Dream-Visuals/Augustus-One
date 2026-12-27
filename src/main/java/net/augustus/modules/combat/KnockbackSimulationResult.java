package net.augustus.modules.combat;

import net.minecraft.util.math.Vec3d;

public final class KnockbackSimulationResult {
   public final boolean fallsOffEdge;
   public final Vec3d endPosition;
   public final double dropScore;

   public KnockbackSimulationResult(boolean flag, Vec3d vec, double d) {
      this.fallsOffEdge = flag;
      this.endPosition = vec;
      this.dropScore = d;
   }
}
