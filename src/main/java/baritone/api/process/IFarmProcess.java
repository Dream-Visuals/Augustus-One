package baritone.api.process;

import net.minecraft.util.math.BlockPos;

public interface IFarmProcess extends IBaritoneProcess {
   default void farm(int n) {
      this.farm(n, null);
   }

   void farm(int var1, BlockPos var2);

   default void farm() {
      this.farm(0, null);
   }
}
