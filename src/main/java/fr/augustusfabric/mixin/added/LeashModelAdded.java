package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_81647458;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_81647458.class)
public abstract class LeashModelAdded extends C_81647458 {
   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      this.f_34113108.m_71968273(f6);
   }
}
