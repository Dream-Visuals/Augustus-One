package fr.augustusfabric.mixin.hook;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.augustusfabric.compat.Ctors;
import net.augustus.ClientManagers;
import net.augustus.events.RenderPassType;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.render.Hotbar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.client.gui.overlay.PlayerTabOverlay;
import net.minecraft.client.render.Window;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * HUD vanilla tel que patché par Augustus (GuiIngame.renderGameOverlay) :
 * événements 2D, vignette coupée pendant la composition du HUD, éléments vanilla masqués
 * quand le module Augustus équivalent est actif, et mise à l'échelle du module Hotbar.
 */
@Mixin(GameGui.class)
public abstract class GameGuiHookMixin {
	@Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;setupGuiState()V", shift = At.Shift.AFTER))
	private void augustus$render2dPre(float tickDelta, CallbackInfo ci) {
		RenderListener.postRender(tickDelta, new Window(Minecraft.getInstance()), RenderPassType.RENDER2D_PRE);
	}

	@Inject(method = "render", at = @At("TAIL"))
	private void augustus$render2dPost(float tickDelta, CallbackInfo ci) {
		RenderListener.postRender(tickDelta, new Window(Minecraft.getInstance()), RenderPassType.RENDER2D_POST);
	}

	/** GuiIngameHook dessine la vignette avant la capture et met disableVignette pendant super.render(). */
	@Inject(method = "renderVignette", at = @At("HEAD"), cancellable = true)
	private void augustus$skipVignette(float brightness, Window window, CallbackInfo ci) {
		if (((GameGui) (Object) this).disableVignette) ci.cancel();
	}

	@WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GameGui;renderScoreboardObjective(Lnet/minecraft/scoreboard/ScoreboardObjective;Lnet/minecraft/client/render/Window;)V"))
	private boolean augustus$vanillaScoreboard(GameGui gui, ScoreboardObjective objective, Window window) {
		return !augustus$on("scoreboard");
	}

	@WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/chat/ChatGui;render(I)V"))
	private boolean augustus$vanillaChat(ChatGui chat, int ticks) {
		return !augustus$on("chat");
	}

