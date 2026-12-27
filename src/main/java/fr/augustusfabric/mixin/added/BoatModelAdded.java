package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_10243778;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_10243778.class)
public abstract class BoatModelAdded extends C_10243778 {
   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      for (int i = 0; i < 5; i++) {
         this.f_63499946[i].m_71968273(f6);
      }
   }
}
