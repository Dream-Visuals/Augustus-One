package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_43616774;
import net.minecraft.unmapped.C_53060402;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_53060402.class)
public abstract class BeaconMenuAdded extends C_53060402 {
   protected BeaconMenuAdded() {
      super((net.minecraft.unmapped.C_43616774)null, (net.minecraft.unmapped.C_43616774)null);
   }

   @Shadow private net.minecraft.unmapped.C_43616774 f_41238843;

   public C_43616774 getTileBeacon() {
      return this.f_41238843;
   }
}
