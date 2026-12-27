package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_91543234;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_91543234.class)
public abstract class ServerListEntryAdded extends C_91543234 {
   protected ServerListEntryAdded() {
      super((java.lang.String)null, (java.lang.String)null, false);
   }

   @Shadow private boolean f_19255880;

   public boolean isLanServer() {
      return this.f_19255880;
   }
}
