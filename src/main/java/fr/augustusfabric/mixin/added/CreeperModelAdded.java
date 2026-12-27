package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_28718426;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_28718426.class)
public abstract class CreeperModelAdded extends C_28718426 {
   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      this.f_37205668.m_71968273(f6);
      this.f_82617152.m_71968273(f6);
      this.f_34498611.m_71968273(f6);
      this.f_97264106.m_71968273(f6);
      this.f_47604392.m_71968273(f6);
      this.f_76346864.m_71968273(f6);
   }
}
