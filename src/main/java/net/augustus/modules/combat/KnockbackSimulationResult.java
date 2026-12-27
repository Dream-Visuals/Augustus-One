package net.augustus.modules.combat;

import net.minecraft.unmapped.C_94584382;

public final class KnockbackSimulationResult {
   public final boolean fallsOffEdge;
   public final C_94584382 endPosition;
   public final double dropScore;

   public KnockbackSimulationResult(boolean flag, C_94584382 vec, double d) {
      this.fallsOffEdge = flag;
      this.endPosition = vec;
      this.dropScore = d;
   }
}
