package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_50075909;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_50075909.class)
public abstract class WolfModelAdded extends C_50075909 {
   @Shadow private net.minecraft.unmapped.C_94760802 f_04194031;
   @Shadow private net.minecraft.unmapped.C_94760802 f_87539939;

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      super.render(entity, f, f2, f3, f4, f5, f6, flag);
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      if (super.f_34563511) {
         float f7 = 2.0F;
         C_37925375.m_55305366();
         C_37925375.m_36201038(0.0F, 5.0F * f6, 2.0F * f6);
         this.f_22432681.m_33949595(f6);
         C_37925375.m_23590488();
         C_37925375.m_55305366();
         C_37925375.m_77345436(1.0F / f7, 1.0F / f7, 1.0F / f7);
         C_37925375.m_36201038(0.0F, 24.0F * f6, 0.0F);
         this.f_00029347.m_71968273(f6);
         this.f_48947733.m_71968273(f6);
         this.f_89470730.m_71968273(f6);
         this.f_98362200.m_71968273(f6);
         this.f_67747257.m_71968273(f6);
         this.f_04194031.m_33949595(f6);
         this.f_87539939.m_71968273(f6);
         C_37925375.m_23590488();
      } else {
         this.f_22432681.m_33949595(f6);
         this.f_00029347.m_71968273(f6);
         this.f_48947733.m_71968273(f6);
         this.f_89470730.m_71968273(f6);
         this.f_98362200.m_71968273(f6);
         this.f_67747257.m_71968273(f6);
         this.f_04194031.m_33949595(f6);
         this.f_87539939.m_71968273(f6);
      }
   }
}
