package fr.augustusfabric.mixin.hook;

import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_46053237.class)
public abstract class InventoryMenuReceivedHookMixin {
   @Inject(method = "m_95811220", at = @At("TAIL"), require = 0)
   private void augustus$received(C_88708284[] stacks, CallbackInfo ci) {
      ((C_46053237)(Object)this).receivedItems = true;
   }
}
