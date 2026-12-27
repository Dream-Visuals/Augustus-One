package fr.augustusfabric.mixin.added;

import java.util.BitSet;
import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_93396801.class)
public abstract class BufferBuilderAdded extends C_93396801 {
   protected BufferBuilderAdded() {
      super((int)0);
   }

   @Shadow private boolean f_34953432;

   public BitSet animatedSprites;
   public C_77523700 blockLayer;
   public C_74688326 quadSprite;
   public C_74688326[] quadSprites;
   public C_74688326[] quadSpritesPrev;

   public boolean isDrawing() {
      return this.f_34953432;
   }

   public void setBlockLayer(C_77523700 enumWorldBlockLayer) {
      this.blockLayer = enumWorldBlockLayer;
      if (enumWorldBlockLayer == null) {
         if (this.quadSprites != null) {
            this.quadSpritesPrev = this.quadSprites;
         }

         this.quadSprites = null;
         this.quadSprite = null;
      }
   }

   public void setSprite(C_74688326 textureAtlasSprite) {
      if (this.animatedSprites != null && textureAtlasSprite != null && textureAtlasSprite.getAnimationIndex() >= 0) {
         this.animatedSprites.set(textureAtlasSprite.getAnimationIndex());
      }

      if (this.quadSprites != null) {
         this.quadSprite = textureAtlasSprite;
      }
   }

   @Inject(method = "<init>(I)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(int n, CallbackInfo ci) {
      this.blockLayer = null;
      this.quadSprites = null;
      this.quadSpritesPrev = null;
      this.quadSprite = null;
      this.animatedSprites = null;
   }
}
