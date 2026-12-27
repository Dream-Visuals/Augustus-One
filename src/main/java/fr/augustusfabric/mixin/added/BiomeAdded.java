package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_28105876;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_28105876.class)
public abstract class BiomeAdded extends C_28105876 {
   protected BiomeAdded() {
      super((int)0);
   }

   public boolean canSpawnLightningBolt() {
      return this.m_46183110() ? false : this.f_82006901;
   }
}