	@WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/overlay/PlayerTabOverlay;render(ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"))
	private boolean augustus$vanillaTab(PlayerTabOverlay tab, int width, Scoreboard scoreboard, ScoreboardObjective objective) {
		try {
			return !augustus$on("tabList") && !ClientManagers.moduleManager.antiStrike.shouldHideTabList();
		} catch (Throwable t) {
			return true;
		}
	}

	/**
	 * Viseur : pendant la capture du HUD d'Augustus, le viseur vanilla (dessiné en couleurs inversées)
	 * donnerait un carré noir dans le calque transparent. Augustus le redessine après la composition.
	 */
	@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GameGui;hasCrosshair()Z"))
	private boolean augustus$crosshair(GameGui gui, Operation<Boolean> original) {
		// Module Crosshair d'Augustus actif : il dessine le viseur lui-même après la composition.
		if (gui instanceof net.augustus.ui.GuiIngameHook && augustus$crosshairModule()) return false;
		return original.call(gui);
	}

	/**
	 * Le viseur (vanilla ou PolyCrosshair, qui enveloppe aussi hasCrosshair) se dessine en couleurs inversées :
	 * dans le calque transparent du HUD d'Augustus il donnerait un carré noir. On suspend donc la capture
	 * pendant le viseur, qui se dessine directement à l'écran, puis on la reprend avant les barres de boss.
	 */
	private boolean augustus$capturePaused;

	@Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GameGui;hasCrosshair()Z"))
	private void augustus$pauseCapture(float tickDelta, CallbackInfo ci) {
		augustus$capturePaused = false;
		if (!net.augustus.utils.render.BlurShadowManager.isHudCompositionActive()) return;
		net.augustus.utils.render.BlurShadowManager.endHudComposition();
		Minecraft.getInstance().getRenderTarget().bindWrite(true);
		augustus$capturePaused = true;
	}

	@Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GameGui;renderBossBars()V"))
	private void augustus$resumeCapture(float tickDelta, CallbackInfo ci) {
		if (!augustus$capturePaused) return;
		augustus$capturePaused = false;
		net.augustus.utils.render.BlurShadowManager.beginHudComposition();
		Minecraft.getInstance().getRenderTarget().bindWrite(true);
	}

	private static boolean augustus$crosshairModule() {
		try {
			return ClientManagers.moduleManager.crosshair.isToggled();
		} catch (Throwable t) {
			return false;
		}
	}

	// ---- module Hotbar : mise à l'échelle de la barre d'objets et des barres associées ----

	/** Module Hotbar actif (null sinon). */
	private static Hotbar augustus$hotbar() {
		try {
			Hotbar h = ClientManagers.moduleManager.hotbar;
			return h != null && h.isToggled() ? h : null;
		} catch (Throwable t) {
			return null;
		}
	}

	/** Ouvre la transformation du module Hotbar et renvoie la fenêtre virtuelle à utiliser. */
	private static Window augustus$beginScaled(Hotbar h, Window sr, boolean offsetY) {
		GL11.glPushMatrix();
		double scale = h.hotbarScale.getValue();
		GL11.glScaled(1.0F / sr.getScale(), 1.0F / sr.getScale(), 1.0);
		GL11.glScaled(scale, scale, 1.0);
		if (offsetY) GL11.glTranslated(0.0, h.getInventoryHudYOffset(), 0.0);
		Minecraft mc = Minecraft.getInstance();
		return Ctors.new_Window(mc.width * (1.0 / scale), mc.height * (1.0 / scale), (int) scale);
	}

	@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GameGui;renderHotbar(Lnet/minecraft/client/render/Window;F)V"))
	private void augustus$hotbar(GameGui gui, Window sr, float tickDelta, Operation<Void> original) {
		Hotbar h = augustus$hotbar();
		if (h == null) { original.call(gui, sr, tickDelta); return; }
		if (h.isCustomHotbarActive()) return;
		Window scaled = augustus$beginScaled(h, sr, false);
		try { original.call(gui, scaled, tickDelta); } finally { GL11.glPopMatrix(); }
	}

	@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GameGui;renderBossBars()V"))
	private void augustus$bossBars(GameGui gui, Operation<Void> original) {
		Hotbar h = augustus$hotbar();
		if (h == null) { original.call(gui); return; }
		augustus$beginScaled(h, new Window(Minecraft.getInstance()), true);
		try { original.call(gui); } finally { GL11.glPopMatrix(); }
	}

	@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GameGui;renderStatusBars(Lnet/minecraft/client/render/Window;)V"))
	private void augustus$statusBars(GameGui gui, Window sr, Operation<Void> original) {
		Hotbar h = augustus$hotbar();
		if (h == null) { original.call(gui, sr); return; }
		Window scaled = augustus$beginScaled(h, sr, true);
		try { original.call(gui, scaled); } finally { GL11.glPopMatrix(); }
	}

	@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GameGui;renderXpBar(Lnet/minecraft/client/render/Window;I)V"))
	private void augustus$xpBar(GameGui gui, Window sr, int x, Operation<Void> original) {
		Hotbar h = augustus$hotbar();
		if (h == null) { original.call(gui, sr, x); return; }
		Window scaled = augustus$beginScaled(h, sr, true);
		try { original.call(gui, scaled, scaled.getWidth() / 2 - 91); } finally { GL11.glPopMatrix(); }
	}

	@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GameGui;renderSelectedItemName(Lnet/minecraft/client/render/Window;)V"))
	private void augustus$selectedItemName(GameGui gui, Window sr, Operation<Void> original) {
		try {
			if (ClientManagers.moduleManager.antiStrike.shouldHideTooltips()) return;
		} catch (Throwable ignored) {
		}
		Hotbar h = augustus$hotbar();
		if (h == null) { original.call(gui, sr); return; }
		Window scaled = augustus$beginScaled(h, sr, true);
		try { original.call(gui, scaled); } finally { GL11.glPopMatrix(); }
	}

	/** Module Augustus actif ? (faux tant que le client n'est pas initialisé). */
	private static boolean augustus$on(String module) {
		try {
			if (ClientManagers.moduleManager == null) return false;
			switch (module) {
				case "scoreboard": return ClientManagers.moduleManager.scoreboard.isToggled();
				case "chat": return ClientManagers.moduleManager.chat.isToggled();
				case "tabList": return ClientManagers.moduleManager.tabList.isToggled();
				default: return false;
			}
		} catch (Throwable t) {
			return false;
		}
	}
}
