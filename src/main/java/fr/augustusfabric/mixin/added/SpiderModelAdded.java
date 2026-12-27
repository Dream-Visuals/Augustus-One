package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43033811;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_43033811.class)
public abstract class SpiderModelAdded extends C_43033811 {
   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      this.f_72542876.m_71968273(f6);
      this.f_59008884.m_71968273(f6);
      this.f_88586628.m_71968273(f6);
      this.f_93235280.m_71968273(f6);
      this.f_74429816.m_71968273(f6);
      this.f_79249615.m_71968273(f6);
      this.f_18102451.m_71968273(f6);
      this.f_37840391.m_71968273(f6);
      this.f_88256000.m_71968273(f6);
      this.f_03150045.m_71968273(f6);
      this.f_82641680.m_71968273(f6);
   }
}
