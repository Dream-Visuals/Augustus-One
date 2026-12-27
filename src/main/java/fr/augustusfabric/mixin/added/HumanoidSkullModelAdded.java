package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_37269997;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(C_37269997.class)
public abstract class HumanoidSkullModelAdded extends C_37269997 {
   @Shadow @Final private net.minecraft.unmapped.C_94760802 f_01897864;

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      super.render(entity, f, f2, f3, f4, f5, f6, flag);
      this.f_01897864.m_71968273(f6);
   }
}
