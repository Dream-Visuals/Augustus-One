package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_90851635;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_90851635.class)
public abstract class MinecartModelAdded extends C_90851635 {
   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.f_36436643[5].f_84162593 = 4.0F - f3;

      for (int i = 0; i < 6; i++) {
         this.f_36436643[i].m_71968273(f6);
      }
   }
}
