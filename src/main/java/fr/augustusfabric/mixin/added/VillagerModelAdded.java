package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45792724;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_45792724.class)
public abstract class VillagerModelAdded extends C_45792724 {
   protected VillagerModelAdded() {
      super(0.0F);
   }

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      this.f_79536173.m_71968273(f6);
      this.f_85306552.m_71968273(f6);
      this.f_22706836.m_71968273(f6);
      this.f_43233860.m_71968273(f6);
      this.f_07694132.m_71968273(f6);
   }
}
