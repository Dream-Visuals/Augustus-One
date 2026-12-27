package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_11961040;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_11961040.class)
public abstract class IronGolemModelAdded extends C_11961040 {
   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      this.f_93753543.m_71968273(f6);
      this.f_66103749.m_71968273(f6);
      this.f_41319694.m_71968273(f6);
      this.f_56045802.m_71968273(f6);
      this.f_22887591.m_71968273(f6);
      this.f_55787605.m_71968273(f6);
   }
}
