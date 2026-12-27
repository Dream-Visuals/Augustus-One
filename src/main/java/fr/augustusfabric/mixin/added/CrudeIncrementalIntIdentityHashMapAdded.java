package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_53094504;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(C_53094504.class)
public abstract class CrudeIncrementalIntIdentityHashMapAdded extends C_53094504 {
   @Shadow @Final private java.util.IdentityHashMap f_29800171;

   public int size() {
      return this.f_29800171.size();
   }
}
