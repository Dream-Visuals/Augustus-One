package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_06196994;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_06196994.class)
public abstract class RenderTargetAdded extends C_06196994 {
   protected RenderTargetAdded() {
      super((int)0, (int)0, false);
   }

   public void resizeFramebuffer(int n, int n2) {
      this.m_31065883();
      this.m_70812120(n, n2);
   }
}
