package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.diag.DiagMenus;
import net.minecraft.unmapped.C_07273679;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_07273679.class)
public abstract class DiagCloseMenuHookMixin {
   @Inject(method = "<init>(I)V", at = @At("RETURN"), require = 0)
   private void augustus$diagCloseSent(int id, CallbackInfo ci) {
      DiagMenus.logWithStack("client envoie fermer le menu " + id);
   }
}
