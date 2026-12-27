package baritone.api.process;

import baritone.api.utils.BlockOptionalMeta;
import net.minecraft.unmapped.C_81592558;

public interface IGetToBlockProcess extends IBaritoneProcess {
   void getToBlock(BlockOptionalMeta blockOptionalMeta);

   boolean blacklistClosest();

   default void getToBlock2(C_81592558 block) {
      this.getToBlock(new BlockOptionalMeta(block));
   }
}
