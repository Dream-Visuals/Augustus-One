package fr.augustusfabric.mixin.added;

import net.augustus.ClientManagers;
import net.minecraft.unmapped.C_95143553;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_95143553.class)
public abstract class BarrierBlockAdded extends C_95143553 {
   public int augustus$patch$BarrierBlock$getRenderType() {
      return ClientManagers.moduleManager.barriers.isToggled() ? 3 : -1;
   }

   @Inject(method = "m_43136364()I", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getRenderType$0(CallbackInfoReturnable cir) {
      Integer integer = this.augustus$patch$BarrierBlock$getRenderType();
      cir.setReturnValue(integer);
   }
}
