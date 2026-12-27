package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_91973056;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_91973056.class)
public abstract class EnderCrystalModelAdded extends C_91973056 {
   protected EnderCrystalModelAdded() {
      super(0.0F, false);
   }

   @Shadow private net.minecraft.unmapped.C_94760802 f_27049174;
   @Shadow private net.minecraft.unmapped.C_94760802 f_39469522;
   @Shadow private net.minecraft.unmapped.C_94760802 f_74164999;

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      C_37925375.m_55305366();
      C_37925375.m_77345436(2.0F, 2.0F, 2.0F);
      C_37925375.m_36201038(0.0F, -0.5F, 0.0F);
      if (this.f_39469522 != null) {
         this.f_39469522.m_71968273(f6);
      }

      C_37925375.m_51248307(f2, 0.0F, 1.0F, 0.0F);
      C_37925375.m_36201038(0.0F, 0.8F + f3, 0.0F);
      C_37925375.m_51248307(60.0F, 0.7071F, 0.0F, 0.7071F);
      this.f_74164999.m_71968273(f6);
      float f7 = 0.875F;
      C_37925375.m_77345436(f7, f7, f7);
      C_37925375.m_51248307(60.0F, 0.7071F, 0.0F, 0.7071F);
      C_37925375.m_51248307(f2, 0.0F, 1.0F, 0.0F);
      this.f_74164999.m_71968273(f6);
      C_37925375.m_77345436(f7, f7, f7);
      C_37925375.m_51248307(60.0F, 0.7071F, 0.0F, 0.7071F);
      C_37925375.m_51248307(f2, 0.0F, 1.0F, 0.0F);
      this.f_27049174.m_71968273(f6);
      C_37925375.m_23590488();
   }
}
