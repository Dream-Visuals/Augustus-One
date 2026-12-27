package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_94816707;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_94816707.class)
public abstract class PlayerInteractEntityC2SPacketAdded extends C_94816707 {
   @Shadow private int f_95979741;

   public int getEntityId() {
      return this.f_95979741;
   }
}
