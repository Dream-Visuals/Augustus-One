package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.RenderChunkStatics;
import java.util.BitSet;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_78125257;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_78125257.class)
public abstract class CompiledChunkAdded extends C_78125257 {
   public BitSet[] animatedSprites;

   public void setAnimatedSprites(C_77523700 enumWorldBlockLayer, BitSet bitSet) {
      this.animatedSprites[enumWorldBlockLayer.ordinal()] = bitSet;
   }

   @Inject(method = "<init>()V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(CallbackInfo ci) {
      this.animatedSprites = new BitSet[RenderChunkStatics.ENUM_WORLD_BLOCK_LAYERS.length];
   }
}
