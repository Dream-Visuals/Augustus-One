package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_35876374;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_35876374.class)
public abstract class GameEventS2CPacketAdded extends C_35876374 {
   @Shadow private float f_36740489;

   public float getValue() {
      return this.f_36740489;
   }
}
