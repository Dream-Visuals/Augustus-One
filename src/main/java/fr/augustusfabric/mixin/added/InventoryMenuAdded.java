package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_46053237;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_46053237.class)
public abstract class InventoryMenuAdded extends C_46053237 {
   public boolean receivedItems;

   public boolean isReceivedItems() {
      return this.receivedItems;
   }

   @Inject(method = "<init>()V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(CallbackInfo ci) {
      this.receivedItems = false;
   }
}
