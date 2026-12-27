package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_29769638;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_29769638.class)
public abstract class RabbitModelAdded extends C_29769638 {
   @Shadow private net.minecraft.unmapped.C_94760802 f_03174180;
   @Shadow private net.minecraft.unmapped.C_94760802 f_07678763;
   @Shadow private net.minecraft.unmapped.C_94760802 f_09697048;
   @Shadow private net.minecraft.unmapped.C_94760802 f_12774527;
   @Shadow private net.minecraft.unmapped.C_94760802 f_14117086;
   @Shadow private net.minecraft.unmapped.C_94760802 f_38878467;
   @Shadow private net.minecraft.unmapped.C_94760802 f_40299551;
   @Shadow private net.minecraft.unmapped.C_94760802 f_52357249;
   @Shadow private net.minecraft.unmapped.C_94760802 f_68536889;
   @Shadow private net.minecraft.unmapped.C_94760802 f_79570917;
   @Shadow private net.minecraft.unmapped.C_94760802 f_90216357;
   @Shadow private net.minecraft.unmapped.C_94760802 f_97544739;

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      if (super.f_34563511) {
         float f7 = 2.0F;
         C_37925375.m_55305366();
         C_37925375.m_36201038(0.0F, 5.0F * f6, 2.0F * f6);
         this.f_03174180.m_71968273(f6);
         this.f_14117086.m_71968273(f6);
         this.f_38878467.m_71968273(f6);
         this.f_09697048.m_71968273(f6);
         C_37925375.m_23590488();
         C_37925375.m_55305366();
         C_37925375.m_77345436(1.0F / f7, 1.0F / f7, 1.0F / f7);
         C_37925375.m_36201038(0.0F, 24.0F * f6, 0.0F);
         this.f_97544739.m_71968273(f6);
         this.f_40299551.m_71968273(f6);
         this.f_90216357.m_71968273(f6);
         this.f_52357249.m_71968273(f6);
         this.f_12774527.m_71968273(f6);
         this.f_68536889.m_71968273(f6);
         this.f_07678763.m_71968273(f6);
         this.f_79570917.m_71968273(f6);
         C_37925375.m_23590488();
      } else {
         this.f_97544739.m_71968273(f6);
         this.f_40299551.m_71968273(f6);
         this.f_90216357.m_71968273(f6);
         this.f_52357249.m_71968273(f6);
         this.f_12774527.m_71968273(f6);
         this.f_68536889.m_71968273(f6);
         this.f_07678763.m_71968273(f6);
         this.f_03174180.m_71968273(f6);
         this.f_38878467.m_71968273(f6);
         this.f_14117086.m_71968273(f6);
         this.f_79570917.m_71968273(f6);
         this.f_09697048.m_71968273(f6);
      }
   }
}
