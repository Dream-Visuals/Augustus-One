package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_71285876;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_71285876.class)
public abstract class SilverfishModelAdded extends C_71285876 {
   @Shadow private net.minecraft.unmapped.C_94760802[] f_24784939;
   @Shadow private net.minecraft.unmapped.C_94760802[] f_32710496;

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);

      for (int i = 0; i < this.f_32710496.length; i++) {
         this.f_32710496[i].m_71968273(f6);
      }

      for (int j = 0; j < this.f_24784939.length; j++) {
         this.f_24784939[j].m_71968273(f6);
      }
   }
}
