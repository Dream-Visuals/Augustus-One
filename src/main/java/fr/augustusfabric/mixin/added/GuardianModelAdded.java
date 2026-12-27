package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_40583089;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_40583089.class)
public abstract class GuardianModelAdded extends C_40583089 {
   @Shadow private net.minecraft.unmapped.C_94760802 f_43933716;

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      this.f_43933716.m_71968273(f6);
   }
}
