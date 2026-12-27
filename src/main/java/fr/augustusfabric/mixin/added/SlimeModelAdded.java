package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_71122779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_71122779.class)
public abstract class SlimeModelAdded extends C_71122779 {
   protected SlimeModelAdded() {
      super((int)0);
   }

   @Shadow private net.minecraft.unmapped.C_94760802 f_75050199;
   @Shadow private net.minecraft.unmapped.C_94760802 f_80569165;
   @Shadow private net.minecraft.unmapped.C_94760802 f_89480109;
   @Shadow private net.minecraft.unmapped.C_94760802 f_98191891;

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      this.f_89480109.m_71968273(f6);
      if (this.f_80569165 != null) {
         this.f_80569165.m_71968273(f6);
         this.f_98191891.m_71968273(f6);
         this.f_75050199.m_71968273(f6);
      }
   }
}
