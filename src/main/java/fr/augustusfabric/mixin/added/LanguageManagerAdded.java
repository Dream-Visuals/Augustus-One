package fr.augustusfabric.mixin.added;

import java.util.Map;
import net.minecraft.unmapped.C_16953354;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_16953354.class)
public abstract class LanguageManagerAdded extends C_16953354 {
   protected LanguageManagerAdded() {
      super((net.minecraft.unmapped.C_97766904)null, (java.lang.String)null);
   }

   @Shadow private java.util.Map f_48133689;

   public Map getLanguageMap() {
      return this.f_48133689;
   }
}
