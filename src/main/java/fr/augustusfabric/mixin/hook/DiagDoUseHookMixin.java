package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.diag.DiagMenus;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Diagnostic seul : chaque clic droit et ce que vise le réticule à ce moment. */
@Mixin(value = Minecraft.class, priority = 100)
public abstract class DiagDoUseHookMixin {
	@Inject(method = "doUse", at = @At("HEAD"), require = 0)
	private void augustus$diagDoUse(CallbackInfo ci) {
		try {
			Minecraft mc = (Minecraft) (Object) this;
			Object t = mc.crosshairTarget;
			String s = t == null ? "rien" : mc.crosshairTarget.type + (mc.crosshairTarget.entity != null ? " " + mc.crosshairTarget.entity.getClass().getSimpleName() : " " + mc.crosshairTarget.getPos());
			DiagMenus.log("clic droit : vise " + s + " ; minage en cours=" + mc.interactionManager.isHittingBlock());
		} catch (Throwable ignored) {
		}
	}
}
