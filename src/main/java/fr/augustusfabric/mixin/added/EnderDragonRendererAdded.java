package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_57049179;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_83946278;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(C_57049179.class)
public abstract class EnderDragonRendererAdded extends C_57049179 {
   @Shadow @Final private static net.minecraft.unmapped.C_22168528 f_04529272;
   protected EnderDragonRendererAdded() {
      super((net.minecraft.unmapped.C_32232284)null);
   }

   public void renderModel2(C_83946278 entityDragon, float f, float f2, float f3, float f4, float f5, float f6, boolean flag, boolean flag2) {
      if (entityDragon.f_21677131 > 0) {
         float f7 = entityDragon.f_21677131 / 200.0F;
         C_37925375.m_85656715(515);
         C_37925375.m_65692258();
         C_37925375.m_65380947(516, f7);
         this.m_60765443(f_04529272);
         super.f_16171538.render(entityDragon, f, f2, f3, f4, f5, f6, true);
         C_37925375.m_65380947(516, 0.1F);
         C_37925375.m_85656715(514);
      }

      this.m_62969686(entityDragon);
      super.f_16171538.render(entityDragon, f, f2, f3, f4, f5, f6, true);
      if (entityDragon.f_51635995 > 0) {
         C_37925375.m_85656715(514);
         C_37925375.m_52015173();
         C_37925375.m_94088189();
         C_37925375.m_12614319(770, 771);
         C_37925375.m_64365553(1.0F, 0.0F, 0.0F, 0.5F);
         super.f_16171538.render(entityDragon, f, f2, f3, f4, f5, f6, true);
         C_37925375.m_33736929();
         C_37925375.m_72824863();
         C_37925375.m_85656715(515);
      }
   }

   public void renderModel(C_74425583 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag, boolean flag2) {
      this.renderModel2((C_83946278)entity, f, f2, f3, f4, f5, f6, flag, flag2);
   }
}
