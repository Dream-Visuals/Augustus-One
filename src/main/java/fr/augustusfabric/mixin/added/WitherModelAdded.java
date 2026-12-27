package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_94688224;
import net.minecraft.unmapped.C_94760802;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_94688224.class)
public abstract class WitherModelAdded extends C_94688224 {
   protected WitherModelAdded() {
      super(0.0F);
   }

   @Shadow private net.minecraft.unmapped.C_94760802[] f_41067532;
   @Shadow private net.minecraft.unmapped.C_94760802[] f_55628340;

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);

      for (C_94760802 modelRenderer : this.f_41067532) {
         modelRenderer.m_71968273(f6);
      }

      for (C_94760802 modelRenderer2 : this.f_55628340) {
         modelRenderer2.m_71968273(f6);
      }
   }
}
