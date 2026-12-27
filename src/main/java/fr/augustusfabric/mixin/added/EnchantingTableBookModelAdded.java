package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_24722861;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_24722861.class)
public abstract class EnchantingTableBookModelAdded extends C_24722861 {
   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      this.f_55505313.m_71968273(f6);
      this.f_24020898.m_71968273(f6);
      this.f_58128706.m_71968273(f6);
      this.f_47326021.m_71968273(f6);
      this.f_00281753.m_71968273(f6);
      this.f_20441977.m_71968273(f6);
      this.f_88766635.m_71968273(f6);
   }
}
