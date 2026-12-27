package baritone.api.process;

import net.minecraft.unmapped.C_32594356;

public interface IFarmProcess extends IBaritoneProcess {
   default void farm(int n) {
      this.farm(n, null);
   }

   void farm(int n, C_32594356 value);

   default void farm() {
      this.farm(0, null);
   }
}
