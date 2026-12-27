package fr.augustusfabric.mixin.added;

import net.augustus.ClientManagers;
import net.augustus.render.ObjModelLoader;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_06682593.class)
public abstract class PlayerModelAdded extends C_06682593 {
   protected PlayerModelAdded() {
      super(0.0F, false);
   }

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      if (ClientManagers.moduleManager.modelRenderer.shouldRenderCustomModel(entity)) {
         C_37925375.m_55305366();
         C_37925375.m_36201038(0.0F, 1.5F, 0.0F);
         C_37925375.m_51248307(180.0F, 1.0F, 0.0F, 0.0F);
         C_37925375.m_72824863();
         C_37925375.m_65692258();
         ObjModelLoader.renderModel();
         C_37925375.m_23590488();
      } else {
         super.render(entity, f, f2, f3, f4, f5, f6, flag);
         if (flag) {
            C_37925375.m_55305366();
            if (super.f_34563511) {
               float f7 = 2.0F;
               C_37925375.m_77345436(1.0F / f7, 1.0F / f7, 1.0F / f7);
               C_37925375.m_36201038(0.0F, 24.0F * f6, 0.0F);
               this.f_35872832.m_71968273(f6);
               this.f_41496863.m_71968273(f6);
               this.f_22594474.m_71968273(f6);
               this.f_44236273.m_71968273(f6);
               this.f_08571954.m_71968273(f6);
            } else {
               if (entity.m_40164672()) {
                  C_37925375.m_36201038(0.0F, 0.2F, 0.0F);
               }

               this.f_35872832.m_71968273(f6);
               this.f_41496863.m_71968273(f6);
               this.f_22594474.m_71968273(f6);
               this.f_44236273.m_71968273(f6);
               this.f_08571954.m_71968273(f6);
            }

            C_37925375.m_23590488();
         }
      }
   }
}
