package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_22967193;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_22967193.class)
public abstract class SimpleInventoryAdded extends C_22967193 {
   protected SimpleInventoryAdded() {
      super((net.minecraft.unmapped.C_95231345)null, (int)0);
   }

   public C_95231345 displayNameComponent;

   public C_95231345 getDisplayNameComponent() {
      return this.displayNameComponent;
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_95231345;I)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_95231345 value, int n, CallbackInfo ci) {
      this.displayNameComponent = value;
   }
}
