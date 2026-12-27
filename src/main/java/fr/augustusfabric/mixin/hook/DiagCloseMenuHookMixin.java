package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.diag.DiagMenus;
import net.minecraft.network.packet.c2s.play.CloseInventoryMenuC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Diagnostic seul : qui envoie « fermer le menu » au serveur (pile d'appels). */
@Mixin(CloseInventoryMenuC2SPacket.class)
public abstract class DiagCloseMenuHookMixin {
	@Inject(method = "<init>(I)V", at = @At("RETURN"), require = 0)
	private void augustus$diagCloseSent(int id, CallbackInfo ci) {
		DiagMenus.logWithStack("client envoie fermer le menu " + id);
	}
}
