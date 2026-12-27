package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_94760802;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_94760802.class)
public abstract class ModelPartAdded extends C_94760802 {
   protected ModelPartAdded() {
      super((net.minecraft.unmapped.C_36076665)null);
   }

   public float scaleX;
   public float scaleY;
   public float scaleZ;

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_36076665;Ljava/lang/String;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_36076665 value, String str, CallbackInfo ci) {
      this.scaleX = 1.0F;
      this.scaleY = 1.0F;
      this.scaleZ = 1.0F;
   }
}
