package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_38402904;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_38402904.class)
public abstract class OcelotModelAdded extends C_38402904 {
   @Shadow private net.minecraft.unmapped.C_94760802 f_04798562;
   @Shadow private net.minecraft.unmapped.C_94760802 f_07482077;
   @Shadow private net.minecraft.unmapped.C_94760802 f_22302537;
   @Shadow private net.minecraft.unmapped.C_94760802 f_47933717;
   @Shadow private net.minecraft.unmapped.C_94760802 f_64624535;
   @Shadow private net.minecraft.unmapped.C_94760802 f_66331689;
   @Shadow private net.minecraft.unmapped.C_94760802 f_73799641;
   @Shadow private net.minecraft.unmapped.C_94760802 f_97122339;

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      if (super.f_34563511) {
         float f7 = 2.0F;
         C_37925375.m_55305366();
         C_37925375.m_77345436(1.5F / f7, 1.5F / f7, 1.5F / f7);
         C_37925375.m_36201038(0.0F, 10.0F * f6, 4.0F * f6);
         this.f_97122339.m_71968273(f6);
         C_37925375.m_23590488();
         C_37925375.m_55305366();
         C_37925375.m_77345436(1.0F / f7, 1.0F / f7, 1.0F / f7);
         C_37925375.m_36201038(0.0F, 24.0F * f6, 0.0F);
         this.f_64624535.m_71968273(f6);
         this.f_47933717.m_71968273(f6);
         this.f_22302537.m_71968273(f6);
         this.f_07482077.m_71968273(f6);
         this.f_04798562.m_71968273(f6);
         this.f_73799641.m_71968273(f6);
         this.f_66331689.m_71968273(f6);
         C_37925375.m_23590488();
      } else {
         this.f_97122339.m_71968273(f6);
         this.f_64624535.m_71968273(f6);
         this.f_73799641.m_71968273(f6);
         this.f_66331689.m_71968273(f6);
         this.f_47933717.m_71968273(f6);
         this.f_22302537.m_71968273(f6);
         this.f_07482077.m_71968273(f6);
         this.f_04798562.m_71968273(f6);
      }
   }
}
