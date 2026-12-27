package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_23244556;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_94760802;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_23244556.class)
public abstract class GhastModelAdded extends C_23244556 {
   @Shadow private net.minecraft.unmapped.C_94760802 f_15084289;
   @Shadow private net.minecraft.unmapped.C_94760802[] f_97241515;

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      C_37925375.m_55305366();
      C_37925375.m_36201038(0.0F, 0.6F, 0.0F);
      this.f_15084289.m_71968273(f6);

      for (C_94760802 modelRenderer : this.f_97241515) {
         modelRenderer.m_71968273(f6);
      }

      C_37925375.m_23590488();
   }
}
