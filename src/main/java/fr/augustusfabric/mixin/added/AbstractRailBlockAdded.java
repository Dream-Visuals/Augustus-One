package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_02333628;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_02333628.C_21994671;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_02333628.class)
public abstract class AbstractRailBlockAdded extends C_02333628 {
   protected AbstractRailBlockAdded() {
      super(false);
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      C_15815210 blockState2 = ((WorldViewAdded)world).getBlockState2(n, n2, n3);
      C_21994671 enumRailDirection = blockState2.m_41958956() == this ? (C_21994671)blockState2.m_55588988(this.m_97788652()) : null;
      if (enumRailDirection != null && enumRailDirection.m_98920151()) {
         this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
      } else {
         this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
      }
   }

   public C_24654288 collisionRayTrace(C_64041439 world, int n, int n2, int n3, double d, double d2, double d3, double d4, double d5, double d6) {
      this.setBlockBoundsBasedOnState(world, n, n2, n3);
      return super.collisionRayTrace(world, n, n2, n3, d, d2, d3, d4, d5, d6);
   }

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      return null;
   }

   public boolean hasCollisionBox() {
      return false;
   }
}
