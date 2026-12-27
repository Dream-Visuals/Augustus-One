package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_94906307;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_94906307.class)
public abstract class QuadrupedModelAdded extends C_94906307 {
   protected QuadrupedModelAdded() {
      super((int)0, 0.0F);
   }

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      if (super.f_34563511) {
         float f7 = 2.0F;
         C_37925375.m_55305366();
         C_37925375.m_36201038(0.0F, this.f_74476601 * f6, this.f_43211908 * f6);
         this.f_03720701.m_71968273(f6);
         C_37925375.m_23590488();
         C_37925375.m_55305366();
         C_37925375.m_77345436(1.0F / f7, 1.0F / f7, 1.0F / f7);
         C_37925375.m_36201038(0.0F, 24.0F * f6, 0.0F);
         this.f_88048003.m_71968273(f6);
         this.f_96720807.m_71968273(f6);
         this.f_33094666.m_71968273(f6);
         this.f_12269896.m_71968273(f6);
         this.f_63949087.m_71968273(f6);
         C_37925375.m_23590488();
      } else {
         this.f_03720701.m_71968273(f6);
         this.f_88048003.m_71968273(f6);
         this.f_96720807.m_71968273(f6);
         this.f_33094666.m_71968273(f6);
         this.f_12269896.m_71968273(f6);
         this.f_63949087.m_71968273(f6);
      }
   }
}
