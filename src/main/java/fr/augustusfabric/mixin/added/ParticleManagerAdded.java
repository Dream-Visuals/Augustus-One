package fr.augustusfabric.mixin.added;

import fr.augustusfabric.compat.Ctors;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53395757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_16190149.class)
public abstract class ParticleManagerAdded extends C_16190149 {
   protected ParticleManagerAdded() {
      super((net.minecraft.unmapped.C_64041439)null, (net.minecraft.unmapped.C_82920792)null);
   }

   @Shadow private java.util.List f_67293148;

   public void emitParticleAtEntity(C_42232651 entity, C_53395757 enumParticleTypes, float f) {
      this.f_67293148.add(Ctors.new_EmitterParticle(this.f_79662056, entity, enumParticleTypes, f));
   }
}
