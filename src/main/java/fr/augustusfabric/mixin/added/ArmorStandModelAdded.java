package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42875126;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_42875126.class)
public abstract class ArmorStandModelAdded extends C_42875126 {
   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      super.render(entity, f, f2, f3, f4, f5, f6, flag);
      C_37925375.m_55305366();
      if (super.f_34563511) {
         float f7 = 2.0F;
         C_37925375.m_77345436(1.0F / f7, 1.0F / f7, 1.0F / f7);
         C_37925375.m_36201038(0.0F, 24.0F * f6, 0.0F);
         this.f_38815735.m_71968273(f6);
         this.f_57286129.m_71968273(f6);
         this.f_62358443.m_71968273(f6);
         this.f_54682234.m_71968273(f6);
      } else {
         if (entity.m_40164672()) {
            C_37925375.m_36201038(0.0F, 0.2F, 0.0F);
         }

         this.f_38815735.m_71968273(f6);
         this.f_57286129.m_71968273(f6);
         this.f_62358443.m_71968273(f6);
         this.f_54682234.m_71968273(f6);
      }

      C_37925375.m_23590488();
   }
}
