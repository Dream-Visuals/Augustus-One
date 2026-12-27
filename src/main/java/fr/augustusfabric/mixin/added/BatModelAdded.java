package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_07285884;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_07285884.class)
public abstract class BatModelAdded extends C_07285884 {
   @Shadow private net.minecraft.unmapped.C_94760802 f_41218183;
   @Shadow private net.minecraft.unmapped.C_94760802 f_98664702;

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      this.f_41218183.m_71968273(f6);
      this.f_98664702.m_71968273(f6);
   }
}
