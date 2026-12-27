package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_74688326;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_74688326.class)
public abstract class TextureAtlasSpriteAdded extends C_74688326 {
   protected TextureAtlasSpriteAdded() {
      super((java.lang.String)null);
   }

   public int animationIndex;

   public int getAnimationIndex() {
      return this.animationIndex;
   }

   @Inject(method = "<init>(Ljava/lang/String;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(String str, CallbackInfo ci) {
      this.animationIndex = -1;
   }
}
