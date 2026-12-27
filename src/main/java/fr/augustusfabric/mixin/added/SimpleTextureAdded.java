package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_45915694;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_45915694.class)
public abstract class SimpleTextureAdded extends C_45915694 {
   protected SimpleTextureAdded() {
      super((net.minecraft.unmapped.C_22168528)null);
   }

   public boolean useResourceManager;
}
