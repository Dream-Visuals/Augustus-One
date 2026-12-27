package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_91866036;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_91866036.class)
public abstract class SnowGolemModelAdded extends C_91866036 {
   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      this.f_72881108.m_71968273(f6);
      this.f_72928363.m_71968273(f6);
      this.f_42713915.m_71968273(f6);
      this.f_67330327.m_71968273(f6);
      this.f_31103732.m_71968273(f6);
   }
}
