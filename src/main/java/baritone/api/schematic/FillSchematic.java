package baritone.api.schematic;

import baritone.api.utils.BlockOptionalMeta;
import java.util.List;
import net.minecraft.unmapped.C_15815210;

public class FillSchematic extends AbstractSchematic {
   private final BlockOptionalMeta bom;

   public FillSchematic(int n, int n2, int n3, C_15815210 state) {
      this(n, n2, n3, new BlockOptionalMeta(state.m_41958956(), state.m_41958956().m_14593609(state)));
   }

   public BlockOptionalMeta getBom() {
      return this.bom;
   }

   @Override
   public C_15815210 desiredState(int n, int n2, int n3, C_15815210 state, List<C_15815210> list) {
      if (this.bom.matches3(state)) {
         return state;
      } else {
         for (C_15815210 state2 : list) {
            if (this.bom.matches3(state2)) {
               return state2;
            }
         }

         return this.bom.getAnyBlockState();
      }
   }

   public FillSchematic(int n, int n2, int n3, BlockOptionalMeta blockOptionalMeta) {
      super(n, n2, n3);
      this.bom = blockOptionalMeta;
   }
}
