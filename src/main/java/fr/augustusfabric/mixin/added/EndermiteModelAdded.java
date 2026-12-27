package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_94189801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(C_94189801.class)
public abstract class EndermiteModelAdded extends C_94189801 {
   @Shadow @Final private net.minecraft.unmapped.C_94760802[] f_79314670;

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      this.m_42818616(f, f2, f3, f4, f5, f6, entity);

      for (int i = 0; i < this.f_79314670.length; i++) {
         this.f_79314670[i].m_71968273(f6);
      }
   }
}
