package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_82280655;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_82280655.class)
public abstract class HumanoidModelAdded extends C_82280655 {
   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      C_37925375.m_55305366();
      if (super.f_34563511) {
         float f7 = 2.0F;
         C_37925375.m_77345436(1.5F / f7, 1.5F / f7, 1.5F / f7);
         C_37925375.m_36201038(0.0F, 16.0F * f6, 0.0F);
         this.f_82157217.m_71968273(f6);
         C_37925375.m_23590488();
         C_37925375.m_55305366();
         C_37925375.m_77345436(1.0F / f7, 1.0F / f7, 1.0F / f7);
         C_37925375.m_36201038(0.0F, 24.0F * f6, 0.0F);
         this.f_07735729.m_71968273(f6);
         this.f_05228680.m_71968273(f6);
         this.f_24290848.m_71968273(f6);
         this.f_61082756.m_71968273(f6);
         this.f_06162269.m_71968273(f6);
         if (flag) {
            this.f_30250628.m_71968273(f6);
         }
      } else {
         if (entity.m_40164672()) {
            C_37925375.m_36201038(0.0F, 0.2F, 0.0F);
         }

         this.f_82157217.m_71968273(f6);
         this.f_07735729.m_71968273(f6);
         this.f_05228680.m_71968273(f6);
         this.f_24290848.m_71968273(f6);
         this.f_61082756.m_71968273(f6);
         this.f_06162269.m_71968273(f6);
         if (flag) {
            this.f_30250628.m_71968273(f6);
         }
      }

      C_37925375.m_23590488();
   }
}
