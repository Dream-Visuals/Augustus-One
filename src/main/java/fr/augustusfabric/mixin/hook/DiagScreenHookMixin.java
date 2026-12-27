package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.diag.DiagMenus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Diagnostic seul : changements d'écran autour des menus (coffre, inventaire). */
@Mixin(Minecraft.class)
public abstract class DiagScreenHookMixin {
	@Inject(method = "openScreen", at = @At("HEAD"), require = 0)
	private void augustus$diagScreen(Screen screen, CallbackInfo ci) {
		try {
			Screen cur = ((Minecraft) (Object) this).screen;
			String a = cur == null ? "aucun" : cur.getClass().getSimpleName();
			String b = screen == null ? "aucun" : screen.getClass().getSimpleName();
			if ((a + b).contains("Inventory") || (a + b).contains("Chest") || (a + b).contains("Menu")) {
				if (screen == null) DiagMenus.logWithStack("écran " + a + " -> " + b);
				else DiagMenus.log("écran " + a + " -> " + b);
			}
		} catch (Throwable ignored) {
		}
	}
}
