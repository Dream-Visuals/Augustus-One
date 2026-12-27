package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_91485856;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_91485856.class)
public abstract class ChickenModelAdded extends C_91485856 {
   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      if (super.f_34563511) {
         float f7 = 2.0F;
         C_37925375.m_55305366();
         C_37925375.m_36201038(0.0F, 5.0F * f6, 2.0F * f6);
         this.f_15815241.m_71968273(f6);
         this.f_77123232.m_71968273(f6);
         this.f_57728916.m_71968273(f6);
         C_37925375.m_23590488();
         C_37925375.m_55305366();
         C_37925375.m_77345436(1.0F / f7, 1.0F / f7, 1.0F / f7);
         C_37925375.m_36201038(0.0F, 24.0F * f6, 0.0F);
         this.f_30562250.m_71968273(f6);
         this.f_76841278.m_71968273(f6);
         this.f_61130563.m_71968273(f6);
         this.f_99018466.m_71968273(f6);
         this.f_45472531.m_71968273(f6);
         C_37925375.m_23590488();
      } else {
         this.f_15815241.m_71968273(f6);
         this.f_77123232.m_71968273(f6);
         this.f_57728916.m_71968273(f6);
         this.f_30562250.m_71968273(f6);
         this.f_76841278.m_71968273(f6);
         this.f_61130563.m_71968273(f6);
         this.f_99018466.m_71968273(f6);
         this.f_45472531.m_71968273(f6);
      }
   }
}
