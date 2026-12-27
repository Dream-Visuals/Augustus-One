package fr.augustusfabric.mixin.added;

import java.util.BitSet;
import net.minecraft.unmapped.C_77523700;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "net.minecraft.client.renderer.chunk.CompiledChunk$DefaultCompiledChunk")
public abstract class CompiledChunk_DefaultCompiledChunkAdded {
   public void setAnimatedSprites(C_77523700 enumWorldBlockLayer, BitSet bitSet) {
      throw new UnsupportedOperationException();
   }
}
