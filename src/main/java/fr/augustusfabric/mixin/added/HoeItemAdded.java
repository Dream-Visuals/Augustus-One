package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_50960081;
import net.minecraft.unmapped.C_98888256.C_74597326;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_50960081.class)
public abstract class HoeItemAdded extends C_50960081 {
   protected HoeItemAdded() {
      super((net.minecraft.unmapped.C_98888256.C_74597326)null);
   }

   public C_74597326 getTheToolMaterial() {
      return this.f_90505805;
   }
}
