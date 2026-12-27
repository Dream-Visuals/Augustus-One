package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_62858513;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_62858513.class)
public abstract class WorldChunkS2CPacketAdded extends C_62858513 {
   @Shadow private boolean f_32147480;

   public boolean isFullChunk() {
      return this.f_32147480;
   }
}
