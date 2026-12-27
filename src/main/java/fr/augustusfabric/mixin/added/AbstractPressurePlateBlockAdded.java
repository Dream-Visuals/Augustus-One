package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_45093357;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_45093357.class)
public abstract class AbstractPressurePlateBlockAdded extends C_45093357 {
   protected AbstractPressurePlateBlockAdded() {
      super((net.minecraft.unmapped.C_89604096)null);
   }

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      return null;
   }

   public boolean isPassable(C_46108969 world, int n, int n2, int n3) {
      return true;
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      this.m_40715274(((WorldViewAdded)world).getBlockState2(n, n2, n3));
   }
}
