package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_32594356;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_32594356.class)
public abstract class BlockPosAdded extends C_32594356 {
   protected BlockPosAdded() {
      super((net.minecraft.unmapped.C_42232651)null);
   }

   public boolean equalsPos(C_32594356 pos) {
      return this.m_32364273() == pos.m_32364273() && this.m_62825721() == pos.m_62825721() && this.m_23514936() == pos.m_23514936();
   }

   public boolean equalsXZ(C_32594356 pos) {
      return this.m_32364273() == pos.m_32364273() && this.m_23514936() == pos.m_23514936();
   }
}
