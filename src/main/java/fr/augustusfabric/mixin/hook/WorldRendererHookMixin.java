package fr.augustusfabric.mixin.hook;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import fr.augustusfabric.AugustusMod;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.RenderEntitiesListener;
import net.augustus.modules.render.ItemESP;
import net.augustus.settings.options.EspRenderModeOption;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Rendu des entités du monde (RenderGlobal.renderEntities patché), par injections ciblées
 * pour rester compatible avec Argentum/Polydium qui réécrivent aussi cette méthode.
 */
@Mixin(WorldRenderer.class)
public abstract class WorldRendererHookMixin {
	private static boolean augustus$vanillaEsp() {
		try { return ClientManagers.moduleManager.esp.isToggled() && EspRenderModeOption.VANILLA.isSelected(); } catch (Throwable t) { return false; }
	}

	private static boolean augustus$vanillaItemEsp() {
		try { return ClientManagers.moduleManager.itemESP.isToggled() && ClientManagers.moduleManager.itemESP.mode.getSelectedValue().equals("Vanilla"); } catch (Throwable t) { return false; }
	}

	/** Événement RenderEntities, juste avant le rendu des entités. */
	@Inject(method = "renderEntities", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V", args = "ldc=entities"), require = 0)
	private void augustus$renderEntitiesEvent(Entity camera, Culler culler, float tickDelta, CallbackInfo ci) {
		try {
			double x = camera.prevX + (camera.x - camera.prevX) * tickDelta;
			double y = camera.prevY + (camera.y - camera.prevY) * tickDelta;
			double z = camera.prevZ + (camera.z - camera.prevZ) * tickDelta;
			RenderEntitiesListener.onRenderEntities(culler, x, y, z, tickDelta, false);
		} catch (Throwable t) {
			AugustusMod.LOGGER.error("Événement RenderEntities", t);
		}
	}

	/** Contours lumineux : actifs aussi pour ESP / ItemESP en mode Vanilla. */
	@Inject(method = "shouldRenderEntityOutlines", at = @At("HEAD"), cancellable = true)
	private void augustus$outlines(CallbackInfoReturnable<Boolean> cir) {
		WorldRenderer self = (WorldRenderer) (Object) this;
		if ((augustus$vanillaEsp() || augustus$vanillaItemEsp()) && self.entityOutlineRenderTarget != null && self.entityOutline != null) cir.setReturnValue(true);
	}

	/** Boucle des contours : en vanilla seuls les joueurs ; Augustus y ajoute ses cibles ESP / ItemESP. */
	@ModifyExpressionValue(method = "renderEntities", at = @At(value = "CONSTANT", args = "classValue=net/minecraft/entity/living/player/PlayerEntity", ordinal = 0), require = 0)
	private boolean augustus$outlineTargets(boolean isPlayer, @Local(ordinal = 1) Entity entity) {
		if (!augustus$vanillaEsp() && !augustus$vanillaItemEsp()) return isPlayer; // comportement vanilla
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
		boolean spectator = isPlayer && mc.player != null && mc.player.isSpectator() && mc.options.spectatorOutlinesKey.isPressed();
		try {
			if (augustus$vanillaEsp() && entity instanceof LivingEntity && ClientManagers.moduleManager.esp.isValidTargetEntity((LivingEntity) entity)) return true;
			if (augustus$vanillaItemEsp() && entity instanceof ItemEntity && ItemESP.isItemWhitelisted(((ItemEntity) entity).getItem().getItem())) return true;
		} catch (Throwable ignored) {
		}
		return spectator;
	}
}
