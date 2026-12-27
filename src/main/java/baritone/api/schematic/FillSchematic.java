package baritone.api.schematic;

import baritone.api.utils.BlockOptionalMeta;
import java.util.List;
import net.minecraft.block.state.BlockState;

public class FillSchematic extends AbstractSchematic {
   private final BlockOptionalMeta bom;

   public FillSchematic(int n, int n2, int n3, BlockState state) {
      this(n, n2, n3, new BlockOptionalMeta(state.getBlock(), state.getBlock().getMetadataFromState(state)));
   }

   public BlockOptionalMeta getBom() {
      return this.bom;
   }

   @Override
   public BlockState desiredState(int n, int n2, int n3, BlockState state, List list) {
      if (this.bom.matches3(state)) {
         return state;
      }

      for (BlockState state2 : (Iterable<BlockState>)(Iterable)list) {
         if (this.bom.matches3(state2)) {
            return state2;
         }
      }

      return this.bom.getAnyBlockState();
   }

   public FillSchematic(int n, int n2, int n3, BlockOptionalMeta blockOptionalMeta) {
      super(n, n2, n3);
      this.bom = blockOptionalMeta;
   }
}
