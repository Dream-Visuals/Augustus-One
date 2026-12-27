package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_24508717;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_24508717.class)
public abstract class BlazeModelAdded extends C_24508717 {
   @Shadow private net.minecraft.unmapped.C_94760802 f_09026347;
   @Shadow private net.minecraft.unmapped.C_94760802[] f_31054235;

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);
      this.f_09026347.m_71968273(f6);

      for (int i = 0; i < this.f_31054235.length; i++) {
         this.f_31054235[i].m_71968273(f6);
      }
   }
}
