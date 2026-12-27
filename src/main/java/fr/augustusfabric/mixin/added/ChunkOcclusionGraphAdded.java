package fr.augustusfabric.mixin.added;

import net.augustus.modules.render.XRay;
import net.minecraft.unmapped.C_17262725;
import net.minecraft.unmapped.C_32594356;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(C_17262725.class)
public abstract class ChunkOcclusionGraphAdded extends C_17262725 {
   @Shadow @Final private java.util.BitSet f_59236195;
   @Shadow private int f_76015703;

   @Shadow private static int m_32679871(net.minecraft.unmapped.C_32594356 value) {
      throw new UnsupportedOperationException();
   }

   public void setOpaqueCube(C_32594356 pos) {
      if (!XRay.enabled) {
         this.f_59236195.set(m_32679871(pos), true);
         this.f_76015703--;
      }
   }
}
