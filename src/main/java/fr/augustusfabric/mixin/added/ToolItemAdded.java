package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_53672520;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_53672520.class)
public abstract class ToolItemAdded extends C_53672520 {
   protected ToolItemAdded() {
      super(0.0F, (net.minecraft.unmapped.C_98888256.C_74597326)null, (java.util.Set)null);
   }

   @Shadow private float f_89959911;

   public float getDamageVsEntity() {
      return this.f_89959911;
   }
}
