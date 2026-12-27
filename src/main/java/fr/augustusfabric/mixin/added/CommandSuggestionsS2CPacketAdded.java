package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_24802826;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_24802826.class)
public abstract class CommandSuggestionsS2CPacketAdded extends C_24802826 {
   @Shadow private java.lang.String[] f_19465031;

   public String[] getMatches() {
      return this.f_19465031;
   }
}
